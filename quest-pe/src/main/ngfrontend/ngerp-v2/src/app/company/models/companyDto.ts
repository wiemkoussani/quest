import { AfricinvestEntity } from 'models-lib';

export class CompanyDto {
  businessDescription: string;
  companyStatus: string;
  id: number;
  investmentDate: Date;
  shortName: string;
  sectors: any[];
  affiliates: any[] = [];
  equityCapitalAtTheBoardOfTheDirector: number;
  numberOfBoardSeats: number;
  expectedInvestmentDate: Date;
  keyStakeholders: string = '';
  equityCapitalRepresentative: AfricinvestEntity;
  shareholdingPercentage: number;
  address: string;
  constructor() {
    this.sectors = [];
    this.affiliates = [];
    this.businessDescription = '';
  }
}
