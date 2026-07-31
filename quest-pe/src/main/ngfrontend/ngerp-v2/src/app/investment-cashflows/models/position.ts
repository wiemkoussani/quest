import { PositionFieldValues } from './PositionFieldValues';

export class Position {
  id: number;
  positionFieldValues: PositionFieldValues[];
  instrumentsWithTheSameCurrency: boolean;

  constructor() {
    this.positionFieldValues = [];
  }

  convertTo(position?: Partial<Position>) {
    this.id = position?.id;
    this.positionFieldValues = position?.positionFieldValues;
    this.instrumentsWithTheSameCurrency = position.instrumentsWithTheSameCurrency;
  }
}
