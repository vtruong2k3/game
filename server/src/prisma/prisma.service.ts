import { Injectable, OnModuleDestroy, OnModuleInit } from '@nestjs/common';
import { PrismaPg } from '@prisma/adapter-pg';
import { PrismaClient } from '@prisma/client';

/**
 * Thin wrapper around {@link PrismaClient} that ties the database connection
 * lifecycle to the Nest application lifecycle.
 *
 * Prisma v7 removed datasource URL injection via constructor options; the
 * recommended approach is to use a driver adapter. We use @prisma/adapter-pg
 * so the DATABASE_URL env var is consumed by the native `pg` pool rather than
 * being passed as a Prisma option.
 *
 * Requirements: 21.2
 */
@Injectable()
export class PrismaService
  extends PrismaClient
  implements OnModuleInit, OnModuleDestroy
{
  constructor() {
    const adapter = new PrismaPg({
      connectionString: process.env.DATABASE_URL,
    });
    super({ adapter });
  }

  async onModuleInit(): Promise<void> {
    await this.$connect();
  }

  async onModuleDestroy(): Promise<void> {
    await this.$disconnect();
  }
}
