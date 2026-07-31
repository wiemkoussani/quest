import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AddRuleComponent } from './components/add-rule/add-rule.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { InputSwitchModule } from 'primeng/inputswitch';
import { PanelModule } from 'primeng/panel';
import { ToastModule } from 'primeng/toast';
import { TooltipModule } from 'primeng/tooltip';
import { FieldsetModule } from 'primeng/fieldset';
import { AccordionModule } from 'primeng/accordion';
import {
  TableIconsModule,
  QuestTableModule,
  CountriesTreeDirectiveModule,
  FroalaDirectiveModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  StripHtmlPipeModule,
  TextLimitPipeModule,
} from 'utils-lib';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { FormsModule } from '@angular/forms';
import { CalendarModule as calendarModule } from 'primeng/calendar';
import { RuleOperandListComponent } from './components/rule-operand-list/rule-operand-list.component';
import { RuleListComponent } from './components/rule-list/rule-list.component';
import { RuleOperandValuesComponent } from './components/rule-operand-values/rule-operand-values.component';
import { CriteriaSelectionComponent } from './components/criteria-selection/criteria-selection.component';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { FieldToIconPipe } from './pipes/field-to-icon.pipe';
import { TableModule } from 'primeng/table';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { CheckboxModule } from 'primeng/checkbox/';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  declarations: [
    AddRuleComponent,
    RuleOperandListComponent,
    RuleListComponent,
    RuleOperandValuesComponent,
    CriteriaSelectionComponent,
    FieldToIconPipe,
  ],
  imports: [
    FormsModule,
    QuestTableModule,
    TableModule,
    TableIconsModule,
    ToastModule,
    GlobalDeleteDirectiveModule,
    ButtonModule,
    PanelModule,
    AutoCompleteModule,
    CommonModule,
    FroalaDirectiveModule,
    DropdownModule,
    InputSwitchModule,
    SearchDirectiveModule,
    CountriesTreeDirectiveModule,
    SectorsTreeDirectiveModule,
    TooltipModule,
    calendarModule,
    FieldsetModule,
    AccordionModule,
    DragDropModule,
    TextLimitPipeModule,
    StripHtmlPipeModule,
    CheckboxModule,
    UtilsModule,
  ],
  // entryComponents: [AddRuleComponent],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class CustomRuleModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}
