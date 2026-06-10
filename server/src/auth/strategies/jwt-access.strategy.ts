import { Injectable } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { PassportStrategy } from '@nestjs/passport';
import { ExtractJwt, Strategy } from 'passport-jwt';

export interface JwtPayload {
  sub: string; // userId
  role: string; // UserRole
  iat?: number;
  exp?: number;
}

/**
 * JWT access-token strategy for REST endpoints.
 * Reads the token from the Authorization: Bearer header.
 *
 * Requirement: 2.5
 */
@Injectable()
export class JwtAccessStrategy extends PassportStrategy(
  Strategy,
  'jwt-access',
) {
  constructor(config: ConfigService) {
    super({
      jwtFromRequest: ExtractJwt.fromAuthHeaderAsBearerToken(),
      ignoreExpiration: false,
      secretOrKey: config.getOrThrow<string>('JWT_ACCESS_SECRET'),
    });
  }

  /** The validated payload becomes `request.user` via the guard. */
  validate(payload: JwtPayload) {
    return { id: payload.sub, role: payload.role };
  }
}
