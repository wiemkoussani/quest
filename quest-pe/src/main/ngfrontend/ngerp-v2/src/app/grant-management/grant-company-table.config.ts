import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from '../utils/models/table-column';

export class GrantCompanyTableConfig {
  public static getGrantCompaniesTableColumns = (translate: TranslateService): TableColumn[] => {
    var translateData: any;
    translate.get('COMPANY').subscribe((data: any) => {
      translateData = data;
    });
    let tableColumns = [
      new TableColumn(translateData.ID, 'companyId', 'companyId'),
      new TableColumn(translateData.COMPANY_NAME, 'companyName', 'companyName'),
      new TableColumn(translateData.LEGAL_FORM, 'legalForm', 'legalForm'),
      new TableColumn(translateData.ADDRESS, 'address', 'address'),
    ];

    return [...tableColumns];
  };

  public static getGrantCompanyFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('companyId', 'companyId');
    fieldMapping.set('companyName', 'companyName');
    fieldMapping.set('legalForm', 'legalForm');
    fieldMapping.set('address', 'address');

    return fieldMapping;
  }
}
