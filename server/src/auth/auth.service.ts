/**
 * Auth Service — registration, login, token management, logout.
 *
 * Requirements: 1.1–1.7, 2.1–2.5, 3.1–3.3
 */
import {
  ConflictException,
  ForbiddenException,
  Injectable,
  UnauthorizedException,
} from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { JwtService } from '@nestjs/jwt';
import { ReferenceType, TransactionType } from '@prisma/client';
import * as bcrypt from 'bcrypt';
import { PrismaService } from '../prisma/prisma.service';
import { WalletService } from '../wallet/wallet.service';
import { LoginDto } from './dto/login.dto';
import { RegisterDto } from './dto/register.dto';

const INITIAL_BALANCE = 10_000;
const BCRYPT_COST = 12;
const ACCESS_TOKEN_EXPIRY = '15m';
const REFRESH_TOKEN_EXPIRY = '7d';

@Injectable()
export class AuthService {
  constructor(
    private readonly prisma: PrismaService,
    private readonly jwt: JwtService,
    private readonly config: ConfigService,
    private readonly walletService: WalletService,
  ) {}

  // ── Registration ──────────────────────────────────────────────────────────

  /**
   * Creates a new PLAYER account + wallet with 10,000 initial coins.
   * Requirements: 1.1–1.7
   */
  async register(dto: RegisterDto) {
    // Duplicate checks (Req 1.3, 1.4)
    const [byEmail, byUsername] = await Promise.all([
      this.prisma.user.findUnique({ where: { email: dto.email } }),
      this.prisma.user.findUnique({ where: { username: dto.username } }),
    ]);
    if (byEmail) {
      throw new ConflictException({
        field: 'email',
        message: 'Email already in use',
      });
    }
    if (byUsername) {
      throw new ConflictException({
        field: 'username',
        message: 'Username already taken',
      });
    }

    const passwordHash = await bcrypt.hash(dto.password, BCRYPT_COST);

    // Create user + wallet + initial-grant transaction atomically (Req 1.6)
    const user = await this.prisma.$transaction(async (tx) => {
      const created = await tx.user.create({
        data: {
          email: dto.email,
          username: dto.username,
          passwordHash,
          // role defaults to PLAYER (Req 1.7)
        },
        select: {
          id: true,
          email: true,
          username: true,
          role: true,
          createdAt: true,
        },
      });

      await tx.wallet.create({
        data: { userId: created.id, balance: INITIAL_BALANCE },
      });

      await tx.walletTransaction.create({
        data: {
          userId: created.id,
          type: TransactionType.INITIAL_GRANT,
          amount: INITIAL_BALANCE,
          balanceBefore: 0,
          balanceAfter: INITIAL_BALANCE,
          referenceType: ReferenceType.REGISTRATION,
          description: 'Initial grant on registration',
        },
      });

      return created;
    });

    return {
      id: user.id,
      email: user.email,
      username: user.username,
      role: user.role,
      wallet: { balance: INITIAL_BALANCE },
    };
  }

  // ── Login ─────────────────────────────────────────────────────────────────

  /**
   * Validates credentials and issues access + refresh tokens.
   * Requirements: 2.1–2.4
   */
  async login(dto: LoginDto) {
    const user = await this.prisma.user.findUnique({
      where: { email: dto.email },
      include: { wallet: true },
    });

    // Generic error to avoid revealing which field is wrong (Req 2.3)
    const invalid = () => new UnauthorizedException('Invalid credentials');

    if (!user) throw invalid();

    const passwordMatch = await bcrypt.compare(dto.password, user.passwordHash);
    if (!passwordMatch) throw invalid();

    if (user.isBanned) {
      throw new ForbiddenException('Account is banned'); // Req 2.4
    }

    const [accessToken, refreshToken] = await Promise.all([
      this._issueAccessToken(user.id, user.role),
      this._issueRefreshToken(user.id),
    ]);

    return {
      accessToken,
      refreshToken,
      user: {
        id: user.id,
        email: user.email,
        username: user.username,
        role: user.role,
        balance: user.wallet?.balance ?? 0,
      },
    };
  }

  // ── Refresh ───────────────────────────────────────────────────────────────

  /**
   * Issues a new access token given a valid, unexpired refresh token.
   * Requirements: 3.1, 3.2
   */
  async refresh(rawRefreshToken: string) {
    let payload: { sub: string };
    try {
      payload = await this.jwt.verifyAsync(rawRefreshToken, {
        secret: this.config.getOrThrow<string>('JWT_REFRESH_SECRET'),
      });
    } catch {
      throw new UnauthorizedException('Invalid or expired refresh token');
    }

    // Find the stored token by userId and check it is not revoked
    const stored = await this.prisma.refreshToken.findFirst({
      where: {
        userId: payload.sub,
        revokedAt: null,
        expiresAt: { gt: new Date() },
      },
      orderBy: { createdAt: 'desc' },
    });

    if (!stored) {
      throw new UnauthorizedException('Refresh token revoked or expired');
    }

    // Verify the raw token matches the stored hash
    const isValid = await bcrypt.compare(rawRefreshToken, stored.tokenHash);
    if (!isValid) {
      throw new UnauthorizedException('Invalid refresh token');
    }

    const user = await this.prisma.user.findUniqueOrThrow({
      where: { id: payload.sub },
    });

    const accessToken = await this._issueAccessToken(user.id, user.role);
    return { accessToken };
  }

  // ── Logout ────────────────────────────────────────────────────────────────

  /**
   * Revokes all refresh tokens for the user (Req 3.3).
   */
  async logout(userId: string) {
    await this.prisma.refreshToken.updateMany({
      where: { userId, revokedAt: null },
      data: { revokedAt: new Date() },
    });
    return { message: 'Logged out successfully' };
  }

  // ── Profile ───────────────────────────────────────────────────────────────

  async getMe(userId: string) {
    return this.prisma.user.findUniqueOrThrow({
      where: { id: userId },
      select: {
        id: true,
        email: true,
        username: true,
        avatarUrl: true,
        role: true,
        createdAt: true,
        wallet: { select: { balance: true } },
      },
    });
  }

  // ── Private helpers ───────────────────────────────────────────────────────

  private async _issueAccessToken(
    userId: string,
    role: string,
  ): Promise<string> {
    return this.jwt.signAsync(
      { sub: userId, role },
      {
        secret: this.config.getOrThrow<string>('JWT_ACCESS_SECRET'),
        expiresIn: ACCESS_TOKEN_EXPIRY,
      },
    );
  }

  private async _issueRefreshToken(userId: string): Promise<string> {
    const secret = this.config.getOrThrow<string>('JWT_REFRESH_SECRET');
    const expiresIn = REFRESH_TOKEN_EXPIRY;
    const token = await this.jwt.signAsync(
      { sub: userId },
      { secret, expiresIn },
    );

    const tokenHash = await bcrypt.hash(token, BCRYPT_COST);
    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000); // 7 days

    await this.prisma.refreshToken.create({
      data: { userId, tokenHash, expiresAt },
    });

    return token;
  }
}
