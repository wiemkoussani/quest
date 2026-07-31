export class DisplayFundContact {
  fundContact: any;
  fundRaisingNames: string = '';
  acMembersNames: string = '';
  proxyMembersNames: string = '';
  signatoryNames: string = '';
  monitoringNames: string = '';
  acMember: string = '';
  administrationNames: string = '';
  ccNames: string = '';
  legalNames: string = '';

  constructor() {}

  convertToFundContact(fc: any) {
    this.fundContact = fc;
    fc.fundRaising.map((fr) => {
      let frName = `${fr.firstName} ${fr.lastName} (${fr.employedBy}).` + `\n`;
      this.fundRaisingNames += frName;
    });
    fc.acMember.map((ac) => {
      let acName = `${ac.firstName} ${ac.lastName} (${ac.employedBy}).` + `\n`;
      this.acMembersNames += acName;
    });
    fc.proxyAcMember.map((p) => {
      let pName = `${p.firstName} ${p.lastName} (${p.employedBy}).` + `\n`;
      this.proxyMembersNames += pName;
    });
    fc.signatory.map((s) => {
      let sName = `${s.firstName} ${s.lastName} (${s.employedBy}).` + `\n`;
      this.signatoryNames += sName;
    });
    fc.monitoring.map((m) => {
      let mName = `${m.firstName} ${m.lastName} (${m.employedBy}).` + `\n`;
      this.monitoringNames += mName;
    });
    fc.administration.map((a) => {
      let aName = `${a.firstName} ${a.lastName} (${a.employedBy}).` + `\n`;
      this.administrationNames += aName;
    });
    fc.capitalCalls.map((cc) => {
      let ccName = `${cc.firstName} ${cc.lastName} (${cc.employedBy}).` + `\n`;
      this.ccNames += ccName;
    });
    fc.legal.map((l) => {
      let lName = `${l.firstName} ${l.lastName} (${l.employedBy}).` + `\n`;
      this.legalNames += lName;
    });
  }
}
