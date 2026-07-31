export class Contact {
  id: number;
  acMember: any[];
  administration: any[];
  capitalCalls: any[];
  fund: any;
  fundRaising: any[];
  investor: any;
  investorVehicle: any;
  legal: any[];
  monitoring: any[];
  proxyAcMember: any[];
  signatory: any[];

  constructor() {
    this.acMember = [];
    this.administration = [];
    this.capitalCalls = [];
    this.fundRaising = [];
    this.legal = [];
    this.monitoring = [];
    this.proxyAcMember = [];
    this.signatory = [];
  }
}
