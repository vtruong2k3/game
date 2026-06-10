import { ApiProperty } from '@nestjs/swagger';
import { IsInt, IsOptional, IsString } from 'class-validator';

export class AdjustWalletDto {
  @ApiProperty({
    example: 5000,
    description: 'Signed amount (positive=credit, negative=debit)',
  })
  @IsInt()
  amount: number;

  @ApiProperty({ example: 'Admin compensation', required: false })
  @IsOptional()
  @IsString()
  reason?: string;
}
