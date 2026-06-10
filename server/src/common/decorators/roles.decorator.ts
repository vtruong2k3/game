import { SetMetadata } from '@nestjs/common';
import { UserRole } from '@prisma/client';

export const ROLES_KEY = 'roles';

/**
 * Decorator that restricts an endpoint to users with one of the specified roles.
 * Consumed by RolesGuard.
 *
 * Requirement: 16.7
 */
export const Roles = (...roles: UserRole[]) => SetMetadata(ROLES_KEY, roles);
