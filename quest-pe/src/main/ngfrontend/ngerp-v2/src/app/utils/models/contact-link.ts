import { ContactLinkType } from 'src/app/crm-contact/models/contactLinkType-enum';
import { AfricinvestEntity } from 'models-lib';

export class ContactLink {
  entity: AfricinvestEntity;
  linkTypeEnum: ContactLinkType;
  dynamicLinkType: string;
  linkType: string;
  entityName: string;
  entityType: string;

  constructor(entity: AfricinvestEntity, linkTypeEnum: ContactLinkType, dynamicLinkType: string) {
    this.entity = entity;
    this.linkTypeEnum = linkTypeEnum;
    this.dynamicLinkType = dynamicLinkType;
    this.entityName = entity.name;
    this.entityType = entity.type;
  }
}
