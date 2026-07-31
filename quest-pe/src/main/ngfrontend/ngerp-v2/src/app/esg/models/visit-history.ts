import { AfricinvestEntity } from './africinvest-entity';
import { DueDilMonitoringType } from './due-dil-monitoring-type.enum';
import { VisitQuestType } from './visit-quest-type.enum';
export class VisitHistory {
  date: number;

  dueDilMon: DueDilMonitoringType;

  id: number;

  visitQues: VisitQuestType;

  madeBy: Array<AfricinvestEntity>;
  constructor() {
    this.madeBy = [];
  }
}
