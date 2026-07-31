import { AuditEntitiesStates } from './AuditEntitiesStates';
export class AuditEntityState {
  entityState: AuditEntitiesStates;
  entityField: string;
  calledFnNames: string[];

  constructor(parententityState: any, entityField: string) {
    this.entityState = new AuditEntitiesStates(parententityState);
    this.entityField = entityField;
    this.calledFnNames = [];
  }
}
