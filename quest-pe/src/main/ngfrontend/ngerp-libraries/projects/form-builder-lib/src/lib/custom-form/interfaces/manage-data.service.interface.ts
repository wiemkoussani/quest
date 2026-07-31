import { CustomField, CustomFieldValue } from 'models-lib';
import { Subject } from 'rxjs';

export interface ManageDataServiceInterface {
  tableData: any[];
  fieldInfo: CustomField;
  formattedTableData: any[];
  returnedValue: CustomFieldValue;
  customFieldOutput: any;
  manageRows(rowIndex: number);
  sendData(tableData: any[]);
}
