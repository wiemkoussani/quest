import { InvestmentEntity, Parameter, Location, Status } from 'models-lib';

export class DealShortcut {
  id: number;
  firstInvestmentEntity: InvestmentEntity;
  coInvestmentEntities: InvestmentEntity[];
  dealStatus: Status;
  subStatus: Parameter;
  africinvestSector: Parameter;
  country: Location;
  hotDeal: any;
  funds: string = '';
  screeningMemoLink: string;
  investmentTypeEkuity: Parameter;
  sectors: any;
  delegayion: any;
  governorate: any;
  investmentType: any;
  constructor() {}
}
