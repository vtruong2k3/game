import {
  ArgumentsHost,
  Catch,
  ExceptionFilter,
  HttpException,
  HttpStatus,
  Logger,
} from '@nestjs/common';
import { Request, Response } from 'express';

/**
 * Standard error envelope returned for every failed request.
 * `fields` is populated for validation (400) errors, mapping each invalid
 * field to its list of messages.
 */
export interface ErrorResponseBody {
  statusCode: number;
  error: string;
  message: string;
  fields?: Record<string, string[]>;
}

/**
 * Global exception filter that maps any thrown error to the consistent
 * `{ statusCode, error, message, fields? }` shape used across the API.
 */
@Catch()
export class AllExceptionsFilter implements ExceptionFilter {
  private readonly logger = new Logger(AllExceptionsFilter.name);

  catch(exception: unknown, host: ArgumentsHost): void {
    const ctx = host.switchToHttp();
    const response = ctx.getResponse<Response>();
    const request = ctx.getRequest<Request>();

    const status =
      exception instanceof HttpException
        ? exception.getStatus()
        : HttpStatus.INTERNAL_SERVER_ERROR;

    const body: ErrorResponseBody = {
      statusCode: status,
      error: this.errorName(status),
      message: 'Internal server error',
    };

    if (exception instanceof HttpException) {
      const res = exception.getResponse();
      if (typeof res === 'string') {
        body.message = res;
      } else if (res && typeof res === 'object') {
        const r = res as Record<string, unknown>;
        if (typeof r.error === 'string') {
          body.error = r.error;
        }
        body.message = this.extractMessage(r.message, exception.message);
        const fields = this.extractFields(r.message);
        if (fields) {
          body.fields = fields;
        }
      }
    } else {
      // Unexpected error: log the stack but never leak internals to the client.
      this.logger.error(
        `Unhandled exception on ${request.method} ${request.url}`,
        exception instanceof Error ? exception.stack : String(exception),
      );
    }

    response.status(status).json(body);
  }

  private errorName(status: number): string {
    return (
      Object.keys(HttpStatus).find(
        (key) => (HttpStatus as Record<string, unknown>)[key] === status,
      ) ?? 'Error'
    )
      .split('_')
      .map((word) => word.charAt(0) + word.slice(1).toLowerCase())
      .join(' ');
  }

  private extractMessage(message: unknown, fallback: string): string {
    if (typeof message === 'string') {
      return message;
    }
    if (Array.isArray(message) && message.length > 0) {
      return String(message[0]);
    }
    return fallback;
  }

  /**
   * Class-validator emits messages like "email must be an email". Group them
   * by the leading field name so clients can highlight individual inputs.
   */
  private extractFields(
    message: unknown,
  ): Record<string, string[]> | undefined {
    if (!Array.isArray(message) || message.length === 0) {
      return undefined;
    }
    const fields: Record<string, string[]> = {};
    for (const item of message) {
      if (typeof item !== 'string') continue;
      const field = item.split(' ')[0];
      (fields[field] ??= []).push(item);
    }
    return Object.keys(fields).length > 0 ? fields : undefined;
  }
}
