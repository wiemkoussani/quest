import { DocumentLinkedToEnum } from '../../../../../ngerp-libraries/projects/models-lib/src/lib/documents/DocumentLinkedToEnum.enum';

export class DocumentsFilter {
  funds: number[] = [];
  categories: number[] = [];
  years: number[] = [];
  relatedToList: number[] = [];
  linkedToEnums: DocumentLinkedToEnum[];
  documentSources: any[];
  constructor() {
    this.funds = [];
    this.categories = [];
    this.years = [];
    this.relatedToList = [];
    this.linkedToEnums = [];
    this.documentSources = [];
  }
}
