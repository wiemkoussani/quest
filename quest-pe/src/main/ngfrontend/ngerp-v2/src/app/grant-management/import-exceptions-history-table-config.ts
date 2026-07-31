import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from '../utils/models/table-column';

export class ImportExceptionsHistoryTableConfig {
  public static getImportExceptionsHistoryTableColumns = (translate: TranslateService): TableColumn[] => {
    var translateData: any;
    translate.get('GRANT').subscribe((data: any) => {
      translateData = data;
    });

    let tableColumns = [
      new TableColumn(translateData.RECEPTION_DATE, 'receptionDate', 'receptionDate'),
      new TableColumn(translateData.CONSUMED_FOLDER_TYPE, 'folderType', 'folderType'),
      new TableColumn(translateData.SECTION, 'grantStatus', 'grantStatus'),
      new TableColumn(translateData.STATUS, 'finalStatus', 'finalStatus'),
      new TableColumn(translateData.TYPE, 'type', 'type'),
      new TableColumn(translateData.EXCEPTION_DETAILS, 'details', 'details'),
      new TableColumn(translateData.FOLDER_NAME, 'folderName', 'folderName'),
      new TableColumn(translateData.BENEFIT_DECISION_NUMBER, 'benefitDecisionNumber', 'benefitDecisionNumber'),
    ];

    return [...tableColumns];
  };

  public static getImportExceptionsHistoryFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('receptionDate', 'receptionDate');
    fieldMapping.set('folderType', 'folderType');
    fieldMapping.set('grantStatus', 'grantStatus');
    fieldMapping.set('finalStatus', 'finalStatus');
    fieldMapping.set('type', 'type');
    fieldMapping.set('details', 'details');
    fieldMapping.set('folderName', 'folderName');
    fieldMapping.set('benefitDecisionNumber', 'benefitDecisionNumber');

    return fieldMapping;
  }
}
