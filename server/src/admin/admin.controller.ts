/**
 * Admin Controller — all endpoints require ADMIN role.
 *
 * GET  /admin/users                — list users (paginated, searchable)
 * GET  /admin/users/:id            — user detail
 * PATCH /admin/users/:id/ban       — ban/unban
 * PATCH /admin/users/:id/wallet    — adjust wallet balance
 * GET  /admin/analytics/today      — today's platform stats
 * GET  /admin/analytics/recent     — last 7 days stats
 */
import {
  Body,
  Controller,
  Get,
  Param,
  Patch,
  Query,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { UserRole } from '@prisma/client';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { RolesGuard } from '../auth/guards/roles.guard';
import { Roles } from '../common/decorators/roles.decorator';
import { AdminService } from './admin.service';
import { AdjustWalletDto } from './dto/adjust-wallet.dto';
import { BanUserDto } from './dto/ban-user.dto';
import { ListUsersDto } from './dto/list-users.dto';

@ApiTags('admin')
@ApiBearerAuth()
@UseGuards(JwtAccessGuard, RolesGuard)
@Roles(UserRole.ADMIN)
@Controller('admin')
export class AdminController {
  constructor(private readonly adminService: AdminService) {}

  // ── Users ──────────────────────────────────────────────────────────────────

  @Get('users')
  @ApiOperation({ summary: '[ADMIN] List all users (paginated, searchable)' })
  listUsers(@Query() query: ListUsersDto) {
    return this.adminService.listUsers(query.page ?? 1, query.search);
  }

  @Get('users/:id')
  @ApiOperation({ summary: '[ADMIN] Get user detail + last 10 transactions' })
  getUser(@Param('id') id: string) {
    return this.adminService.getUser(id);
  }

  @Patch('users/:id/ban')
  @ApiOperation({ summary: '[ADMIN] Ban or unban a player' })
  setBanned(@Param('id') id: string, @Body() dto: BanUserDto) {
    return this.adminService.setBanned(id, dto.isBanned);
  }

  @Patch('users/:id/wallet')
  @ApiOperation({
    summary: '[ADMIN] Adjust player wallet balance (signed amount)',
  })
  adjustWallet(@Param('id') id: string, @Body() dto: AdjustWalletDto) {
    return this.adminService.adjustWallet(id, dto);
  }

  // ── Analytics ──────────────────────────────────────────────────────────────

  @Get('analytics/today')
  @ApiOperation({ summary: "[ADMIN] Today's platform analytics" })
  getDailyAnalytics() {
    return this.adminService.getDailyAnalytics();
  }

  @Get('analytics/recent')
  @ApiOperation({ summary: '[ADMIN] Last 7 days analytics' })
  getRecentAnalytics() {
    return this.adminService.getRecentAnalytics(7);
  }
}
