/**
 * Wallet module — exposes the WalletService for internal use by other modules
 * and mounts the REST endpoints for balance and transaction queries.
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
 */
import { Module } from '@nestjs/common';
import { WalletController } from './wallet.controller';
import { WalletService } from './wallet.service';

@Module({
  controllers: [WalletController],
  providers: [WalletService],
  exports: [WalletService],
})
export class WalletModule {}
