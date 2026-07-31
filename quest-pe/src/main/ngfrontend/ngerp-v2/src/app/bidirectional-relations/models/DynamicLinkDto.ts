import { AfricinvestEntity } from 'models-lib';

export class DynamicLinkDto {
  linkId: number;
  entity: AfricinvestEntity;
  linkType: string;
  linkSubType: string;
  description: string;
  bidirectional: boolean;
  entityType: string;
  entityName: string;
  constructor() {}
}
