import { ExtraDocumentInfoDto } from './extra-document-info-dto';
import { AfricinvestEntity } from '../utils/africinvest-entity';

export class Document {
  id: number;
  uploadedDocumentId: number;
  name: string;
  description: Text;
  summary:Text;
  categoryId: number;
  categories: any;
  extraDocumentInfoDto: ExtraDocumentInfoDto;
  parentDocument: Document;
  private: boolean;
  path: string;
  uniqueName: string;
  docDate: Date;
  africInvestEntityDto: any;
  relatedTo: AfricinvestEntity[] = [];
  versions: Document[] = [];
  documentName: string;
  expireDate: Date;
  notifyMe: number;
  year: number;
  years: number;
  months: number;
  weeks: number;
  days: number;
  uploadDate: Date;
  blobPath: string;
  documentSource: any;
  constructor() {
    this.name = '';
    this.extraDocumentInfoDto = new ExtraDocumentInfoDto();
  }
}
