import { ShareholdingEvent } from './shareholdingEvent';

export class Shareholder2 {
  id: number;
  shareholderInfo: { id: number; name: string; subType: string; type: string };
  indirectShareholdersList: Shareholder2[];
  indirectRecordsByEventDto: { event: ShareholdingEvent; numberOfShares: number; sharesPercentage: number }[];
  name: string;
  type: string;
  date: Date;
  sharesCount: number;
  sharesPercentage: number;
  shareholder: any;
  comment: string;
  documents: any[];
  amount: number;
  constructor() {
    this.id = null;
    this.shareholderInfo = { id: null, name: '', subType: '', type: '' };
    this.indirectRecordsByEventDto = [];
    this.indirectShareholdersList = [];
    this.name = '';
    this.type = '';
    this.date = null;
    this.sharesCount = null;
    this.sharesPercentage = null;
    this.shareholder = null;
    this.comment = '';
    this.documents = [];
    this.amount = null;
  }
}
