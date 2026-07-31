import { OtherReservation } from './OtherReservation';
import { TransportReservation } from './TransportReservation';
import { Document, AIUser } from 'models-lib';
import { Budget } from './Budget';
export class MissionRequest {
  id: number;
  label: string;
  startDate: Date;
  endDate: Date;
  departure: Location;
  destination: Location;
  placesToVisit: Location[];
  description: string;
  objective: string;
  missionRequestStatus: string;
  transportReservations: TransportReservation[];
  otherReservations: OtherReservation[];
  justifications: Document[];
  documents: Document[];
  budget: Budget[];
  validator: AIUser;
  missionTaskId: number;
  constructor() {
    this.justifications = [];
    this.documents = [];
    this.budget = [];
  }
}
