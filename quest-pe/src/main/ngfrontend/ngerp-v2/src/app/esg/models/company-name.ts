import { CompanyStatusEnum } from 'models-lib';

export class CompanyName {
  id: number;

  name: String;

  shortName: String;

  alias: String;

  sector: String;

  status: CompanyStatusEnum;

  convertComapnyName(entity): CompanyName {
    let company: CompanyName = new CompanyName();
    company.id = entity.id;
    company.name = entity.name;
    company.shortName = entity.shortName;
    company.alias = entity.alias;
    company.sector = entity.sector;
    company.status = entity.status;
    return company;
  }
}
