import { isNil } from 'lodash';

export class InvestorDTO {
  id: number;
  investorEntity: any;
  category: any;
  adress: string;
  about: string;
  countries: any[] = [];
  status: string;
  originCountries: any[] = [];
  fullAddress: any = [];
  permissionLevel: number;
  shortName: string;
  constructor() {}

  public convertToInvestorDTO(entity) {
    this.id = entity.id;
    this.investorEntity = entity.investorEntity;
    this.category = entity.category;
    this.adress = entity.adress;
    this.about = entity.about;
    this.originCountries = entity.countries;
    this.fullAddress = entity.fullAddress;
    this.countries = entity.countries;
    this.permissionLevel = entity.permissionLevel;
    this.shortName = entity.shortName;
    if (!isNil(entity.status)) {
      switch (entity.status) {
        case 'CURRENT_INVESTOR': {
          this.status = 'Current Investor';
          break;
        }
        case 'PROSPECTIVE_INVESTOR': {
          this.status = 'Prospective Investor';
          break;
        }
        default: {
          break;
        }
      }
    }
  }
}
