import { Module } from '@nestjs/common';
import { ConfigModule } from '@nestjs/config';
import { envValidationSchema } from './env.validation';

/**
 * Global configuration module. Loads environment variables and validates them
 * against {@link envValidationSchema} at startup. `abortEarly: false` ensures
 * every invalid/missing variable is surfaced at once; an invalid environment
 * throws and aborts boot (fail-fast).
 */
@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
      cache: true,
      validationSchema: envValidationSchema,
      validationOptions: {
        abortEarly: false,
        allowUnknown: true,
      },
    }),
  ],
})
export class AppConfigModule {}
