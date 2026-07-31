import { AccidentIndicator } from './accident-indicator';

export class ImpactAccident {
  indicator: AccidentIndicator;
  comment: string;
  id: number;
  numberOfAccident: number;

  constructor() {
    this.indicator = new AccidentIndicator();
  }
}
