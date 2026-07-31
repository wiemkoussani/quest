import { Parameter, AIUserDto } from 'models-lib';

export class CompanyMetricResponsible {
  id: number;
  companyId: number;
  category: Parameter;
  responsibles: AIUserDto[] = [];

  constructor(companyId: number, category: Parameter) {
    this.companyId = companyId;
    this.category = category;
  }
}
