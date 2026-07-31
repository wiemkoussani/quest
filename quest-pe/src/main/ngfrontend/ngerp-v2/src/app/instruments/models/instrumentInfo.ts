import { Company } from 'src/app/company/models/company';
import { Currency } from 'src/app/financials/models/currency';
import { InstrumentTypeEnum } from './instrument-type-enum';
import { Convertible } from './convertible';
import { Participatory } from './participatory';
import { Preference } from './preference';

export class InstrumentInfo {
  id: number;
  name: string;
  currency: Currency;
  company: Company;
  companyCurrency: Currency;
  instrumentType: InstrumentTypeEnum;
  shortCode: string;
  issueDate: Date;
  comment: string;
  documents: any[];
  convertible: Convertible = new Convertible();
  participatory: Participatory = new Participatory();
  preference: Preference = new Preference();
  docsName: string;
  permissionLevel: number;

  constructor() {
    this.documents = [];
  }

  public generateDocumentDisplayField() {
    this.docsName = '';
    this.documents.map((doc) => {
      this.docsName += this.documents.indexOf(doc) == 0 ? doc.name : `,${doc.name}`;
    });
  }
}
