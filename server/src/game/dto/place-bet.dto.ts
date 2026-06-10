import { ApiProperty } from '@nestjs/swagger';
import { GateType } from '@prisma/client';
import { IsEnum, IsInt, IsString, Min } from 'class-validator';

export class PlaceBetDto {
  @ApiProperty({ example: 'room-normal-01' })
  @IsString()
  roomId: string;

  @ApiProperty({ enum: GateType })
  @IsEnum(GateType)
  gate: GateType;

  @ApiProperty({ example: 500 })
  @IsInt()
  @Min(1)
  amount: number;
}
