/**
 * Auth module — wires together JWT, Passport, guards, and strategies.
 *
 * Requirements: 1, 2, 3, 23
 */
import { Module } from '@nestjs/common';
import { JwtModule } from '@nestjs/jwt';
import { PassportModule } from '@nestjs/passport';
import { WalletModule } from '../wallet/wallet.module';
import { AuthController } from './auth.controller';
import { AuthService } from './auth.service';
import { JwtAccessGuard } from './guards/jwt-access.guard';
import { RolesGuard } from './guards/roles.guard';
import { JwtAccessStrategy } from './strategies/jwt-access.strategy';

@Module({
  imports: [
    PassportModule,
    // JwtModule without global secret — each sign/verify call passes its own secret
    JwtModule.register({}),
    WalletModule,
  ],
  controllers: [AuthController],
  providers: [AuthService, JwtAccessStrategy, JwtAccessGuard, RolesGuard],
  exports: [AuthService, JwtAccessGuard, RolesGuard],
})
export class AuthModule {}
