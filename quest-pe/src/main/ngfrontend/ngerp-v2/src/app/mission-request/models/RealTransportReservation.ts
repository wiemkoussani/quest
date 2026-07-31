import { Parameter } from 'models-lib';
export class RealTransportReservation {
  id: number;
  departurePoint: Location;
  arrivalPoint: Location;
  departureDate: Date;
  type: Parameter;
  time: any;
  bills: Document[];
  paymentMethod: Parameter;
  constructor() {
    this.bills = [];
  }
}
