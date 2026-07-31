import { Component, EventEmitter, Inject, OnInit, Optional, Output } from '@angular/core';
import { CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import {
  CustomField,
  CustomFieldSet,
  CustomFieldTypeEnum,
  CustomForm,
  ModuleScope,
  ModuleScopeEnum,
  SubModuleScopeEnum,
} from 'models-lib';
import { ConfirmationDialogService, WindowConfig, WindowService } from 'window-lib';
import { AddFieldSetDialogComponent } from './add-field-set-dialog/add-field-set-dialog.component';
import { MenuItem } from 'primeng/api';
import { UpdateFieldSetDialogComponent } from './update-field-set-dialog/update-field-set-dialog.component';
import { DropdownFieldSettingsComponent } from './field-settings-templates/dropdown-field-settings/dropdown-field-settings.component';
import { UntypedFormGroup } from '@angular/forms';
import { DataTableSettingsComponent } from './field-settings-templates/data-table-settings/data-table-settings.component';
import { SelectVisibilityRuleComponent } from './select-visibility-rule/select-visibility-rule.component';
import { FormBuilderServiceInterface } from '../../interfaces/form-builder-service.interface';

@Component({
  selector: 'app-custom-form',
  templateUrl: './form-builder.component.html',
  styleUrls: ['./form-builder.component.css', './dark-form-builder.css'],
})
export class FormBuilderComponent implements OnInit {
  @Output() closeEvent: EventEmitter<any> = new EventEmitter<any>();

  formGroup: UntypedFormGroup;
  customForm: CustomForm = new CustomForm();
  formLoaded: boolean = false;
  submitted: boolean = false;
  LIST_FIELDSET_HTML_IDS: string[] = [];
  fieldTypes: CustomFieldTypeEnum[];

  pickedField: CustomField;
  fieldSettingsMenu: MenuItem[] = [];

  modulesList: ModuleScope[] = [];
  parentModules: { value: ModuleScopeEnum; label: string }[] = [];
  subModules: { value: SubModuleScopeEnum; label: string }[] = [];
  pickedParentModule: { value: ModuleScopeEnum; label: string } = { value: ModuleScopeEnum.CONTACT, label: 'Contact' };
  pickedSubModule: { value: SubModuleScopeEnum; label: string } = {
    value: SubModuleScopeEnum.CONTACT_PROFILE,
    label: "Contact's Profile",
  };
  fileAndSearchDisabled: boolean = false;
  addSectionDisabled: boolean = false;

  constructor(
    private windowService: WindowService,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    @Optional() @Inject('MessageService') private messageService: any,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.fetchModulesList();
    this.getFormByScope(this.pickedSubModule.value);
    /*this.initFieldSettings()*/
    this.fieldTypes = Object.values(CustomFieldTypeEnum);
  }

  /*initFieldSettings() {
      this.fieldSettingsMenu = [
          {
              label: 'Settings',
              icon: 'pi pi-cog',
              command: () => {
                  this.openSettingWindow(this.pickedField);
              }
          },
          {
              label: 'Delete',
              icon: 'pi pi-times',
              command: () => {
                  this.deleteField(this.pickedField);
              }
          }
      ]
  }*/

  saveCustomForm() {
    this.submitted = true;
    if (!this.validSave()) return;

    //Order fields in each fieldset and format their extra whitespaces.
    for (let i = 0; i < this.customForm.fieldSets.length; i++) {
      this.customForm.fieldSets[i].fields = this.customForm.fieldSets[i].fields.map((field, index) => {
        field.order = index;
        field.fieldName = field.fieldName.trim().replace(/  +/g, ' ');
        return field;
      });
    }

    this.formBuilderService.saveForm(this.customForm).subscribe((res) => {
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
    });
  }

  validSave() {
    for (let fieldSet of this.customForm.fieldSets) {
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
          CustomField.requireToBeLinked(field)
        ) {
          return false;
        }
      }
    }
    return true;
  }

  cancel() {
    this.closeEvent.emit();
  }

  resetChanges() {
    this.confirmationDialogService
      .displayConfirmModal(`Are you sure about <strong>Resetting changes?</strong>`, null)
      .subscribe(() => {
        this.getFormByScope(this.pickedSubModule.value);
      });
  }

  fetchModulesList() {
    this.formBuilderService.getModulesList().subscribe((resp: ModuleScope[]) => {
      this.modulesList = resp;
      this.parentModules = this.modulesList.map((module) => {
        return {
          value: module.parent,
          label: this.toTitleCase(module.parent),
        };
      });

      this.subModules = this.modulesList
        .find((module) => module.parent === this.pickedParentModule.value)
        .subModules.map((module) => {
          return {
            value: module,
            label: this.subModuleLabel(module),
          };
        });
    });
  }

  getFormByScope(scope: SubModuleScopeEnum) {
    this.formBuilderService.getFormByScope(scope).subscribe(
      (customForm) => {
        this.customForm = customForm;
        this.formLoaded = true;
        for (let fieldSet of this.customForm.fieldSets) {
          this.LIST_FIELDSET_HTML_IDS.push(fieldSet.htmlId);
        }
        console.log(customForm);
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: scope,
          fieldSets: [],
        };
        this.formLoaded = true;
      },
    );
  }

  updateSubModulesList() {
    this.subModules = this.modulesList
      .find((module) => module.parent == this.pickedParentModule.value)
      .subModules.map((module) => {
        return {
          value: module,
          label: this.subModuleLabel(module),
        };
      });
    this.pickedSubModule = this.subModules[0];
    this.fileAndSearchDisabled = this.disableFileAndSearch();
    this.addSectionDisabled = this.disableAddSection();
    this.changeScope(this.pickedSubModule.value);
  }

  selectSubModule() {
    this.changeScope(this.pickedSubModule.value);
    console.log(this.pickedSubModule.value);
    this.fileAndSearchDisabled = this.disableFileAndSearch();
    this.addSectionDisabled = this.disableAddSection();
  }

  disableFileAndSearch() {
    return (
      this.pickedSubModule.value === SubModuleScopeEnum.KEY_FIGURES ||
      this.pickedSubModule.value === SubModuleScopeEnum.OTHER_DEAL_INFO ||
      this.pickedSubModule.value === SubModuleScopeEnum.VALUATION_AT_ENTRY
    );
  }

  disableAddSection() {
    return (
      this.pickedSubModule.value === SubModuleScopeEnum.KEY_FIGURES ||
      this.pickedSubModule.value === SubModuleScopeEnum.VALUATION_AT_ENTRY
    );
  }

  changeScope(module: SubModuleScopeEnum) {
    this.LIST_FIELDSET_HTML_IDS.splice(0, this.LIST_FIELDSET_HTML_IDS.length);
    this.getFormByScope(module);
  }

  subModuleLabel(subModule: SubModuleScopeEnum) {
    switch (subModule) {
      case SubModuleScopeEnum.CONTACT_PROFILE:
        return "Contact's Profile";
      case SubModuleScopeEnum.CONTACT_KYC:
        return 'Contact KYC';
      case SubModuleScopeEnum.FUND_PROFILE:
        return "Fund's Profile";
      case SubModuleScopeEnum.COMPANY_PROFILE:
        return "Company's Profile";
      case SubModuleScopeEnum.DEAL_OVERVIEW:
        return "Deal's Overview";
      case SubModuleScopeEnum.KEY_FIGURES:
        return 'Key figures';
      case SubModuleScopeEnum.INVESTOR_PROFILE:
        return "Investor's Profile";
      case SubModuleScopeEnum.INVESTOR_KYC:
        return 'Investor KYC';
      case SubModuleScopeEnum.VALUATION_AT_ENTRY:
        return 'Valuation at Entry';
      case SubModuleScopeEnum.OTHER_DEAL_INFO:
        return 'Other deal info';
      case SubModuleScopeEnum.EXIT_OUTLOOK:
        return 'Exit Outlook';
      case SubModuleScopeEnum.ESG_SNAPSHOT:
        return 'ESG Snapshot';
      case SubModuleScopeEnum.STAKEHOLDER_PROFILE:
        return "Stakeholder's Profile";
      case SubModuleScopeEnum.SHAREHOLDER_PROFILE:
        return "Shareholder's Profile";
      case SubModuleScopeEnum.COMMITTEE_MEMBERSHIP_PROFILE:
        return "Committee's Profile";
      case SubModuleScopeEnum.LOAN:
        return 'LOAN';

      default:
        return subModule;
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
        };
        customFieldSet.fields.splice(event.currentIndex, 0, newField);
        return;
      }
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
      for (let fieldset of this.customForm.fieldSets) {
        for (let i = 0; i < fieldset.fields.length; i++) {
          if (fieldset.fields[i] === fieldToDelete) {
            fieldset.fields.splice(i, 1);
            if (fieldToDelete.id != null) {
              this.customForm.deletedFieldsIds.push(fieldToDelete.id);
            }
            return;
          }
        }
      }
    });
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

  toggleSettingMenu(
    setting_menu: any,
    $event: MouseEvent,
    fieldsetIndex: number,
    fieldIndex: number,
    field: CustomField,
  ) {
    this.pickedField = field;
    setting_menu.toggle($event);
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

  toTitleCase(string: string) {
    string = string.toLowerCase();
    return string.charAt(0).toUpperCase() + string.slice(1);
  }

  findFieldSettingsComponentByFieldType(field: CustomField) {
    console.log(field);
    switch (field.fieldType) {
      case CustomFieldTypeEnum.data_table:
        return DataTableSettingsComponent;
      default:
        return DropdownFieldSettingsComponent;
      //case CustomFieldTypeEnum.file           : return DropdownFieldSettingsComponent;
    }
  }

  openRuleVisbilityWindow(field: CustomField | CustomFieldSet) {
    console.log(field);
    let data = {
      config: field.visibilityConfiguration,
      scope: this.pickedParentModule.value,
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
}
