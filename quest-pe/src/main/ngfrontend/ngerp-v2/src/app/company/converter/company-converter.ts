import { Injectable } from '@angular/core';
import { Company } from '../models/company';

@Injectable({
  providedIn: 'root',
})
export class CompanyConverter {
  toCompany(entity: any): Company {
    const company = new Company();

    company.id = entity.id;
    company.name = entity.name;
    company.shortName = entity.shortName;
    company.alias = entity.alias;
    company.office = entity.office;
    company.country = entity.country;
    company.currency = entity.currency;
    company.financialsCurrency = entity.financialsCurrency;
    company.africinvestSector = entity.africinvestSector;
    company.businessDescription = entity.businessDescription;
    company.companyStatus = entity.companyStatus;
    company.legalForm = entity.legalForm;

    company.sectors = entity.sectors ?? [];
    company.companyOwners = entity.companyOwners ?? [];
    company.companyIndustries = entity.companyIndustries ?? [];
    company.tags = entity.tags ?? [];

    return company;
  }
}
