import { AfricinvestEntity, Parameter, SubmittedForm, DealSource } from 'models-lib';

export class DealInfo {
  operationType: Parameter;
  sellers: AfricinvestEntity[] = [];
  interestedLPs: any[] = [];
  equityCapitalRepresentative: AfricinvestEntity;
  associate: any;
  analyst: any;
  expectedInvestmentDate: Date;
  investmentDate: Date;
  comments: string;
  reasonOfRejection: string;
  confidential: boolean;
  dealInfoparams: any[] = [];
  customDealInfo: SubmittedForm;
  held: number;
  allocationCriteria: string;
  singleCountryInvest: boolean;
  spv: any;
  dealSources: DealSource[] = [];

  constructor() {}
}
