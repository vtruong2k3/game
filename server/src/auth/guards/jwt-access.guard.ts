import { Injectable } from '@nestjs/common';
import { AuthGuard } from '@nestjs/passport';

/**
 * Guard that requires a valid JWT access token.
 * Returns 401 if the token is missing or invalid.
 *
 * Requirement: 2.5
 */
@Injectable()
export class JwtAccessGuard extends AuthGuard('jwt-access') {}
