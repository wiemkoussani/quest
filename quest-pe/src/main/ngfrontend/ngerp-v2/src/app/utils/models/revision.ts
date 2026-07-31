import { RevisionTypes } from './RevisionTypesEnum';
import { RevisionDetails } from './revision-details';

export class Revision {
  entity: any;
  revisionType: RevisionTypes;
  revisionEntity: RevisionDetails;
  constructor() {}

  convertRevisionListDTO(entity): Revision {
    this.entity = entity.entity;
    this.revisionType = entity.revisionType;
    return this;
  }
}
