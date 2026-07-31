import { B } from '@angular/cdk/keycodes';
import { Parameter } from 'models-lib';
import { Budget } from './Budget';

export class TransportReservation {
  id: number;
  departurePoint: Location;
  arrivalPoint: Location;
  departureDate: Date;
  type: Parameter;
  timePreference: Parameter;
  classPreference: Parameter;
  budget: number;
  currency: any;
  reservationBudget: Budget;
  status: Parameter;
}
