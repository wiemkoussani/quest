import { Budget } from './Budget';
import { OtherReservation } from './OtherReservation';
import { TransportReservation } from './TransportReservation';
import { Document, Activity, AIUser } from 'models-lib';
import { RealTransportReservation } from './RealTransportReservation';
import { RealOtherReservation } from './RealOtherReservation';
import { MissionAdvance } from './MissionAdvance';
export interface CategorySums {
  [category: string]: number;
}

export class Mission {
  id: number;
  label: string;
  startDate: Date;
  endDate: Date;
  departure: Location;
  destination: Location;
  placesToVisit: Location[];
  description: string;
  objective: string;
  feedback: string;
  transportReservations: TransportReservation[];
  otherReservations: OtherReservation[];
  missionAdvances: MissionAdvance[];
  justifications: Document[];
  documents: Document[];
  budget: Budget[];
  validator: AIUser;
  realTransportReservation: RealTransportReservation[];
  realOtherReservation: RealOtherReservation[];
  activities: Activity[] = [];
  constructor() {
    this.justifications = [];

    this.realTransportReservation = [];
    this.realOtherReservation = [];
    this.missionAdvances = [];
  }
}
