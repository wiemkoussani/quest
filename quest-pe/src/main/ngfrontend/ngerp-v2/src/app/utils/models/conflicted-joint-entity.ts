import { ConflictedJointEntityDetails } from './conflicted-joint-entity-details';

export class ConflictedJointEntity {
  category: string;
  relatedEntities: ConflictedJointEntityDetails[] = [];
  constructor() {}
}
