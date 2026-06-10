/**
 * Missions Controller
 *
 * GET  /missions/me       — list all active missions with user progress
 * POST /missions/:id/claim — claim reward for a completed mission
 */
import {
  Controller,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  Post,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { CurrentUser } from '../common/decorators/current-user.decorator';
import { MissionsService } from './missions.service';

@ApiTags('missions')
@ApiBearerAuth()
@UseGuards(JwtAccessGuard)
@Controller('missions')
export class MissionsController {
  constructor(private readonly missionsService: MissionsService) {}

  @Get('me')
  @ApiOperation({
    summary:
      'Get all active missions with user progress (upserts missing records)',
  })
  getUserMissions(@CurrentUser('id') userId: string) {
    return this.missionsService.getUserMissions(userId);
  }

  @Post(':id/claim')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Claim reward for a completed mission' })
  claimMission(
    @CurrentUser('id') userId: string,
    @Param('id') userMissionId: string,
  ) {
    return this.missionsService.claimMission(userId, userMissionId);
  }
}
