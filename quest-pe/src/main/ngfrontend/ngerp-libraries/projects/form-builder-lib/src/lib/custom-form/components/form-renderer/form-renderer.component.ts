import { Component, EventEmitter, Inject, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import {
  CustomField,
  CustomFieldTypeEnum,
  CustomFieldValue,
  CustomForm,
  CustomFormVisibilityMap,
  FieldConfigurationShortcut,
  SingularValue,
  SubmittedForm,
  SubModuleScopeEnum,
} from 'models-lib';
import { FormBuilderServiceInterface } from '../../interfaces/form-builder-service.interface';
import { isNil } from 'lodash';
import * as math from 'mathjs';

@Component({
  selector: 'app-form-renderer',
  templateUrl: './form-renderer.component.html',
  styleUrls: ['./form-renderer.component.css'],
})
export class FormRendererComponent implements OnInit, OnChanges {
  @Output() outputValue: EventEmitter<any> = new EventEmitter<any>();
  @Output() isValidOutput: EventEmitter<any> = new EventEmitter<any>();

  @Output() visiblityDataChange: EventEmitter<any> = new EventEmitter<any>();
  formLoadedEvent: EventEmitter<any> = new EventEmitter<any>();

  @Input() formScope: SubModuleScopeEnum;
  @Input() submitted: boolean = false;
  @Input() isStatic: boolean = false;
  @Input() staticFieldsetHTML_ID: string = null;
  @Input() fieldsLayout: string = 'p-col-12';
  @Input() fieldsetsLayout: string = 'p-col-6';
  @Input() entityId: number = null;
  @Input() statusConfig = new Map<number, FieldConfigurationShortcut>();
  @Input() isReadOnly: boolean = false;
  @Input() customForm: CustomForm;
  @Input() autoLoad = true;
  @Input() customSectionName = '';
  @Input() customFormModuleName = '';
  @Input() customTabViewId: number;
  @Input() entity: any;
  @Input() relatedToEntity: any;
  @Input() documentSource: any;

  customFieldSetVisibilityMap;
  customFieldVisibilityMap;

  @Input() set customFormVisibilityMap(customFormVisibilityMap: CustomFormVisibilityMap) {
    this.customFieldSetVisibilityMap = {
      ...this.customFieldSetVisibilityMap,
      ...customFormVisibilityMap.customFieldSetVisibilityMap,
    };
    this.customFieldVisibilityMap = {
      ...this.customFieldVisibilityMap,
      ...customFormVisibilityMap.customFieldVisibilityMap,
    };
    this.isValidOutput.emit(this.validSave());
  }
  formLoaded: boolean = false;
  isOverviewRelated: boolean = false;
  isCompanyRelated: boolean = false;
  fieldValuesMap: Map<number, CustomFieldValue> = new Map<number, CustomFieldValue>(); //key= CustomField Id : value= CustomFieldValue object

  constructor(@Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface) {}
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['customForm']?.currentValue != null && !this.formLoaded) {
      this.formLoadedEvent.emit();
    }
  }

  _data: SubmittedForm = new SubmittedForm();

  get data(): SubmittedForm {
    return this._data;
  }

  @Input()
  set data(value: SubmittedForm) {
    /*this.initForm();*/
    if (value) {
      this._data = value;
      this.initCustomFields();
    }
  }

  ngOnInit(): void {
    this.formLoadedEvent.subscribe((res) => {
      this.formLoaded = true;
      this.customFieldSetVisibilityMap = {
        ...this.customForm.customFormVisibilityMap.customFieldSetVisibilityMap,
        ...this.customFieldSetVisibilityMap,
      };
      this.customFieldVisibilityMap = {
        ...this.customForm.customFormVisibilityMap.customFieldVisibilityMap,
        ...this.customFieldVisibilityMap,
      };
      this.isValidOutput.emit(this.validSave());
    });
    console.log('ID >>>>>>>>>>>>>>>>>', this.entityId);

    this.isOverviewRelated =
      (this.customForm?.parentModule == 'DEAL' || this.customFormModuleName == 'DEAL') &&
      this.customSectionName == 'DEAL.DEAL_ITEMS.PROFILE';
    this.isCompanyRelated = this.formScope === SubModuleScopeEnum.COMPANY_PROFILE;
    this.initForm();
  }

  initForm() {
    if (!this.customForm && this.autoLoad) {
      if (this.isOverviewRelated) {
        this.formBuilderService
          .filterCustomFormByVisibleOverviewsAndCustomTabViewId(
            Array.from(this.statusConfig.values()),
            this.customTabViewId,
            this.entityId,
          )
          .subscribe(
            (customForm: CustomForm) => {
              this.customForm = customForm;
              //If this is an EDIT, check if old Values are valid;
              this.isValidOutput.emit(this.validSave());
              this.formLoadedEvent.emit();
            },
            (err) => {
              this.customForm = {
                id: null,
                entityScope: this.formScope,
                fieldSets: [],
              };
            },
          );
      } else if (this.formScope === SubModuleScopeEnum.COMPANY_PROFILE) {
        this.formBuilderService
          .filterCustomFormByVisibleAboutCompany(Array.from(this.statusConfig.values()), this.formScope, this.entityId)
          .subscribe(
            (customForm: CustomForm) => {
              this.customForm = customForm;
              //If this is an EDIT, check if old Values are valid;
              this.isValidOutput.emit(this.validSave());
              this.formLoadedEvent.emit();
            },
            (err) => {
              this.customForm = {
                id: null,
                entityScope: this.formScope,
                fieldSets: [],
                customFormVisibilityMap: new CustomFormVisibilityMap(),
              };
            },
          );
      } else {
        this.formBuilderService.getFormByCustomTabViewId(this.customTabViewId, this.entityId).subscribe(
          (customForm: CustomForm) => {
            this.customForm = customForm;
            //If this is an EDIT, check if old Values are valid;
            this.formLoadedEvent.emit();
          },
          (err) => {
            this.customForm = {
              id: null,
              entityScope: this.formScope,
              fieldSets: [],
              customFormVisibilityMap: new CustomFormVisibilityMap(),
            };
          },
        );
      }
    }
  }

  initCustomFields() {
    for (let customFieldValue of this.data.customFieldValues) {
      this.fieldValuesMap.set(customFieldValue.id.customFieldId, customFieldValue);
    }
  }

  handleFieldValues(newValue: CustomFieldValue, field: CustomField) {
    const valueIndex = this.data ? this.findValueIndex(newValue) : -1;
    if (valueIndex >= 0) {
      this.data.customFieldValues[valueIndex].values = newValue.values;
      this.fieldValuesMap.set(newValue.id.customFieldId, this.data.customFieldValues[valueIndex]);
    } else {
      this.data.customFieldValues.push(newValue);
      this.fieldValuesMap.set(newValue.id.customFieldId, newValue);
    }
    this.outputValue.emit(this.data);
    this.isValidOutput.emit(this.validSave());
    if (field.updateVisibilityOnChange) {
      this.visiblityDataChange.emit();
    }
  }

  findValueIndex(value: CustomFieldValue) {
    for (let index = 0; index < this.data.customFieldValues.length; index++) {
      if (value.id.customFieldId === this.data.customFieldValues[index].id.customFieldId) {
        return index;
      }
    }
    return -1;
  }

  validSave() {
    let isOverviewMandatory: boolean = false;
    if (this.customForm == null) {
      return true;
    }
    for (let fieldSet of this.customForm.fieldSets) {
      for (let field of fieldSet.fields) {
        //If type is a checkbox, skip validation for this input
        if (field.fieldType === CustomFieldTypeEnum.checkbox) continue;
        //Check if the related overviewField is mandatory
        isOverviewMandatory = this.statusConfig.get(field.id) ? this.statusConfig.get(field.id).mandatory : false;

        if ((field.required || isOverviewMandatory) && this.customFieldVisibilityMap?.[field.id] != false) {
          const foundValue: CustomFieldValue = this.data.customFieldValues.find(
            (value: CustomFieldValue) => value.id.customFieldId === field.id,
          );
          if (
            !foundValue ||
            !foundValue.values ||
            foundValue.values.length == 0 ||
            foundValue.values[0].value == null ||
            foundValue.values[0].value === ''
          ) {
            return false;
          }
        }
      }
    }
    return true;
  }

  checkVisibilityCustomFieldset(fieldset) {
    let res = false;
    for (let field of fieldset.fields) {
      if (this.statusConfig.get(field.id) && this.statusConfig.get(field.id).displayed) res = true;
    }
    return this.isCompanyRelated || this.isOverviewRelated ? res : true;
  }

  getFieldValue(field: CustomField) {
    if (field.formulaDetails == null) return this.fieldValuesMap.get(field.id);

    let oldFieldValue = null;
    let calculatedField = this.fieldValuesMap.get(field.id);
    if (calculatedField == null) {
      calculatedField = {
        id: {
          customFieldId: field.id,
          submittedFormId: null,
        },
        customField: field,
        submittedForm: null,
        value: null, //deprecated
        extraValues: [], //deprecated
        fieldValues: [], //deprecated
        values: [],
      };
      calculatedField.values.push({
        value: null,
      } as SingularValue);
    }
    let formulaDetails = field.formulaDetails;
    this.fieldValuesMap.forEach((value: CustomFieldValue, key: number) => {
      const regex = new RegExp(`\\$\\{${value.customField.htmlId}\\}`, 'g');
      formulaDetails = formulaDetails.replace(regex, this.getReplaceValue(value));
    });
    const regex = new RegExp(`\\$\\{TODAY\\}`, 'g');

    formulaDetails = formulaDetails.replace(regex, new Date().getFullYear().toString());

    formulaDetails = formulaDetails
      .replace(/\s*([+\-*/])\s*/g, ' $1 ')
      .replace(/\s+/g, ' ')
      .trim();

    try {
      if (calculatedField.values.length > 0) {
        oldFieldValue = calculatedField.values[0].value;
        calculatedField.values[0].value = `${math.evaluate(formulaDetails)}`;
      } else {
        calculatedField.values.push({
          value: math.evaluate(formulaDetails),
        } as SingularValue);
      }
    } catch (error) {
      calculatedField.values = [];
    }
    if (oldFieldValue != calculatedField.values[0]?.value) return { ...calculatedField };
    return calculatedField;
  }

  private getReplaceValue(value: CustomFieldValue) {
    if (value.customField.fieldType === CustomFieldTypeEnum.date) {
      const dateValue = value.values[0]?.value;
      return dateValue ? new Date(Number(dateValue)).getFullYear().toString() : 'xx';
    }
    return isNil(value.values[0]?.value) ? 'xx' : value.values[0].value.toString();
  }
}
