import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { AlterTemplateComponent } from 'src/app/deliverables/components/templates/alter-template/alter-template.component';
import { SubmitTemplateDataComponent } from 'src/app/deliverables/components/templates/submit-template-data/submit-template-data.component';
import { TemplateBuilderComponent } from 'src/app/deliverables/components/templates/template-builder/template-builder.component';
import { AddFromCalculatedMetricComponent } from 'src/app/deliverables/components/templates/template-builder/add-from-calculated-metric/add-from-calculated-metric.component';
import { EditWrapperComponent } from 'src/app/deliverables/components/templates/template-builder/edit-wrapper/edit-wrapper.component';
import { TemplateRendererComponent } from 'src/app/deliverables/components/templates/template-renderer/template-renderer.component';
import { FieldsetTemplateElementComponent } from 'src/app/deliverables/components/templates/template-builder/elements/containers/fieldset-template-element/fieldset-template-element.component';
import { DecimalEditWindowComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/decimal/decimal-edit-window/decimal-edit-window.component';
import { DecimalComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/decimal/decimal.component';
import { MetricTagComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/metric-tag/metric-tag.component';
import { SelectionEditWindowComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/selection/selection-edit-window/selection-edit-window.component';
import { SelectionComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/selection/selection.component';
import { TextEditWindowComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/text/text-edit-window/text-edit-window.component';
import { TextComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/text/text.component';
import { YesNoEditWindowComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/yes-no/yes-no-edit-window/yes-no-edit-window.component';
import { YesNoComponent } from 'src/app/deliverables/components/templates/template-builder/elements/leafs/yes-no/yes-no.component';
import { FroalaDirectiveModule } from 'src/app/utils/directives/froala.directive';
import { DialogModule } from 'primeng/dialog';
import { SelectButtonModule } from 'primeng/selectbutton';

import { InputTextModule } from 'primeng/inputtext';
import { RadioButtonModule } from 'primeng/radiobutton';
import { PanelModule } from 'primeng/panel';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { DropdownModule } from 'primeng/dropdown';
import { FieldsetModule } from 'primeng/fieldset';
import { CalendarModule } from 'primeng/calendar';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ToastModule } from 'primeng/toast';
import { InputSwitchModule } from 'primeng/inputswitch';
import { NumberFormatDirectiveModule } from '../utils/directives/number-format.directive';
import { ButtonModule } from 'primeng/button';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { UiMultiInputComponent } from 'src/app/utils/components/ui-multi-input/ui-multi-input.component';
import { DateEditWindowComponent } from './components/templates/template-builder/elements/leafs/date/date-edit-window/date-edit-window.component';
import { DateComponent } from './components/templates/template-builder/elements/leafs/date/date.component';
import { FieldsetEditWindowComponent } from './components/templates/template-builder/elements/containers/fieldset-template-element/fieldset-edit-window/fieldset-edit-window.component';
import { TextInputAutocompleteModule } from 'form-builder-lib';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    HttpClientModule,
    DropdownModule,
    FroalaDirectiveModule,
    FieldsetModule,
    ToastModule,
    InputSwitchModule,
    NumberFormatDirectiveModule,
    ButtonModule,
    OverlayPanelModule,
    FroalaViewModule,
    AutoCompleteModule,
    RadioButtonModule,
    DialogModule,
    InputTextModule,
    SelectButtonModule,
    CalendarModule,
    TextInputAutocompleteModule,
    PanelModule,
  ],
  declarations: [
    AlterTemplateComponent,
    TemplateRendererComponent,
    FieldsetTemplateElementComponent,
    FieldsetEditWindowComponent,
    SubmitTemplateDataComponent,
    TemplateBuilderComponent,
    AddFromCalculatedMetricComponent,
    EditWrapperComponent,
    DecimalEditWindowComponent,
    DecimalComponent,
    MetricTagComponent,
    SelectionEditWindowComponent,
    SelectionComponent,
    TextEditWindowComponent,
    TextComponent,
    YesNoEditWindowComponent,
    YesNoComponent,
    UiMultiInputComponent,
    DateEditWindowComponent,
    DateComponent,
  ],
})
export class TemplateModule {}
