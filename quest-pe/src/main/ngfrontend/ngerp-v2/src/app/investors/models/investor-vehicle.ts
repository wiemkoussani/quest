import { InvestorDTO } from './InvestorDTO';
import { Investor } from 'models-lib';

export class InvestorVehicle extends Investor {
  name: string;
  type: any;
  owners: any[] = [];
  parentInvestor: any;

  constructor() {
    super();
    this.owners = [];
  }

  convertToInvestorVehicle(investorVehicle) {
    this.id = investorVehicle.id;
    this.about = investorVehicle.about;
    this.activeDebtInvestorProvider = investorVehicle.activeDebtInvestorProvider;
    this.activePeInvestor = investorVehicle.activePeInvestor;
    this.activeVcInvestor = investorVehicle.activeVcInvestor;
    this.adress = investorVehicle.adress;
    this.africaInvestor = investorVehicle.africaInvestor;
    this.aum = investorVehicle.aum;
    this.investorCategory = investorVehicle.investorCategory;
    this.creationDate = investorVehicle.creationDate;
    this.deletedRelations = investorVehicle.deletedRelations;
    this.documents = investorVehicle.documents;
    this.establishmentDate = investorVehicle.establishmentDate;
    this.impactInvestor = investorVehicle.impactInvestor;
    this.investorType = investorVehicle.investorType;
    this.otherFundExposure = investorVehicle.otherFundExposure;
    this.relations = investorVehicle.relations;
    this.sourcedBy = investorVehicle.sourcedBy;
    this.website = investorVehicle.website;
    this.investorOwner = investorVehicle.investorOwner;
    this.investorOwners = investorVehicle.investorOwners;
    this.investorEntity = investorVehicle.investorEntity;
    this.investorEntityType = investorVehicle.investorEntityType;
    this.name = investorVehicle.name;
    this.parentInvestor = investorVehicle.parentInvestor;
    this.type = investorVehicle.type;
    this.owners = investorVehicle.owners;
    this.addresses = investorVehicle.addresses;
  }
}
