/**
 * Deposit Controller
 *
 * POST /deposit/create       — tạo PayOS payment link (auth required)
 * POST /deposit/webhook      — PayOS webhook callback (public, no auth)
 * GET  /deposit/orders       — lịch sử nạp của user (auth required)
 */
import {
  Body,
  Controller,
  Get,
  Headers,
  HttpCode,
  HttpStatus,
  Post,
  Query,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { CurrentUser } from '../common/decorators/current-user.decorator';
import { GetTransactionsDto } from '../wallet/dto/get-transactions.dto';
import { CreateDepositDto } from './dto/create-deposit.dto';
import { DepositService } from './deposit.service';

@ApiTags('deposit')
@Controller('deposit')
export class DepositController {
  constructor(private readonly depositService: DepositService) {}

  @Post('create')
  @ApiBearerAuth()
  @UseGuards(JwtAccessGuard)
  @HttpCode(HttpStatus.CREATED)
  @ApiOperation({ summary: 'Tạo PayOS payment link cho gói nạp xu' })
  createOrder(
    @CurrentUser('id') userId: string,
    @Body() dto: CreateDepositDto,
  ) {
    return this.depositService.createOrder(userId, dto.packageKey);
  }

  @Post('webhook')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'PayOS webhook callback (public endpoint)' })
  handleWebhook(
    @Body() payload: Record<string, unknown>,
    @Headers('x-payos-signature') signature: string,
  ) {
    return this.depositService.handleWebhook(payload, signature);
  }

  @Get('orders')
  @ApiBearerAuth()
  @UseGuards(JwtAccessGuard)
  @ApiOperation({ summary: 'Lịch sử nạp xu của user (paginated)' })
  getOrderHistory(
    @CurrentUser('id') userId: string,
    @Query() query: GetTransactionsDto,
  ) {
    return this.depositService.getOrderHistory(userId, query.page);
  }
}
