import { CUSTOM_ELEMENTS_SCHEMA, ModuleWithProviders, NgModule } from '@angular/core';
import { FormBuilderComponent } from './components/form-builder/form-builder.component';
import { AddFieldSetDialogComponent } from './components/form-builder/add-field-set-dialog/add-field-set-dialog.component';
import { CustomDynamicFieldComponent } from './components/custom-dynamic-field/custom-dynamic-field.component';
import { UpdateFieldSetDialogComponent } from './components/form-builder/update-field-set-dialog/update-field-set-dialog.component';
import { TextCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/text-custom-field/text-custom-field.component';
import { EmailCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/email-custom-field/email-custom-field.component';
import { PhoneCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/phone-custom-field/phone-custom-field.component';
import { NumberCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/number-custom-field/number-custom-field.component';
import { FroalaCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/froala-custom-field/froala-custom-field.component';
import { CalendarCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/calendar-custom-field/calendar-custom-field.component';
import { DropdownCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/dropdown-custom-field/dropdown-custom-field.component';
import { SearchCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/search-custom-field/search-custom-field.component';
import { MultiSelectCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/multi-select-custom-field/multi-select-custom-field.component';
import { MultiTextCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/multi-text-custom-field/multi-text-custom-field.component';
import { ImportFileCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/import-file-custom-field/import-file-custom-field.component';
import { DropdownFieldSettingsComponent } from './components/form-builder/field-settings-templates/dropdown-field-settings/dropdown-field-settings.component';
import { RadioCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/radio-custom-field/radio-custom-field.component';
import { CheckboxCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/checkbox-custom-field/checkbox-custom-field.component';
import { FormRendererComponent } from './components/form-renderer/form-renderer.component';
import { IconByFieldTypePipe } from './pipes/IconByFieldTypePipe';
import { CustomDataTableComponent } from './components/custom-dynamic-field/custom-form-templates/custom-data-table/custom-data-table.component';
import { DataTableSettingsComponent } from './components/form-builder/field-settings-templates/data-table-settings/data-table-settings.component';

import { ManageDataTableRowsComponent } from './components/custom-dynamic-field/custom-form-templates/custom-data-table/manage-data-table-rows/manage-data-table-rows.component';
import { SelectVisibilityRuleComponent } from './components/form-builder/select-visibility-rule/select-visibility-rule.component';
import { UiMultiInputComponent } from './components/ui-multi-input/ui-multi-input.component';
import { ManageDataService } from './services/manage-data.service';
import { SharedModule } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { DropdownModule } from 'primeng/dropdown';
import { CommonModule } from '@angular/common';
import { CheckboxModule } from 'primeng/checkbox';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { InputSwitchModule } from 'primeng/inputswitch';
import { AutoCompleteModule } from 'primeng/autocomplete';
import {
  CustomFieldValuePipeModule,
  FroalaDirectiveModule,
  NumberFormatDirectiveModule,
  NumberFormatPipe,
  NumberFormatPipeModule,
  StripHtmlPipe,
  SearchDirectiveModule,
  UploadFileModule,
  StripHtmlPipeModule,
  GlobalSearchModule,
} from 'utils-lib';
import { RadioButtonModule } from 'primeng/radiobutton';
import { CalendarModule } from 'primeng/calendar';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { ToastModule } from 'primeng/toast';
import { TooltipModule } from 'primeng/tooltip';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { MultiSelectModule } from 'primeng/multiselect';
import { FormBuilderNewComponent } from './components/form-builder/form-builder-new/form-builder-new.component';
import { AccordionModule } from 'primeng/accordion';
import { MenubarModule } from 'primeng/menubar';
import { TranslatePipeModule } from './pipes/translate.pipe';
import { TabViewModule } from 'primeng/tabview';
import { CustomTabViewComponent } from './components/form-builder/custom-tab-view/custom-tab-view.component';
import { AddCustomTabViewDialogComponent } from './components/form-builder/add-custom-tab-view-dialog/add-custom-tab-view-dialog.component';
import { CustomDynamicTabViewComponent } from './components/custom-dynamic-tab-view/custom-dynamic-tab-view.component';
import { RippleModule } from 'primeng/ripple';
import { AddCustomSectionDialogComponent } from './components/form-builder/add-custom-section-dialog/add-custom-section-dialog.component';
import { CustomDynamicSectionComponent } from './components/custom-dynamic-section/custom-dynamic-section.component';
import { RetrievedFieldSettingsComponent } from './components/form-builder/field-settings-templates/retrieved-field-settings/retrieved-field-settings.component';
import { RetrievedCustomFieldComponent } from './components/custom-dynamic-field/custom-form-templates/retrieved-custom-field/retrieved-custom-field.component';
import { AddCustomIconDialogComponent } from './components/form-builder/add-custom-icon-dialog/add-custom-icon-dialog.component';
import { PaginatorModule } from 'primeng/paginator';
import { TextInputAutocompleteModule } from './directives/text-input-autocomplete.module';
import { CustomInputComponent } from 'international-phone-number-input-wgh';

@NgModule({
  providers: [{ provide: 'ManageDataService', useClass: ManageDataService }, NumberFormatPipe, StripHtmlPipe],
  declarations: [
    FormBuilderComponent,
    FormBuilderNewComponent,
    AddFieldSetDialogComponent,
    CustomDynamicFieldComponent,
    UpdateFieldSetDialogComponent,
    TextCustomFieldComponent,
    EmailCustomFieldComponent,
    PhoneCustomFieldComponent,
    NumberCustomFieldComponent,
    FroalaCustomFieldComponent,
    CalendarCustomFieldComponent,
    DropdownCustomFieldComponent,
    SearchCustomFieldComponent,
    MultiSelectCustomFieldComponent,
    MultiTextCustomFieldComponent,
    ImportFileCustomFieldComponent,
    DropdownFieldSettingsComponent,
    RadioCustomFieldComponent,
    CheckboxCustomFieldComponent,
    FormRendererComponent,
    IconByFieldTypePipe,
    CustomDataTableComponent,
    DataTableSettingsComponent,
    ManageDataTableRowsComponent,
    SelectVisibilityRuleComponent,
    UiMultiInputComponent,
    CustomTabViewComponent,
    AddCustomTabViewDialogComponent,
    CustomDynamicTabViewComponent,
    AddCustomSectionDialogComponent,
    CustomDynamicSectionComponent,
    RetrievedFieldSettingsComponent,
    RetrievedCustomFieldComponent,
    AddCustomIconDialogComponent,
  ],
  exports: [CustomDynamicFieldComponent, FormRendererComponent],
  imports: [
    DragDropModule,
    SharedModule,
    TableModule,
    DropdownModule,
    CheckboxModule,
    FormsModule,
    ButtonModule,
    FieldsetModule,
    InputTextModule,
    InputSwitchModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    RadioButtonModule,
    NumberFormatDirectiveModule,
    UploadFileModule,
    FroalaDirectiveModule,
    CalendarModule,
    ToastModule,
    TooltipModule,
    CustomFieldValuePipeModule,
    NumberFormatPipeModule,
    StripHtmlPipeModule,
    MultiSelectModule,
    AccordionModule,
    MenubarModule,
    SharedModule,
    TranslatePipeModule,
    SharedModule,
    TabViewModule,
    ButtonModule,
    RippleModule,
    SharedModule,
    SharedModule,
    TabViewModule,
    CommonModule,
    CalendarModule,
    TranslatePipeModule,
    GlobalSearchModule,
    ButtonModule,
    PaginatorModule,
    TextInputAutocompleteModule,
    CustomInputComponent,
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class CustomFormModule {
  public static forRoot(
    FormBuilderService,
    RuleService,
    GlobalMessageService,
    SearchService,
    MessageService,
  ): ModuleWithProviders<any> {
    return {
      ngModule: CustomFormModule,
      providers: [
        { provide: 'FormBuilderService', useClass: FormBuilderService },
        { provide: 'RuleService', useClass: RuleService },
        { provide: 'GlobalMessageService', useClass: GlobalMessageService },
        { provide: 'SearchService', useClass: SearchService },
        { provide: 'MessageService', useExisting: MessageService },
      ],
    };
  }
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
