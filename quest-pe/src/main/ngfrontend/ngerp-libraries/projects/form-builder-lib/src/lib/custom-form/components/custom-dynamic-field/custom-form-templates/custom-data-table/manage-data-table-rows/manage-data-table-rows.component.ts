import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CustomField, CustomFieldValue, CustomFieldValueCompositeKey } from 'models-lib';

@Component({
  selector: 'app-manage-data-table-rows',
  templateUrl: './manage-data-table-rows.component.html',
  styleUrls: ['./manage-data-table-rows.component.css'],
})
export class ManageDataTableRowsComponent implements OnInit {
  @Input() data: {
    columns: CustomField[];
    cellValues: { colId: number; value: any }[];
  };
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  submitted: boolean = false;
  valuesLoaded: boolean = false;
  filledValues: Map<number, CustomFieldValue> = new Map<number, CustomFieldValue>();

  columnValueMap: Map<number, any> = new Map<number, any>();

  constructor() {}

  ngOnInit(): void {
    if (this.data.cellValues != null && this.data.cellValues.length > 0) {
      this.data.cellValues.forEach((cellValue) => {
        const value: CustomFieldValue = new CustomFieldValue(
          new CustomFieldValueCompositeKey(cellValue.colId, null),
          this.data.cellValues.find((cell) => cell.colId === cellValue.colId).value,
        );

        this.filledValues.set(cellValue.colId, value);
        this.columnValueMap.set(cellValue.colId, cellValue.value);
      });
    }
    this.valuesLoaded = true;
  }

  handleFieldValues(event: CustomFieldValue) {
    this.columnValueMap.set(event.id.customFieldId, event.values);
  }
  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }
  validSave() {
    for (let column of this.data.columns) {
      if (column.required) {
        const value = this.columnValueMap.get(column.id);
        if (!value || value.length < 1 || value[0].value === '' || value[0].value == null) {
          return false;
        }
      }
    }
    return true;
  }

  save() {
    this.submitted = true;
    if (!this.validSave()) return;

    this.data.cellValues = Array.from(this.columnValueMap.entries()).map(([colId, value]) => ({ colId, value }));

    this.dataChangeEvent.emit(this.data.cellValues);
    this.closeEvent.emit();
  }
}
