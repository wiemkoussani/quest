import { AfricinvestEntity } from '../utils/africinvest-entity';

export class FundDocumentDto {
  id: number;
  uploadedDocumentId: number;
  name: string;
  description: Text;
  categories: any;
  year: number;
  categoryId: number;
  africInvestEntityDto: any;
  relatedTo: AfricinvestEntity[] = [];
  versions: FundDocumentDto[] = [];
  documentName: string;
  expireDate: Date;
  notifyMe: number;
  years: number;
  months: number;
  weeks: number;
  days: number;
  parentDocument: FundDocumentDto;
  uploadDate: Date;
  constructor() {}
}
