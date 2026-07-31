import { ContactName, AIUser } from 'models-lib';

export class FundRaisingActivity {
  id: number;
  documents: any[];
  externalParticipants: any[];
  externalParticipantsNames: string[] = [];
  fundRaising: boolean;
  funds: any[];
  internalParticipants: any[];
  internalParticipantsNames: string[] = [];
  introducedDate: Date;
  introducer: any;
  investors: any[];
  notes: Text;
  relatedTo: any[];
  related: string;
  subject: string;
  type: any;
  fundName: string;
  investor: string;
  internalParts: string;
  externalParts: string;
  externalParticipantsList: ContactName[];
  externalParticipantsRest: number;
  internalParticipantsList: AIUser[];
  internalParticipantsRest: number;
  permissionLevel: number;

  constructor() {
    this.documents = [];
    this.externalParticipants = [];
    this.funds = [];
    this.internalParticipants = [];
    this.investors = [];
    this.relatedTo = [];
    this.fundName = '';
    this.investor = '';
    this.internalParts = '';
    this.externalParts = '';
    this.related = '';
    this.internalParticipantsList = [];
    this.externalParticipantsList = [];
  }

  public convertToFRActivity(data: any) {
    this.id = data.id;
    this.documents = data.documents;
    // this.externalParticipants = data.externalParticipants;
    this.fundRaising = data.fundRaising;
    this.funds = data.funds;
    // this.internalParticipants = data.internalParticipants;
    this.introducedDate = data.introducedDate;
    this.introducer = data.introducer;
    this.investors = data.investors;
    this.notes = data.notes;
    this.relatedTo = data.relatedTo;
    this.subject = data.subject;
    this.type = data.type;
    this.permissionLevel = data.permissionLevel;
    if (data.externalParticipants != null) {
      data.externalParticipants.map((participant) => {
        this.externalParticipantsNames.push(`${participant.firstName} ${participant.lastName}`);
        this.externalParticipants.push(participant);
        if (this.externalParticipantsList.length < 3) {
          this.externalParticipantsList.push(participant);
        }
      });
      this.externalParticipantsRest = this.externalParticipants.length - this.externalParticipantsList.length;
    }
    if (data.internalParticipants != null) {
      data.internalParticipants.map((participant) => {
        this.internalParticipantsNames.push(`${participant.firstName} ${participant.lastName}`);
        this.internalParticipants.push(participant);
        if (this.internalParticipantsList.length < 3) {
          this.internalParticipantsList.push(participant);
        }
      });
      this.internalParticipantsRest = this.internalParticipants.length - this.internalParticipantsList.length;
    }
  }

  public convertTothis(data: any) {
    this.id = data.id;
    this.documents = data.documents;
    this.externalParticipants = data.externalParticipants;
    this.fundRaising = data.fundRaising;
    this.internalParticipants = data.internalParticipants;
    this.introducedDate = data.introducedDate;
    this.introducer = data.introducer;
    this.notes = data.notes;
    this.relatedTo = data.relatedTo;
    this.subject = data.subject;
    this.type = data.type;
    this.permissionLevel = data.permissionLevel;
  }

  public setActivityFields() {
    if (this.internalParticipants.length != 0) {
      this.internalParticipants.map((part) => {
        if (this.internalParticipants.indexOf(part) == 0) {
          this.internalParts += `${part.firstName} ${part.lastName}`;
        } else {
          this.internalParts += `,${part.firstName} ${part.lastName}`;
        }
      });
    }
    if (this.externalParticipants.length != 0) {
      this.externalParticipants.map((part) => {
        if (this.externalParticipants.indexOf(part) == 0) {
          this.externalParts += `${part.firstName} ${part.lastName}`;
        } else {
          this.externalParts += `,${part.firstName} ${part.lastName}`;
        }
      });
    }
    if (this.relatedTo.length != 0) {
      this.relatedTo.map((rltd) => {
        this.related += this.relatedTo.indexOf(rltd) == 0 ? rltd.name : `,${rltd.name}`;
      });
    }
  }

  public setFields() {
    if (this.funds.length != 0) {
      this.funds.map((fund) => {
        if (this.funds.indexOf(fund) == 0) {
          this.fundName += fund.name;
        } else {
          this.fundName += `,${fund.name}`;
        }
      });
    }
    if (this.investors.length != 0) {
      this.investors.map((inv) => {
        if (this.investors.indexOf(inv) == 0) {
          this.investor += inv.investorEntity.name;
        } else {
          this.investor += `,${inv.investorEntity.name}`;
        }
      });
    }
    if (this.internalParticipants.length != 0) {
      this.internalParticipants.map((part) => {
        if (this.internalParticipants.indexOf(part) == 0) {
          this.internalParts += `${part.firstName} ${part.lastName}`;
        } else {
          this.internalParts += `,${part.firstName} ${part.lastName}`;
        }
      });
    }
    if (this.externalParticipants.length != 0) {
      this.externalParticipants.map((part) => {
        if (this.externalParticipants.indexOf(part) == 0) {
          this.externalParts += `${part.firstName} ${part.lastName}`;
        } else {
          this.externalParts += `,${part.firstName} ${part.lastName}`;
        }
      });
    }
  }
}
