import { Component, EventEmitter, Inject, OnInit, Optional, Output } from '@angular/core';
import {
  CustomField,
  CustomFieldSet,
  CustomFieldTypeEnum,
  CustomForm,
  CustomModuleForm,
  CustomTabView,
} from 'models-lib';
import { CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { UpdateFieldSetDialogComponent } from '../update-field-set-dialog/update-field-set-dialog.component';
import { ConfirmationDialogService, WindowConfig, WindowService } from 'window-lib';
import { SelectVisibilityRuleComponent } from '../select-visibility-rule/select-visibility-rule.component';
import { DataTableSettingsComponent } from '../field-settings-templates/data-table-settings/data-table-settings.component';
import { DropdownFieldSettingsComponent } from '../field-settings-templates/dropdown-field-settings/dropdown-field-settings.component';
import { FormBuilderServiceInterface } from '../../../interfaces/form-builder-service.interface';
import { AddFieldSetDialogComponent } from '../add-field-set-dialog/add-field-set-dialog.component';
import { RetrievedFieldSettingsComponent } from '../field-settings-templates/retrieved-field-settings/retrieved-field-settings.component';
import { v4 as uuidv4 } from 'uuid';

@Component({
  selector: 'lib-custom-tab-view',
  templateUrl: './custom-tab-view.component.html',
  styleUrls: ['./custom-tab-view.component.css'],
})
export class CustomTabViewComponent implements OnInit {
  @Output() deleteCustomTabViewEvent: EventEmitter<any> = new EventEmitter();
  @Output() editCustomTabViewEvent: EventEmitter<any> = new EventEmitter();
  formLoaded: boolean = false;
  customTabView: CustomTabView;
  customForm: CustomForm = new CustomForm();
  LIST_FIELDSET_HTML_IDS: string[] = [];
  submitted: boolean = false;
  isSaving: boolean = false;
  pickedCustomFormModule: { value: CustomModuleForm; label: string };

  constructor(
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    @Optional() @Inject('MessageService') private messageService: any,
  ) {}

  ngOnInit(): void {
    this.getFormByCustomTabView(this.customTabView);
  }

  getFormByCustomTabView(customTabView: CustomTabView) {
    if (customTabView.id == null) this.createNewCustomForm();
    else {
      this.formBuilderService.getFormByCustomTabViewId(customTabView.id).subscribe(
        (customForm) => {
          this.customForm = customForm;
          this.formLoaded = true;
          this.customForm.parentModule = this.pickedCustomFormModule.value.moduleName;
          for (let fieldSet of this.customForm.fieldSets) {
            this.LIST_FIELDSET_HTML_IDS.push(fieldSet.htmlId);
          }
          console.log(customForm);
        },
        (err) => {
          console.error(err);
        },
      );
    }
  }

  dropField(htmlId: string, event: CdkDragDrop<any[]>) {
    //SORTING FIELDS IN THE SAME FIELDSET
    if (event.container === event.previousContainer) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
      return;
    }
    //TRANSFERRING A FIELD FROM A FIELDSET TO ANOTHER
    if (this.LIST_FIELDSET_HTML_IDS.includes(event.previousContainer.id)) {
      transferArrayItem(event.previousContainer.data, event.container.data, event.previousIndex, event.currentIndex);
      return;
    }
    //PICKING AN INPUT TYPE FROM FIELD-TYPES ARRAY TO ONE FIELDSET
    for (let customFieldSet of this.customForm.fieldSets) {
      if (customFieldSet.htmlId === htmlId) {
        const newField: CustomField = {
          id: null,
          fieldName: '',
          order: 0,
          description: null,
          required: false,
          fieldType: event.previousContainer.data[event.previousIndex] as unknown as CustomFieldTypeEnum,
          relatedTo: null,
          options: null,
          relatedOverviewField: null,
          subFields: [],
          visibilityConfiguration: null,
          updateVisibilityOnChange: false,
          retrievedOverviewField: null,
          formula: null,
          formulaDetails: null,
          htmlId: uuidv4(),
          frenchFieldName: '',
        };
        customFieldSet.fields.splice(event.currentIndex, 0, newField);
        return;
      }
    }
  }
  updateFieldset(pickedFieldset: CustomFieldSet) {
    this.windowService
      .openWindow(
        UpdateFieldSetDialogComponent,
        { customForm: this.customForm, pickedFieldset },
        { width: 500, title: 'Update Fieldset', centered: true },
      )
      .then((updatedFieldsetWindow) => {
        updatedFieldsetWindow.onDataChange.subscribe((outputData: CustomForm) => {
          if (outputData != null) {
            this.customForm = outputData;
          }
        });
      });
  }

  openRuleVisbilityWindow(field: CustomField | CustomFieldSet) {
    console.log(field);
    let data = {
      config: field.visibilityConfiguration,
      scope: this.pickedCustomFormModule.value.moduleName,
    };
    this.windowService
      .openWindow(SelectVisibilityRuleComponent, data, {
        width: 800,
        title: ` Select Visiblity Rule`,
        centered: true,
      })
      .then((ruleVisibilityWindow) => {
        ruleVisibilityWindow.onDataChange.subscribe((config) => (field.visibilityConfiguration = config));
      });
  }

  openSettingWindow(fieldToManage: CustomField, fieldSetIndex: number, fieldIndex: number) {
    const windowConfig: WindowConfig = {
      width: 800,
      title: `${fieldToManage.fieldName} Field's settings`,
      centered: true,
    };

    this.windowService
      .openWindow(
        this.findFieldSettingsComponentByFieldType(fieldToManage),
        { customForm: this.customForm, pickedField: fieldToManage },
        windowConfig,
      )
      .then((managedFieldWindow) => {
        managedFieldWindow.onDataChange.subscribe((data: any) => {
          if (data !== null) {
            //this.customForm.fieldSets[fieldSetIndex].fields[fieldIndex] = data;
            this.customForm = data.customForm;
            console.log('this.customForm');
            console.log(this.customForm);
          }
        });
      });
  }
  findFieldSettingsComponentByFieldType(field: CustomField) {
    console.log(field);
    switch (field.fieldType) {
      case CustomFieldTypeEnum.data_table:
        return DataTableSettingsComponent;
      case CustomFieldTypeEnum.retrieved_field:
        return RetrievedFieldSettingsComponent;
      default:
        return DropdownFieldSettingsComponent;
      //case CustomFieldTypeEnum.file           : return DropdownFieldSettingsComponent;
    }
  }
  deleteField(fieldToDelete: CustomField) {
    let confirmationMsg;
    if (fieldToDelete.id == null) {
      confirmationMsg = 'Are you sure about deleting this field?';
    } else {
      confirmationMsg = 'Are you sure about deleting this field?' + '\n' + 'All data related to it will be deleted!';
    }
    this.confirmationDialogService.displayConfirmModal(confirmationMsg, null).subscribe(() => {
      let relatedFields = this.isIncludedInAnyFormula(fieldToDelete);
      if (relatedFields.length > 0) {
        let msg = `Cannot delete <strong>${fieldToDelete.fieldName} </strong> as it is used in formulas: <br>`;
        relatedFields.forEach((field) => {
          msg += `${field.fieldSetName} : ${field.fieldName}<br>`;
        });
        msg += 'Please remove these formulas first.';
        this.confirmationDialogService.displayAlertModal(msg);
      } else {
        for (let fieldset of this.customForm.fieldSets) {
          for (let i = 0; i < fieldset.fields.length; i++) {
            if (fieldset.fields[i].id === fieldToDelete.id) {
              fieldset.fields.splice(i, 1);
              if (fieldToDelete.id != null) {
                this.customForm.deletedFieldsIds.push(fieldToDelete.id);
              }
              return;
            }
          }
        }
      }
    });
  }

  saveCustomForm() {
    this.submitted = true;
    if (this.isSaving) {
      return;
    }
    if (!this.validSave()) return;

    //Order fields in each fieldset and format their extra whitespaces.
    for (let i = 0; i < this.customForm.fieldSets.length; i++) {
      this.customForm.fieldSets[i].fields = this.customForm.fieldSets[i].fields.map((field, index) => {
        field.order = index;
        field.fieldName = field.fieldName.trim().replace(/  +/g, ' ');
        field.frenchFieldName = field.frenchFieldName.trim().replace(/  +/g, ' ');
        return field;
      });
    }
    this.isSaving = true;
    this.formBuilderService.saveForm(this.customForm).subscribe(
      (res) => {
        if (this.customForm.id === null) {
          this.messageService.add({
            severity: 'success',
            summary: 'Form creation',
            detail: 'Custom form created with success',
            key: 'notificationKey',
          });
        } else {
          this.messageService.add({
            severity: 'success',
            summary: 'Form update',
            detail: 'Custom form updated with success',
            key: 'notificationKey',
          });
        }
        this.customForm = res;
        this.isSaving = false;
      },
      (error) => {
        this.isSaving = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Form save',
          detail: 'Failed to save form. Please try again.',
          key: 'notificationKey',
        });
      },
    );
  }

  validSave() {
    for (let fieldSet of this.customForm.fieldSets) {
      if (this.isContainsDuplicatedFieldNameByFieldset(fieldSet)) {
        this.messageService.add({
          severity: 'error',
          summary: 'Duplicated Field Name',
          detail: `Duplicated Field Name in ${fieldSet.fieldsetName}`,
          key: 'customFormSaved',
        });
        return false;
      }
      if (fieldSet.fields.length === 0 && !fieldSet.staticFieldset) {
        this.messageService.add({
          severity: 'error',
          summary: 'Empty fieldset',
          detail: 'New Fieldsets should have at least 1 field',
          key: 'emptyFieldError',
        });
        return false;
      }
      for (let field of fieldSet.fields) {
        if (
          CustomField.requireFieldName(field) ||
          CustomField.requireOptionFields(field) ||
          CustomField.requireSubFields(field) ||
          CustomField.requireToBeLinked(field) ||
          field.fieldName.trim() === 'TODAY' ||
          field.frenchFieldName.trim() === 'TODAY'
        ) {
          return false;
        }
      }
    }
    return true;
  }

  addFieldset() {
    this.windowService
      .openWindow(AddFieldSetDialogComponent, this.customForm.fieldSets, {
        width: 500,
        title: 'Add Fieldset',
        centered: true,
      })
      .then((addedFieldsetWindow) => {
        addedFieldsetWindow.onDataChange.subscribe((newFieldset: CustomFieldSet) => {
          if (newFieldset != null) {
            this.LIST_FIELDSET_HTML_IDS.push(newFieldset.htmlId);
            this.customForm.fieldSets.push(newFieldset);
          }
        });
      });
  }

  private createNewCustomForm() {
    this.customForm = <CustomForm>{
      id: null,
      entityScope: null,
      fieldSets: [],
      parentModule: this.pickedCustomFormModule.value.moduleName,
    };
    this.formLoaded = true;
  }

  deleteCustomTabView() {
    this.deleteCustomTabViewEvent.emit();
  }

  editCustomTabView() {
    this.editCustomTabViewEvent.emit();
  }

  isVisibleAddFieldset() {
    return !(
      this.pickedCustomFormModule.value.moduleName === 'DEAL' &&
      !this.customTabView.isDynamicTabView &&
      (this.customTabView.tabViewName === 'Key Figures' || this.customTabView.tabViewName === 'Valuation at entry')
    );
  }
  private isContainsDuplicatedFieldNameByFieldset(fieldSet: CustomFieldSet): boolean {
    let fieldNames = new Set<string>();

    for (let field of fieldSet.fields) {
      if (fieldNames.has(field.fieldName.trim())) {
        return true;
      }
      fieldNames.add(field.fieldName.trim());
    }

    return false;
  }

  private isIncludedInAnyFormula(fieldToDelete: CustomField) {
    let fieldDependencies = [];
    this.customForm.fieldSets.forEach((fieldset) => {
      fieldset.fields.forEach((field) => {
        if (field.formulaDetails != null && field.formulaDetails.includes(`\${${fieldToDelete.htmlId}}`)) {
          let fieldDetails: any = {};
          fieldDetails.fieldName = field.fieldName;
          fieldDetails.fieldSetName = fieldset.fieldsetName;
          fieldDependencies.push(fieldDetails);
        }
      });
    });
    return fieldDependencies;
  }
}
