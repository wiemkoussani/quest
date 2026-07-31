import { TableColumn } from 'models-lib';

export class TableConfig {
  public static getMembersTableColumns = (translateService: any): TableColumn[] => {
    let translateData;
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });

    let tableColumns = [
      new TableColumn('Image', 'imageDto', 'image', null, null, null, 'tab-col-img', false, false),
      new TableColumn(translateData.NAME, 'fullName', 'name', null, null, null, '', false, false),
      new TableColumn('', '', 'transfer', null, null, null, 'tab-col-btn-chat', false, false),
    ];
    return [...tableColumns];
  };
  public static getMembersToAddTableColumns = (translateService: any): TableColumn[] => {
    let translateData;
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });

    let tableColumns = [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn('Image', 'imageDto', 'image', null, null, null, 'tab-col-img', false, false),
      new TableColumn(translateData.NAME, 'fullName', 'name', null, null, null, '', false, false),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('fullName', 'name');
    fieldMapping.set('imageDto', 'image');
    return fieldMapping;
  }
}
