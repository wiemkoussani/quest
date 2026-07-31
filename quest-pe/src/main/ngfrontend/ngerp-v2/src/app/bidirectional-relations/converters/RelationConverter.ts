import { BidirectionalRelation } from '../models/BidirectionalRelation';
import { DynamicLinkDto } from '../models/DynamicLinkDto';

export class RelationConverter {
  static bidirectionalRelationToDynamicLink(bidirectionalRelation: BidirectionalRelation): DynamicLinkDto {
    let dynamicLink: DynamicLinkDto = new DynamicLinkDto();
    dynamicLink.linkId = bidirectionalRelation.id;
    dynamicLink.entity = bidirectionalRelation.relatedEntity;
    dynamicLink.linkType = bidirectionalRelation.relatedEntityLink;
    dynamicLink.description = bidirectionalRelation.relatedEntityDescription;

    return dynamicLink;
  }
}
