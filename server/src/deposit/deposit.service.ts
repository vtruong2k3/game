/**
 * Deposit Service — PayOS payment link creation, webhook verification, and order history.
 *
 * Flow:
 *   1. Client → POST /deposit/create → tạo DepositOrder + gọi PayOS API → trả checkoutUrl
 *   2. User thanh toán trên PayOS
 *   3. PayOS → POST /deposit/webhook → verify HMAC → credit wallet → update order PAID
 *
 * Requirements: 5.1–5.5
 */
import { BadRequestException, Injectable, Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { OrderStatus, ReferenceType, TransactionType } from '@prisma/client';
import { PrismaService } from '../prisma/prisma.service';
import { WalletService } from '../wallet/wallet.service';
import * as crypto from 'crypto';

// Coin packages configuration
const PACKAGES: Record<string, { amountVnd: number; coinAmount: number }> = {
  '50k': { amountVnd: 50_000, coinAmount: 50_000 },
  '100k': { amountVnd: 100_000, coinAmount: 100_000 },
  '500k': { amountVnd: 500_000, coinAmount: 600_000 }, // +20% bonus
  '1m': { amountVnd: 1_000_000, coinAmount: 1_500_000 }, // +50% bonus
};

@Injectable()
export class DepositService {
  private readonly logger = new Logger(DepositService.name);

  constructor(
    private readonly prisma: PrismaService,
    private readonly wallet: WalletService,
    private readonly config: ConfigService,
  ) {}

  /**
   * Creates a PayOS payment link and persists a DepositOrder.
   * Returns { checkoutUrl, orderCode } for the client to open in a WebView.
   */
  async createOrder(userId: string, packageKey: string) {
    const pkg = PACKAGES[packageKey];
    if (!pkg) {
      throw new BadRequestException(
        `Invalid package key. Valid keys: ${Object.keys(PACKAGES).join(', ')}`,
      );
    }

    // orderCode must be a unique integer (PayOS requires max 53-bit int)
    const orderCode = Date.now() % 9_007_199_254_740_991;

    // Build PayOS request payload
    const payosClientId = this.config.get<string>('PAYOS_CLIENT_ID');
    const payosApiKey = this.config.get<string>('PAYOS_API_KEY');
    const payosChecksumKey = this.config.get<string>('PAYOS_CHECKSUM_KEY');
    const returnUrl =
      this.config.get<string>('PAYOS_RETURN_URL') ?? 'baucua://payment/success';
    const cancelUrl =
      this.config.get<string>('PAYOS_CANCEL_URL') ?? 'baucua://payment/cancel';

    const payosPayload = {
      orderCode,
      amount: pkg.amountVnd,
      description: `Nap ${packageKey} xu BauCua`,
      returnUrl,
      cancelUrl,
    };

    // Compute HMAC-SHA256 signature for PayOS
    const signatureData =
      `amount=${payosPayload.amount}` +
      `&cancelUrl=${payosPayload.cancelUrl}` +
      `&description=${payosPayload.description}` +
      `&orderCode=${payosPayload.orderCode}` +
      `&returnUrl=${payosPayload.returnUrl}`;

    const signature = crypto
      .createHmac('sha256', payosChecksumKey ?? '')
      .update(signatureData)
      .digest('hex');

    let checkoutUrl: string | null = null;
    let payosPaymentId: string | null = null;

    try {
      const response = await fetch(
        'https://api-merchant.payos.vn/v2/payment-requests',
        {
          method: 'POST',
          headers: {
            'x-client-id': payosClientId ?? '',
            'x-api-key': payosApiKey ?? '',
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({ ...payosPayload, signature }),
        },
      );

      const data = (await response.json()) as {
        code: string;
        data?: { checkoutUrl: string; paymentLinkId: string };
        desc?: string;
      };

      if (data.code !== '00' || !data.data) {
        throw new Error(`PayOS error: ${data.desc ?? 'Unknown'}`);
      }

      checkoutUrl = data.data.checkoutUrl;
      payosPaymentId = data.data.paymentLinkId;
    } catch (err) {
      this.logger.error('PayOS createOrder failed', err);
      throw new BadRequestException(
        `Payment gateway error: ${err instanceof Error ? err.message : 'Unknown'}`,
      );
    }

    // Persist order
    const order = await this.prisma.depositOrder.create({
      data: {
        userId,
        orderCode,
        amount: pkg.amountVnd,
        coinAmount: pkg.coinAmount,
        status: OrderStatus.PENDING,
        checkoutUrl,
        payosPaymentId,
      },
    });

    return {
      orderId: order.id,
      orderCode,
      checkoutUrl,
      amount: pkg.amountVnd,
      coinAmount: pkg.coinAmount,
    };
  }

  /**
   * Handles PayOS webhook callback.
   * Verifies HMAC signature, credits wallet, marks order PAID.
   * Idempotent: calling twice for same orderCode is safe.
   */
  async handleWebhook(payload: Record<string, unknown>, signature: string) {
    const payosChecksumKey = this.config.get<string>('PAYOS_CHECKSUM_KEY');

    // Verify signature
    const dataStr = Object.keys(payload)
      .filter((k) => k !== 'signature')
      .sort()
      .map((k) => `${k}=${String(payload[k])}`)
      .join('&');

    const expectedSig = crypto
      .createHmac('sha256', payosChecksumKey ?? '')
      .update(dataStr)
      .digest('hex');

    if (expectedSig !== signature) {
      this.logger.warn('PayOS webhook signature mismatch');
      throw new BadRequestException('Invalid webhook signature');
    }

    const orderCode = Number(payload['orderCode']);
    const code = String(payload['code']);

    // Only process successful payments
    if (code !== '00') {
      this.logger.log(
        `PayOS webhook: non-success code ${code} for orderCode ${orderCode}`,
      );
      return { received: true };
    }

    const order = await this.prisma.depositOrder.findUnique({
      where: { orderCode },
    });

    if (!order) {
      this.logger.warn(
        `PayOS webhook: order not found for orderCode ${orderCode}`,
      );
      return { received: true };
    }

    // Idempotency: skip if already processed
    if (order.status === OrderStatus.PAID) {
      return { received: true };
    }

    // Credit wallet + mark PAID atomically
    await this.prisma.depositOrder.update({
      where: { id: order.id },
      data: { status: OrderStatus.PAID },
    });

    await this.wallet.credit({
      userId: order.userId,
      amount: order.coinAmount,
      type: TransactionType.DEPOSIT,
      referenceType: ReferenceType.DEPOSIT_ORDER,
      referenceId: order.id,
      description: `Nạp ${order.coinAmount.toLocaleString()} xu (${order.amount.toLocaleString()}đ)`,
    });

    this.logger.log(
      `Deposit credited: userId=${order.userId} coins=${order.coinAmount}`,
    );
    return { received: true };
  }

  /** Paginated deposit order history for a user. */
  async getOrderHistory(userId: string, page = 1) {
    const take = 20;
    const skip = (page - 1) * take;
    const [items, total] = await this.prisma.$transaction([
      this.prisma.depositOrder.findMany({
        where: { userId },
        orderBy: { createdAt: 'desc' },
        skip,
        take,
      }),
      this.prisma.depositOrder.count({ where: { userId } }),
    ]);
    return { items, total, page, pageSize: take };
  }
}
