export class FundRaisingParameters {
  temperature: any[];
  fundRaisingStatus: any[];
  sortParams: any[];
  vehicles: any[];
  investors: any[];
  funds: any[];

  constructor() {
    this.temperature = [];
    this.fundRaisingStatus = [];
    this.vehicles = [];
    this.investors = [];
    this.funds = [];
    this.sortParams = [
      {
        label: 'Default sort',
        value: 'creationDate',
      },
      {
        label: 'Investor',
        value: 'investor.shortName',
      },
      {
        label: 'Fund',
        value: 'fundName.shortName',
      },
      {
        label: 'FundRaising status',
        value: 'fundRaisingStatus.value',
      },
    ];
  }
}
