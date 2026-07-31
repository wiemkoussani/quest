export class Shareholder {
  date: Date;
  hold: number = 0;
  expected: number = 0;
  id: number = null;
  sharesCount: number = 0;
  shareholder: any;
  type: any = null;
  comment: Text;
  documents: any[];
  subSpvShareholders: Shareholder[];

  constructor() {
    this.documents = [];
    this.subSpvShareholders = [];
  }
}
