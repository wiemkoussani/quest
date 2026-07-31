import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CustomField, CustomFieldTypeEnum, CustomForm } from 'models-lib';
import { LanguageService } from 'utils-lib';
import { ConfirmationDialogService, WindowConfig, WindowService } from 'window-lib';
import { DropdownFieldSettingsComponent } from '../dropdown-field-settings/dropdown-field-settings.component';

@Component({
  selector: 'app-data-table-settings',
  templateUrl: './data-table-settings.component.html',
  styleUrls: ['./data-table-settings.component.css'],
})
export class DataTableSettingsComponent implements OnInit {
  @Input() data: {
    customForm: CustomForm;
    pickedField: CustomField;
  };
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  errMsg: string = '';
  submitted: boolean = false;
  disabledRequiredCheckbox: boolean = false;
  fieldTypesList: { value: CustomFieldTypeEnum; label: string }[] = [
    { value: CustomFieldTypeEnum.text, label: 'Text' },
    { value: CustomFieldTypeEnum.number, label: 'Number' },
    { value: CustomFieldTypeEnum.email, label: 'Email' },
    { value: CustomFieldTypeEnum.phone, label: 'Phone' },
    { value: CustomFieldTypeEnum.textarea, label: 'Textarea' },
    { value: CustomFieldTypeEnum.date, label: 'Date' },
    { value: CustomFieldTypeEnum.dropdown, label: 'Dropdown' },
    { value: CustomFieldTypeEnum.multi_select, label: 'Multi Select' },
    { value: CustomFieldTypeEnum.multi_text, label: 'Multi Text' },
    { value: CustomFieldTypeEnum.radio, label: 'Radio Buttons' },
    { value: CustomFieldTypeEnum.checkbox, label: 'Checkbox' },
  ];

  constructor(
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private languageService: LanguageService,
  ) {}
  get lang(): string {
    return this.languageService.lang;
  }
  ngOnInit(): void {
    if (this.data.pickedField.subFields == null) {
      this.data.pickedField.subFields = [];
    }
    this.disabledRequiredCheckbox =
      this.data.customForm.entityScope === 'COMPANY_PROFILE' ||
      this.data.customForm.entityScope === 'DEAL_OVERVIEW' ||
      this.data.customForm.entityScope === 'KEY_FIGURES' ||
      this.data.customForm.entityScope === 'OTHER_DEAL_INFO' ||
      this.data.customForm.entityScope === 'VALUATION_AT_ENTRY';
  }

  addField() {
    this.errMsg = '';
    this.data.pickedField.subFields.push({
      id: null,
      fieldName: '',
      description: null,
      order: this.data.pickedField.subFields.length,
      required: false,
      fieldType: CustomFieldTypeEnum.text,
      relatedTo: [],
      options: [],
      relatedOverviewField: null,
      subFields: [],
      frenchFieldName: '',
    } as CustomField);
  }

  deleteField(fieldToDelete: CustomField, index: number) {
    let confirmationMsg;
    if (fieldToDelete.id == null) {
      confirmationMsg = 'Are you sure about deleting this column?';
    } else {
      confirmationMsg = 'Are you sure about deleting this column?' + 'All data related to it will be deleted!';
    }
    this.confirmationDialogService.displayConfirmModal(confirmationMsg, null).subscribe(() => {
      this.data.customForm.deletedSubFields.push(this.data.pickedField.subFields[index]);
      this.data.pickedField.subFields.splice(index, 1);
    });
  }

  openSettingWindow(fieldToManage: CustomField, fieldIndex: number) {
    const windowConfig: WindowConfig = {
      width: 800,
      title: `${this.lang === 'en' ? fieldToManage.fieldName : fieldToManage.frenchFieldName} Field's settings`,
      centered: true,
    };

    this.windowService
      .openWindow(
        DropdownFieldSettingsComponent,
        { customForm: this.data.customForm, pickedField: fieldToManage },
        windowConfig,
      )
      .then((managedFieldWindow) => {
        managedFieldWindow.onDataChange.subscribe((data: any) => {
          if (data !== null) {
            //this.data.pickedField.subFields[fieldIndex] = data;
            this.data.pickedField.subFields[fieldIndex] = data.pickedField;
            this.data.customForm = data.customForm;
          }
        });
      });
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    if (this.data.pickedField.subFields.length === 0) {
      this.errMsg = 'Data Table requires at least 1 Column ';
      return;
    }

    for (let index = 0; index < this.data.pickedField.subFields.length; index++) {
      if (
        CustomField.requireFieldName(this.data.pickedField.subFields[index]) ||
        CustomField.requireOptionFields(this.data.pickedField.subFields[index]) ||
        CustomField.requireToBeLinked(this.data.pickedField.subFields[index])
      ) {
        return false;
      }
    }

    this.dataChangeEvent.emit(this.data);
    this.closeEvent.emit();
  }

  resetFieldSetting(field: CustomField) {
    field.options = [];
    field.relatedTo = [];
  }
}
