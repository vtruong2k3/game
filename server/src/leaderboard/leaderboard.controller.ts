import { Controller, Get, UseGuards } from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { LeaderboardService } from './leaderboard.service';

@ApiTags('leaderboard')
@ApiBearerAuth()
@UseGuards(JwtAccessGuard)
@Controller('leaderboard')
export class LeaderboardController {
  constructor(private readonly leaderboardService: LeaderboardService) {}

  @Get('daily')
  @ApiOperation({ summary: 'Top 10 players by net profit today (cached 60s)' })
  getDaily() {
    return this.leaderboardService.getDailyLeaderboard();
  }

  @Get('alltime')
  @ApiOperation({ summary: 'Top 10 players by current balance (cached 60s)' })
  getAllTime() {
    return this.leaderboardService.getAllTimeLeaderboard();
  }
}
