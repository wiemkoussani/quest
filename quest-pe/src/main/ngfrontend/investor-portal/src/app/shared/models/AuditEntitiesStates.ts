export class AuditEntitiesStates {
  parentEntityState: any;
  childEntitiesStates: Map<string, any>;
  constructor(parententityState: any) {
    this.parentEntityState = parententityState;
    this.childEntitiesStates = new Map();
  }
}
