import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';

export class TableConfig {
  public static getOutboxMsgTableColumns = (translate: TranslateService): TableColumn[] => {
    let translateData: any;
    translate.get('MESSAGE').subscribe((data) => {
      translateData = data;
    });
    let tableColumns = [
      new TableColumn('Date', 'creationDate', 'Date'),
      new TableColumn(translateData.SUBJECT, 'subject', 'Subject'),
      new TableColumn(translateData.BODY, 'body', 'Body'),
      new TableColumn(translateData.RECIEVERS, 'receivers.firstName', 'Receivers', null, null, null, '', false, false),
      new TableColumn(translateData.TO, 'relatedTo.entitySubType', 'RelatedTo', null, null, null, '', false, false),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('creationDate', 'creationDate');
    fieldMapping.set('subject', 'subject');
    fieldMapping.set('receivers.firstName', 'receivers');
    fieldMapping.set('body', 'body');
    fieldMapping.set('relatedTo.entitySubType', 'relatedTo');

    return fieldMapping;
  }
}
