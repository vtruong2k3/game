import { defineConfig, env } from 'prisma/config';
import 'dotenv/config';

/**
 * Prisma CLI configuration (Prisma ORM v7+).
 *
 * Connection URLs are configured here instead of in `schema.prisma`.
 * The CLI loads `DATABASE_URL` from the environment for Migrate / Studio.
 */
export default defineConfig({
  schema: 'prisma/schema.prisma',
  migrations: {
    path: 'prisma/migrations',
    seed: 'ts-node prisma/seed.ts',
  },
  datasource: {
    url: env('DATABASE_URL'),
  },
});
