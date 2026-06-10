import { ValidationPipe } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { NestFactory } from '@nestjs/core';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { AppModule } from './app.module';
import { AllExceptionsFilter } from './common/filters/all-exceptions.filter';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);
  const config = app.get(ConfigService);

  // Reject unknown/malformed payloads and coerce DTOs (Requirement 18.1).
  app.useGlobalPipes(
    new ValidationPipe({
      whitelist: true,
      forbidNonWhitelisted: true,
      transform: true,
      transformOptions: { enableImplicitConversion: true },
    }),
  );

  // Consistent error envelope { statusCode, error, message, fields? }.
  app.useGlobalFilters(new AllExceptionsFilter());

  // Flush DB connections on SIGTERM/SIGINT (PrismaService.onModuleDestroy).
  app.enableShutdownHooks();

  // Swagger docs at /docs (Requirement 23.3).
  const swaggerConfig = new DocumentBuilder()
    .setTitle('Bầu Cua Online API')
    .setDescription('REST API for the Bầu Cua Online game backend')
    .setVersion('1.0')
    .addBearerAuth()
    .build();
  const document = SwaggerModule.createDocument(app, swaggerConfig);
  SwaggerModule.setup('docs', app, document);

  const port = config.get<number>('PORT') ?? 8000;
  app.enableCors(); // Optional but good for cross-origin requests
  await app.listen(port, '0.0.0.0');
}
void bootstrap();
