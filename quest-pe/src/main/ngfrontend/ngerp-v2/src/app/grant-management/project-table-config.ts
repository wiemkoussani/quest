import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from '../utils/models/table-column';

export class ProjectTableConfig {
  public static getProjectsTableColumns = (translate: TranslateService): TableColumn[] => {
    var translateData: any;
    translate.get('PROJECT').subscribe((data: any) => {
      translateData = data;
    });

    let tableColumns = [
      new TableColumn(
        translateData.DECLARATION_DEPOSIT_CERTIFICATE_NUMBER,
        'declarationDepositCertificateNumber',
        'declarationDepositCertificateNumber',
      ),
      new TableColumn(translateData.NATURE_OF_INVESTMENT, 'natureOfInvestment', 'natureOfInvestment'),
      new TableColumn(translateData.SECTOR, 'sector', 'sector'),
      new TableColumn(translateData.ACTIVITY, 'activity', 'activity'),
      new TableColumn(
        translateData.INVESTMENT_PROCESS_PROGRESS_PERCENTAGE,
        'investmentProcessProgressPercentage',
        'investmentProcessProgressPercentage',
      ),
    ];

    return [...tableColumns];
  };

  public static getProjectFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('declarationDepositCertificateNumber', 'declarationDepositCertificateNumber');
    fieldMapping.set('natureOfInvestment', 'natureOfInvestment');
    fieldMapping.set('sector', 'sector');
    fieldMapping.set('activity', 'activity');
    fieldMapping.set('investmentProcessProgressPercentage', 'investmentProcessProgressPercentage');

    return fieldMapping;
  }
}
