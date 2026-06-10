import { Global, Module } from '@nestjs/common';
import { PrismaService } from './prisma.service';

/**
 * Global persistence module. Marked `@Global` so every feature module can
 * inject {@link PrismaService} without re-importing this module
 * (Requirement 21.1, 21.2).
 */
@Global()
@Module({
  providers: [PrismaService],
  exports: [PrismaService],
})
export class PrismaModule {}
