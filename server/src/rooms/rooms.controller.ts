import { Controller, Get, Param, UseGuards } from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiTags } from '@nestjs/swagger';
import { JwtAccessGuard } from '../auth/guards/jwt-access.guard';
import { RoomsService } from './rooms.service';

@ApiTags('rooms')
@ApiBearerAuth()
@UseGuards(JwtAccessGuard)
@Controller('rooms')
export class RoomsController {
  constructor(private readonly roomsService: RoomsService) {}

  @Get()
  @ApiOperation({ summary: 'List all active rooms with bet limits' })
  listRooms() {
    return this.roomsService.listRooms();
  }

  @Get(':id')
  @ApiOperation({ summary: 'Get room detail' })
  getRoom(@Param('id') id: string) {
    return this.roomsService.getRoom(id);
  }
}
