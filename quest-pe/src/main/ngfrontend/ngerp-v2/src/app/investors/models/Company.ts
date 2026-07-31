import { ContactInfo, AfricInvestEntityDto } from 'models-lib';

export class Company {
  id: number;
  name: string;
  countries: any[] = [];
  type: any = {};
  telephones: ContactInfo[] = [];
  deletedInfos: number[] = [];
  parentGroupType: string;
  parentGroup: AfricInvestEntityDto;
  email: string;
  address: string;
  constructor() {}
}
