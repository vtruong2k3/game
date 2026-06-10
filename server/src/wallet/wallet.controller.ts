/**
 * Wallet REST controller.
 *
 * GET /wallet/me         — current balance      (Req 4.1)
 * GET /wallet/transactions — paged history       (Req 4.2)
 */
import { Controller, Get, Query, UseGuards } from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { CurrentUser } from '../common/decorators/current-user.decorator';
import { GetTransactionsDto } from './dto/get-transactions.dto';
import { WalletService } from './wallet.service';

@ApiTags('wallet')
@ApiBearerAuth()
@UseGuards(JwtAccessGuard)
@Controller('wallet')
export class WalletController {
  constructor(private readonly walletService: WalletService) {}

  @Get('me')
  @ApiOperation({ summary: 'Get current wallet balance' })
  getBalance(@CurrentUser('id') userId: string) {
    return this.walletService.getBalance(userId);
  }

  @Get('transactions')
  @ApiOperation({
    summary: 'Get paginated transaction history (20/page, newest first)',
  })
  getTransactions(
    @CurrentUser('id') userId: string,
    @Query() query: GetTransactionsDto,
  ) {
    return this.walletService.getTransactions(userId, query.page, query.limit);
  }
}
