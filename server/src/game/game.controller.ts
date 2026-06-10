import { Controller, Get, Param, Query, UseGuards } from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { CurrentUser } from '../common/decorators/current-user.decorator';
import { GetTransactionsDto } from '../wallet/dto/get-transactions.dto';
import { GameService } from './game.service';

@ApiTags('game')
@ApiBearerAuth()
@UseGuards(JwtAccessGuard)
@Controller('game')
export class GameController {
  constructor(private readonly gameService: GameService) {}

  @Get('rooms/:roomId/current-round')
  @ApiOperation({ summary: 'Get the current active round for a room' })
  getCurrentRound(@Param('roomId') roomId: string) {
    return this.gameService.getCurrentRound(roomId);
  }

  @Get('rounds/:roundId/bets/me')
  @ApiOperation({ summary: 'Get my bets for a specific round' })
  getMyBets(
    @CurrentUser('id') userId: string,
    @Param('roundId') roundId: string,
  ) {
    return this.gameService.getMyBets(userId, roundId);
  }

  @Get('history/me')
  @ApiOperation({ summary: 'Get my paginated game history (20/page)' })
  getGameHistory(
    @CurrentUser('id') userId: string,
    @Query() query: GetTransactionsDto,
  ) {
    return this.gameService.getGameHistory(userId, query.page);
  }
}
