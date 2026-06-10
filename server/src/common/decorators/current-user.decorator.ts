import { createParamDecorator, ExecutionContext } from '@nestjs/common';

/**
 * Decorator that extracts the authenticated user (or a specific field)
 * from the request object set by JwtAccessGuard / JwtAccessStrategy.
 *
 * Usage: @CurrentUser() user: JwtPayload
 *        @CurrentUser('id') userId: string
 */
export const CurrentUser = createParamDecorator(
  (field: string | undefined, ctx: ExecutionContext) => {
    const request = ctx
      .switchToHttp()
      .getRequest<{ user: Record<string, unknown> }>();
    return field ? request.user?.[field] : request.user;
  },
);
