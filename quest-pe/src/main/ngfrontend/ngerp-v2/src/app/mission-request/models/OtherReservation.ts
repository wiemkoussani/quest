import { Parameter } from 'models-lib';
import { Budget } from './Budget';

export class OtherReservation {
  id: number;
  place: Location;
  startDate: Date;
  endDate: Date;
  type: Parameter;
  budget: number;
  currency: any;
  reservationBudget: Budget;
  status: Parameter;
}
