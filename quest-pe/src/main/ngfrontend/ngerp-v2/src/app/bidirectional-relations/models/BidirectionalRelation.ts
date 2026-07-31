import { BidirectionalRelationParameterDto } from '../../parameters/models/BidirectionalRelationParameterDto';
import { AfricinvestEntity } from 'models-lib';

export class BidirectionalRelation {
  relationType: BidirectionalRelationParameterDto;
  id: number;
  relationOwner: AfricinvestEntity;
  ownerIsOriginalLink: boolean = true;
  ownerLink: string;
  ownerDescription: string;

  reversedRelationId: number;
  relatedEntity: AfricinvestEntity;
  relatedEntityIsOriginalLink: boolean = false;
  relatedEntityLink: string;
  relatedEntityDescription: string;

  constructor() {}
}
