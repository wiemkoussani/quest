import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Inject,
  Input,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { CustomField, CustomFieldTypeEnum, CustomFieldValue } from 'models-lib';
import { TextCustomFieldComponent } from './custom-form-templates/text-custom-field/text-custom-field.component';
import { EmailCustomFieldComponent } from './custom-form-templates/email-custom-field/email-custom-field.component';
import { PhoneCustomFieldComponent } from './custom-form-templates/phone-custom-field/phone-custom-field.component';
import { NumberCustomFieldComponent } from './custom-form-templates/number-custom-field/number-custom-field.component';
import { FroalaCustomFieldComponent } from './custom-form-templates/froala-custom-field/froala-custom-field.component';
import { CalendarCustomFieldComponent } from './custom-form-templates/calendar-custom-field/calendar-custom-field.component';
import { DropdownCustomFieldComponent } from './custom-form-templates/dropdown-custom-field/dropdown-custom-field.component';
import { SearchCustomFieldComponent } from './custom-form-templates/search-custom-field/search-custom-field.component';
import { MultiSelectCustomFieldComponent } from './custom-form-templates/multi-select-custom-field/multi-select-custom-field.component';
import { MultiTextCustomFieldComponent } from './custom-form-templates/multi-text-custom-field/multi-text-custom-field.component';
import { RadioCustomFieldComponent } from './custom-form-templates/radio-custom-field/radio-custom-field.component';
import { CheckboxCustomFieldComponent } from './custom-form-templates/checkbox-custom-field/checkbox-custom-field.component';
import { ImportFileCustomFieldComponent } from './custom-form-templates/import-file-custom-field/import-file-custom-field.component';
import { CustomDataTableComponent } from './custom-form-templates/custom-data-table/custom-data-table.component';
import { RetrievedCustomFieldComponent } from './custom-form-templates/retrieved-custom-field/retrieved-custom-field.component';
import { FormBuilderServiceInterface } from '../../interfaces/form-builder-service.interface';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-custom-dynamic-field',
  templateUrl: './custom-dynamic-field.component.html',
  styleUrls: ['./custom-dynamic-field.component.css'],
})
export class CustomDynamicFieldComponent implements OnInit, OnChanges {
  //To render Different Custom Fields Components dynamically
  @ViewChild('customFieldRenderer', { read: ViewContainerRef, static: true }) fieldRenderer;

  @Input() fieldInfo: CustomField;
  @Input() submitted: boolean;
  @Input() isMandatoryOverview: boolean = false;
  @Input() isDisabled: boolean = false;
  @Input() showTaskOverviewOnly: boolean = false;
  @Input() fieldValue: CustomFieldValue;
  @Input() entity: any;
  @Input() relatedToEntity: any;

  @Output() outputValue: EventEmitter<any> = new EventEmitter<any>();
  renderedComponent: ComponentRef<any>;
  returnedValue: CustomFieldValue;
  filteredSuggestions: any[] = [];

  constructor(
    private cfr: ComponentFactoryResolver,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    private languageService: LanguageService,
  ) {}

  ngOnInit(): void {
    if (this.fieldInfo.fieldType === CustomFieldTypeEnum.retrieved_field) this.createRetrievedCustomFieldComponent();
    else this.createComponentByType();
  }

  get lang(): string {
    return this.languageService.lang;
  }
  private createComponentByType() {
    this.returnedValue = {
      id: {
        customFieldId: this.fieldInfo.id,
        submittedFormId: null,
      },
      customField: this.fieldInfo,
      submittedForm: null,
      value: null, //deprecated
      extraValues: [], //deprecated
      fieldValues: [], //deprecated
      values: [],
    };
    const rendererFactory = this.resolveFieldComponentByType();
    this.renderedComponent = this.fieldRenderer.createComponent(rendererFactory);
    this.renderedComponent.instance.fieldInfo = this.fieldInfo;
    this.renderedComponent.instance.submitted = this.submitted;
    this.renderedComponent.instance.returnedValue = this.returnedValue;
    this.renderedComponent.instance.fieldValue = this.fieldValue;
    this.renderedComponent.instance.isMandatoryOverview = this.isMandatoryOverview;
    this.renderedComponent.instance.isDisabled = this.isDisabled;
    if (this.fieldInfo.fieldType == CustomFieldTypeEnum.file) {
      this.renderedComponent.instance.relatedToEntity = this.relatedToEntity;
    }
    this.renderedComponent.instance.customFieldOutput.subscribe((results) => {
      this.returnedValue = results;
      this.outputValue.emit(this.returnedValue);
    });
  }

  private createRetrievedCustomFieldComponent() {
    if (this.isCustomField()) {
      this.loadCustomFieldComponent();
    } else {
      this.loadStandardFieldComponent();
    }
  }

  private isCustomField(): boolean {
    return this.fieldInfo.retrievedOverviewField.mandatoryFieldsEnum.toString().startsWith('Custom');
  }

  private loadCustomFieldComponent() {
    this.formBuilderService
      .getCustomFieldsByOverviewFields(this.fieldInfo.retrievedOverviewField.id)
      .subscribe((res) => {
        const previousFieldName = this.fieldInfo.fieldName;
        const previousFrenchFieldName = this.fieldInfo.frenchFieldName;
        this.fieldInfo = res;
        this.fieldInfo.fieldName = previousFieldName;
        this.fieldInfo.frenchFieldName = previousFrenchFieldName;
        this.isDisabled = true;
        this.setFieldValue();
        this.createComponentByType();
      });
  }

  private setFieldValue() {
    this.fieldValue = this.entity.submittedForm.customFieldValues.find(
      (customFieldValue) => customFieldValue.id.customFieldId === this.fieldInfo.id,
    );
  }

  private loadStandardFieldComponent() {
    const rendererFactory = this.resolveFieldComponentByType();
    this.renderedComponent = this.fieldRenderer.createComponent(rendererFactory);
    this.renderedComponent.instance.fieldInfo = this.fieldInfo;
    this.renderedComponent.instance.entity = this.entity;
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes.submitted && this.renderedComponent) {
      this.renderedComponent.instance.submitted = this.submitted;
    }
    if (changes.fieldValue && this.renderedComponent) {
      this.renderedComponent.instance.fieldValue = this.fieldValue;
    }
  }

  resolveFieldComponentByType() {
    switch (this.fieldInfo.fieldType) {
      case CustomFieldTypeEnum.text:
        return this.cfr.resolveComponentFactory(TextCustomFieldComponent);
      case CustomFieldTypeEnum.email:
        return this.cfr.resolveComponentFactory(EmailCustomFieldComponent);
      case CustomFieldTypeEnum.phone:
        return this.cfr.resolveComponentFactory(PhoneCustomFieldComponent);
      case CustomFieldTypeEnum.number:
        return this.cfr.resolveComponentFactory(NumberCustomFieldComponent);
      case CustomFieldTypeEnum.textarea:
        return this.cfr.resolveComponentFactory(FroalaCustomFieldComponent);
      case CustomFieldTypeEnum.date:
        return this.cfr.resolveComponentFactory(CalendarCustomFieldComponent);
      case CustomFieldTypeEnum.dropdown:
        return this.cfr.resolveComponentFactory(DropdownCustomFieldComponent);
      case CustomFieldTypeEnum.search:
        return this.cfr.resolveComponentFactory(SearchCustomFieldComponent);
      case CustomFieldTypeEnum.multi_select:
        return this.cfr.resolveComponentFactory(MultiSelectCustomFieldComponent);
      case CustomFieldTypeEnum.multi_text:
        return this.cfr.resolveComponentFactory(MultiTextCustomFieldComponent);
      case CustomFieldTypeEnum.radio:
        return this.cfr.resolveComponentFactory(RadioCustomFieldComponent);
      case CustomFieldTypeEnum.checkbox:
        return this.cfr.resolveComponentFactory(CheckboxCustomFieldComponent);
      case CustomFieldTypeEnum.file:
        return this.cfr.resolveComponentFactory(ImportFileCustomFieldComponent);
      case CustomFieldTypeEnum.data_table:
        return this.cfr.resolveComponentFactory(CustomDataTableComponent);
      case CustomFieldTypeEnum.retrieved_field:
        return this.cfr.resolveComponentFactory(RetrievedCustomFieldComponent);
    }
  }
}
