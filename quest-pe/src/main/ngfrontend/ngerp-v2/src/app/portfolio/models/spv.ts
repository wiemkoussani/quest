export class Spv {
  active: boolean = false;
  address: any = null;
  authorizedSignatories: any[] = [];
  bankAccounts: any[] = [];
  deals: any[] = [];
  descriptionSignatureRule: any = null;
  directors: any[] = [];
  documents: any[] = [];
  id: number;
  juridiction: string = '';
  legalName: string = '';
  localAdministratorRole: any = null;
  namesSignatoriesOnBankAccounts: any[] = [];
  object: any = null;
  shortName: string = '';
  underOurControl: boolean = false;
  internalManagers: any[];
  typeOfLicense: string;

  constructor() {
    this.internalManagers = [];
  }
}
