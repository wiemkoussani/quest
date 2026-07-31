import { Injectable } from '@angular/core';
import { ManageDataTableRowsComponent } from '../components/custom-dynamic-field/custom-form-templates/custom-data-table/manage-data-table-rows/manage-data-table-rows.component';
import { WindowService } from 'window-lib';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class ManageDataService {
  tableData: any[];
  fieldInfo: CustomField;
  formattedTableData: any[];
  returnedValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();

  constructor(private windowService: WindowService) {}
  manageRows(rowIndex: number) {
    const values: any = rowIndex < this.tableData.length ? this.tableData[rowIndex] : {};
    const data = { columns: this.fieldInfo.subFields, cellValues: values };
    const config = { width: 500, title: `Manage rows`, centered: true };

    this.windowService.openWindow(ManageDataTableRowsComponent, data, config).then((managedFieldWindow) => {
      managedFieldWindow.onDataChange.subscribe((newRow: any) => {
        let newFormattedRow = {};
        for (const cell of newRow) {
          newFormattedRow[cell.colId] = cell.value;
        }

        //EDIT ROW
        if (rowIndex < this.tableData.length) {
          this.tableData[rowIndex] = newRow;
          this.formattedTableData[rowIndex] = newFormattedRow;
        }
        //ADD ROW
        else {
          this.tableData.unshift(newRow);
          this.formattedTableData.unshift(newFormattedRow);
        }
        //changing reference so the paginator can detect the changes!
        this.tableData = [...this.tableData];

        this.sendData(this.tableData);
      });
    });
  }

  sendData(tableData: any[]) {
    if (this.returnedValue.values.length > 0) {
      this.returnedValue.values[0].value = JSON.stringify(tableData);
    } else {
      this.returnedValue.values.push({
        value: JSON.stringify(tableData),
      } as SingularValue);
    }
    this.customFieldOutput.next(this.returnedValue);
  }
}
