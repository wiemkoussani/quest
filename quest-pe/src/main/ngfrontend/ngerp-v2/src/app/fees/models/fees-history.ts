export class FeesHistory {
  date: Date;
  description: string;
  id: number;
  invoicedInLcy: number = 0;
  invoiceUploadedBy: any;
  paidInLcy: number = 0;
  paidInFcy: number = 0;
  documents: any[];

  constructor() {
    this.documents = [];
  }
}
