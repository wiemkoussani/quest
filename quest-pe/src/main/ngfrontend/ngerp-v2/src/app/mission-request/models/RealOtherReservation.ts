import { Parameter } from 'models-lib';

export class RealOtherReservation {
  id: number;
  place: Location;
  startDate: Date;
  endDate: Date;
  type: Parameter;
  bills: Document[];
  paymentMethod: Parameter;
  constructor() {
    this.bills = [];
  }
}
