export class FundRaisingEvent {
  id: number;
  documents: any[];
  endDate: Date;
  eventLocations: any[];
  eventName: string;
  eventType: any;
  funds: any[];
  startDate: Date;
  targetInvestors: any[];
  users: any[];
  location: string;
  africinvestParts: string;
  investors: string;
  fundName: string;
  permissionLevel: number;

  constructor() {
    this.documents = [];
    this.eventLocations = [];
    this.funds = [];
    this.targetInvestors = [];
    this.users = [];
    this.location = '';
    this.africinvestParts = '';
    this.investors = '';
    this.fundName = '';
  }

  public convertToFREvent = (data: any) => {
    this.id = data.id;
    this.documents = data.documents;
    this.endDate = data.endDate;
    this.eventLocations = data.eventLocations;
    this.eventName = data.eventName;
    this.eventType = data.eventType;
    this.funds = data.funds;
    this.startDate = data.startDate;
    this.targetInvestors = data.targetInvestors;
    this.users = data.users;
    this.permissionLevel = data.permissionLevel;
    this.setFields();
  };

  public setFields() {
    this.location = '';
    this.africinvestParts = '';
    this.investors = '';
    this.fundName = '';
    if (this.eventLocations.length != 0) {
      this.eventLocations.map((loc) => {
        if (this.eventLocations.indexOf(loc) == 0) {
          this.location += loc.name;
        } else {
          this.location += `,${loc.name}`;
        }
      });
    }
    if (this.users.length != 0) {
      this.users.map((user) => {
        if (this.users.indexOf(user) == 0) {
          this.africinvestParts += `${user.firstName} ${user.lastName}`;
        } else {
          this.africinvestParts += `,${user.firstName} ${user.lastName}`;
        }
      });
    }
    if (this.targetInvestors.length != 0) {
      this.targetInvestors.map((inv) => {
        if (this.targetInvestors.indexOf(inv) == 0) {
          this.investors += inv.name;
        } else {
          this.investors += `,${inv.name}`;
        }
      });
    }
    if (this.funds.length != 0) {
      this.funds.map((fund) => {
        if (this.funds.indexOf(fund) == 0) {
          this.fundName += fund.name;
        } else {
          this.fundName += `,${fund.name}`;
        }
      });
    }
  }
}
