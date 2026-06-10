import { ApiProperty } from '@nestjs/swagger';
import { IsString } from 'class-validator';

export class CreateDepositDto {
  /**
   * Package key xác định gói nạp.
   * Các gói hỗ trợ: '50k' | '100k' | '500k' | '1m'
   */
  @ApiProperty({
    example: '50k',
    description: 'Package key: 50k | 100k | 500k | 1m',
  })
  @IsString()
  packageKey: string;
}
