export class ContactDTO {
  id: number;
  investorName: string;
  fundRaisingF: string;
  acMemberF: string;
  proxyAcMemberF: string;
  signatoryF: string;
  monitoringF: string;
  administrationF: string;
  capitalCallsF: string;
  legalF: string;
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
    this.investorName = '';
    this.fundRaisingF = '';
    this.acMemberF = '';
    this.proxyAcMemberF = '';
    this.signatoryF = '';
    this.monitoringF = '';
    this.administrationF = '';
    this.capitalCallsF = '';
    this.legalF = '';
    this.acMember = [];
    this.administration = [];
    this.capitalCalls = [];
    this.fundRaising = [];
    this.legal = [];
    this.monitoring = [];
    this.proxyAcMember = [];
    this.signatory = [];
  }

  public convertToDTO(data: any) {
    this.id = data.id;
    this.investorName = data.investor?.investorEntity?.name;
    this.acMember = data.acMember;
    this.administration = data.administration;
    this.capitalCalls = data.capitalCalls;
    this.fundRaising = data.fundRaising;
    this.legal = data.legal;
    this.monitoring = data.monitoring;
    this.proxyAcMember = data.proxyAcMember;
    this.signatory = data.signatory;
    this.investor = data.investor;
    this.investorVehicle = data.investorVehicle;
    this.fund = data.fund;
    if (data.acMember.length != 0) {
      data.acMember.map((member) => {
        let aux: string =
          member.employedBy != null
            ? `${member.firstName} ${member.lastName} (${member.employedBy})`
            : `${member.firstName} ${member.lastName}`;

        if (data.acMember.indexOf(member) == 0) {
          this.acMemberF += aux;
        } else {
          this.acMemberF += `,${aux}`;
        }
      });
    }
    if (data.fundRaising.length != 0) {
      data.fundRaising.map((fr) => {
        let aux: string =
          fr.employedBy != null
            ? `${fr.firstName} ${fr.lastName} (${fr.employedBy})`
            : `${fr.firstName} ${fr.lastName}`;

        if (data.fundRaising.indexOf(fr) == 0) {
          this.fundRaisingF += aux;
        } else {
          this.fundRaisingF += `,${aux}`;
        }
      });
    }
    if (data.proxyAcMember.length != 0) {
      data.proxyAcMember.map((member) => {
        let aux: string =
          member.employedBy != null
            ? `${member.firstName} ${member.lastName} (${member.employedBy})`
            : `${member.firstName} ${member.lastName}`;

        if (data.proxyAcMember.indexOf(member) == 0) {
          this.proxyAcMemberF += aux;
        } else {
          this.proxyAcMemberF += `,${aux}`;
        }
      });
    }
    if (data.signatory.length != 0) {
      data.signatory.map((member) => {
        let aux: string =
          member.employedBy != null
            ? `${member.firstName} ${member.lastName} (${member.employedBy})`
            : `${member.firstName} ${member.lastName}`;

        if (data.signatory.indexOf(member) == 0) {
          this.signatoryF += aux;
        } else {
          this.signatoryF += `,${aux}`;
        }
      });
    }
    if (data.monitoring.length != 0) {
      data.monitoring.map((member) => {
        let aux: string =
          member.employedBy != null
            ? `${member.firstName} ${member.lastName} (${member.employedBy})`
            : `${member.firstName} ${member.lastName}`;

        if (data.monitoring.indexOf(member) == 0) {
          this.monitoringF += aux;
        } else {
          this.monitoringF += `,${aux}`;
        }
      });
    }
    if (data.administration.length != 0) {
      data.administration.map((member) => {
        let aux: string =
          member.employedBy != null
            ? `${member.firstName} ${member.lastName} (${member.employedBy})`
            : `${member.firstName} ${member.lastName}`;

        if (data.administration.indexOf(member) == 0) {
          this.administrationF += aux;
        } else {
          this.administrationF += `,${aux}`;
        }
      });
    }
    if (data.capitalCalls.length != 0) {
      data.capitalCalls.map((member) => {
        let aux: string =
          member.employedBy != null
            ? `${member.firstName} ${member.lastName} (${member.employedBy})`
            : `${member.firstName} ${member.lastName}`;

        if (data.capitalCalls.indexOf(member) == 0) {
          this.capitalCallsF += aux;
        } else {
          this.capitalCallsF += `,${aux}`;
        }
      });
    }
    if (data.legal.length != 0) {
      data.legal.map((member) => {
        let aux: string =
          member.employedBy != null
            ? `${member.firstName} ${member.lastName} (${member.employedBy})`
            : `${member.firstName} ${member.lastName}`;

        if (data.legal.indexOf(member) == 0) {
          this.legalF += aux;
        } else {
          this.legalF += `,${aux}`;
        }
      });
    }
  }
}
