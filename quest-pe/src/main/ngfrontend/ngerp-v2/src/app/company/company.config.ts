import { data } from 'jquery';
import { TranslateService } from '@ngx-translate/core';
import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { Company } from './models/company';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const COMPANY_DETAILS_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(70, 1000, 1900),
  title: '',
};

export class TableConfig {
  public static NAME = 'COMPANY.TABLE.NAME';
  public static SHORT_NAME = 'COMPANY.TABLE.SHORT_NAME';
  public static COUNTRY = 'COMPANY.TABLE.COUNTRY';
  public static CATEGORY = 'COMPANY.TABLE.CATEGORY';

  public static getCompaniesTableColumns(translate: TranslateService): TableColumn[] {
    let dataTranslate: any;
    translate.get('TABLE').subscribe((data) => {
      dataTranslate = data;
    });

    let companyTableColumns: TableColumn[] = [
      new TableColumn(dataTranslate.COMPANY, 'shortName', 'companyName'),
      new TableColumn(dataTranslate.SECTORS, 'sectors.name', 'sectors'),
      new TableColumn(dataTranslate.COUNTRY, 'fullAddress.country.genericName', 'country'),
      new TableColumn(dataTranslate.CCY, 'currency.name', 'currency'),
      new TableColumn(dataTranslate.OFFICE, 'office.officeName', 'office'),
    ];
    return companyTableColumns;
  }

  public static getFieldMapping(): Map<string, string> {
    let companiesFieldMapping: Map<string, string> = new Map<string, string>();
    companiesFieldMapping.set('shortName', 'name');
    companiesFieldMapping.set('sectors.name', 'sectorNames');
    companiesFieldMapping.set('fullAddress.country.genericName', 'fullAddress.country.genericName');
    companiesFieldMapping.set('currency.name', 'currency');
    companiesFieldMapping.set('office.officeName', 'office.officeName');

    return companiesFieldMapping;
  }

  public static converter = (entry): Company => {
    let company: Company = new Company();
    company.convertToCompany(entry);
    return company;
  };

  public static getNewCompaniesTableColumns(toggle: FeatureToggleService): TableColumn[] {
    let companyTableColumns: TableColumn[] = [
      new TableColumn(
        this.NAME,
        'name',
        'companyName',
        'name',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.NAME),
      ),
      new TableColumn(
        this.SHORT_NAME,
        'shortName',
        'shortName',
        'shortName',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.SHORT_NAME),
      ),
      new TableColumn(
        this.COUNTRY,
        'fullAddress.country.name',
        'country',
        'country',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.COUNTRY),
      ),
      new TableColumn(
        this.CATEGORY,
        'category',
        'category',
        'category',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.CATEGORY),
      ),
    ];
    return companyTableColumns;
  }

  public static getNewCompaniesFieldMapping(): Map<string, string> {
    let companiesFieldMapping: Map<string, string> = new Map<string, string>();
    companiesFieldMapping.set('shortName', 'shortName');
    companiesFieldMapping.set('name', 'name');
    companiesFieldMapping.set('fullAddress.country.name', 'fullAddress.country.name');
    companiesFieldMapping.set('category', 'category');
    return companiesFieldMapping;
  }
}
