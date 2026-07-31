import { ImpactDataIndicator } from './impact-data-indicator';

export class ImpactDataIndicatorValue {
  indicator: ImpactDataIndicator;
  id: number;
  value: number;
  constructor() {
    this.indicator = new ImpactDataIndicator();
  }
}
