import { Component, Inject, Input } from '@angular/core';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';
import { ConfirmationDialogService, WindowService } from 'window-lib';
import { ManageDataServiceInterface } from '../../../../interfaces/manage-data.service.interface';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-custom-data-table',
  templateUrl: './custom-data-table.component.html',
  styleUrls: ['./custom-data-table.component.css'],
})
export class CustomDataTableComponent {
  @Input() submitted: boolean;
  @Input() fieldInfo: CustomField;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  @Input() isDisabled: boolean = false;

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = this._fieldValue.values;

      this.tableData = value.values.length > 0 ? JSON.parse(this.returnedValue.values[0].value) : [];
      this.formattedTableData = this.formatTableData(this.tableData);
    }
  }

  formatTableData(tableData: { colId: number; value: any }[][]) {
    let formattedTableData = [];
    tableData.forEach((row) => {
      let formattedRow: any = {};
      row.forEach((cell) => {
        formattedRow[cell.colId] = cell.value;
      });
      formattedTableData.push(formattedRow);
    });
    return formattedTableData;
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  tableData: any[] = [];
  formattedTableData: any[] = [];

  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    @Inject('ManageDataService') private manageDataService: ManageDataServiceInterface,
    private languageService: LanguageService,
  ) {}
  get lang(): string {
    return this.languageService.lang;
  }
  sendData(tableData: any[]) {
    this.manageDataService.tableData = this.tableData;
    this.manageDataService.fieldInfo = this.fieldInfo;
    this.manageDataService.formattedTableData = this.formattedTableData;
    this.manageDataService.returnedValue = this.returnedValue;
    this.manageDataService.customFieldOutput = this.customFieldOutput;
    this.manageDataService.sendData(tableData);
  }

  manageRows(rowIndex: number) {
    this.manageDataService.tableData = this.tableData;
    this.manageDataService.fieldInfo = this.fieldInfo;
    this.manageDataService.formattedTableData = this.formattedTableData;
    this.manageDataService.returnedValue = this.returnedValue;
    this.manageDataService.customFieldOutput = this.customFieldOutput;
    this.manageDataService.manageRows(rowIndex);
  }

  deleteRow(rowIndex: number) {
    let confirmationMsg = 'Are you sure about deleting this Row?';

    this.confirmationDialogService.displayConfirmModal(confirmationMsg, null).subscribe(() => {
      this.tableData.splice(rowIndex, 1);
      this.formattedTableData.splice(rowIndex, 1);
      this.sendData(this.tableData);
    });
  }
}
