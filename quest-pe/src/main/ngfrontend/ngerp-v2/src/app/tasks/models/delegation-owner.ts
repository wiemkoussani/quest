import { AIUser } from 'models-lib';
import { SpecificTaskTypeEnum } from './specific-task-type.enum';

export class OwnerDelegation {
  originalOwnerId: number;
  delegate: AIUser;
  entityType: string;
  entitiesIds: any[];

  constructor() {
    this.entitiesIds = [];
  }
}
