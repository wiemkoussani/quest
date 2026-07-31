import { InvestorDTO } from './InvestorDTO';
import { AfricInvestEntityDto } from 'models-lib';

export class InvestorVehicleDTO extends InvestorDTO {
  name: string;
  type: any;
  parentInvestor: AfricInvestEntityDto;
  owners: any[];
  addresses: any = [];

  constructor() {
    super();
    this.owners = [];
    this.addresses = [];
  }

  public convertToInvestorVehicleDTO = (entity) => {
    this.id = entity.id;
    this.investorEntity = entity.investorEntity;
    this.category = entity.category;
    this.adress = entity.adress;
    this.about = entity.about;
    this.originCountries = entity.countries;
    this.fullAddress = entity.fullAddress;
    this.countries = entity.countries;
    this.name = entity.name;
    this.type = entity.type;
    this.parentInvestor = entity.parentInvestor;
    this.owners = entity.owners;
    this.addresses = entity.addresses;
    this.permissionLevel = entity.permissionLevel;
  };
}
