import { Component, Input, Output } from '@angular/core';
import { isNil } from 'lodash';
import { CustomField, CustomFieldValue, SingularValue } from 'models-lib';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-import-file-custom-field',
  templateUrl: './import-file-custom-field.component.html',
  styleUrls: ['./import-file-custom-field.component.css'],
})
export class ImportFileCustomFieldComponent {
  @Output() uploadFinishedEvent;

  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isDisabled: boolean = false;
  @Input() returnedValue: CustomFieldValue;
  @Input() isMandatoryOverview: boolean;
  @Input() relatedToEntity: any;

  @Input()
  set fieldValue(value: CustomFieldValue) {
    if (value) {
      this._fieldValue = value;
      this.returnedValue.values = this._fieldValue.values;
      this.documentsInput = this.returnedValue.values.length > 0 ? JSON.parse(this.returnedValue.values[0].value) : [];
    }
  }

  get fieldValue(): CustomFieldValue {
    return this._fieldValue;
  }

  _fieldValue: CustomFieldValue;
  customFieldOutput = new Subject<any>();
  documentsInput: any[] = [];

  constructor() {}

  sendData() {
    this.customFieldOutput.next(this.returnedValue);
  }

  documentsHandler() {
    if (this.documentsInput.length > 0) {
      // this.onUploadFinished();
      if (this.returnedValue.values.length > 0) {
        this.returnedValue.values[0].value = JSON.stringify(this.documentsInput);
      } else {
        this.returnedValue.values.push({
          value: JSON.stringify(this.documentsInput),
        } as SingularValue);
      }
    } else {
      if (this.returnedValue.values.length > 0) {
        this.returnedValue.values = [];
      }
    }
    this.sendData();
  }
  onUploadFinished($event: any, docUpload: any) {
    const originalDocs = docUpload.uploadComponent.originalDocuments;

    this.documentsInput.forEach((file) => {
      const isNew = !originalDocs.some((orig: any) => orig.id === file.id);
      if (!isNew) return;

      if (!Array.isArray(file.relatedTo)) file.relatedTo = [];

      if (!isNil(this.relatedToEntity)) {
        const items = Array.isArray(this.relatedToEntity) ? this.relatedToEntity : [this.relatedToEntity];
        items.forEach((item) => {
          if (!file.relatedTo.some((r) => r.id === item.id)) {
            file.relatedTo.push(item);
          }
        });
      }
    });
  }
}
