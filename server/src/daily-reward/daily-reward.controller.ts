import {
  Controller,
  Get,
  HttpCode,
  HttpStatus,
  Post,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { CurrentUser } from '../common/decorators/current-user.decorator';
import { DailyRewardService } from './daily-reward.service';

@ApiTags('daily-reward')
@ApiBearerAuth()
@UseGuards(JwtAccessGuard)
@Controller('daily-reward')
export class DailyRewardController {
  constructor(private readonly dailyRewardService: DailyRewardService) {}

  @Post('claim')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({
    summary: 'Claim daily reward (1,000 coins). 409 if already claimed today.',
  })
  claim(@CurrentUser('id') userId: string) {
    return this.dailyRewardService.claim(userId);
  }

  @Get('status')
  @ApiOperation({ summary: 'Check if daily reward has been claimed today' })
  async status(@CurrentUser('id') userId: string) {
    const claimed = await this.dailyRewardService.hasClaimedToday(userId);
    return { claimed };
  }

  @Get('streak')
  @ApiOperation({
    summary: 'Get current daily login streak and last claimed date',
  })
  getStreak(@CurrentUser('id') userId: string) {
    return this.dailyRewardService.getStreak(userId);
  }
}
