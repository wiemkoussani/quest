import { DealNameDto } from 'src/app/pipeline/models/deal-name-dto';

export class HeldHistory {
  id: number;
  heldDate: Date;
  held: number = 0;
  deal: DealNameDto;

  constructor() {
    this.held = 0;
  }
}
