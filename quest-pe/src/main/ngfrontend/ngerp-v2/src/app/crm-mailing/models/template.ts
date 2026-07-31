import { MailingTemplateRelatedToEnum } from './MailingTemplateRelatedToEnum';
import { MergeTags } from './mergeTags';
import { MailTemplateRelatedEventEnum } from './MailTemplateRelatedEventEnum';

export class Template {
  id: number;
  name: string;
  jsonData: string;
  htmlData: string;
  creationDate: number;
  isGallery: boolean;
  relatedTo: MailingTemplateRelatedToEnum;
  relatedEvent: MailTemplateRelatedEventEnum;
  mergeTags: MergeTags[] = [];
  imageUrl: string;

  constructor() {
    this.name = '';
  }
}
