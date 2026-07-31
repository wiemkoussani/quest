import { NgModule } from '@angular/core';
import { CommonModule, NgForOf, NgIf } from '@angular/common';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { BlockUIModule } from 'primeng/blockui';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ToolbarModule } from 'primeng/toolbar';
import { TreeTableModule } from 'primeng/treetable';
import { CheckboxModule } from 'primeng/checkbox';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import {
  NumberFormatDirectiveModule,
  SearchDirectiveModule,
  InputValidationDirectiveModule,
  FeatureToggleDirectiveModule, GlobalSearchModule,
} from 'utils-lib';
import { ParameterNewComponent } from './components/parameter-new/parameter-new.component';
import { EditNodeComponent } from './components/edit-node/edit-node.component';
import { DragDropModule } from 'primeng/dragdrop';
import { TableModule } from 'primeng/table';
import { LimitToPipeModule } from 'window-lib';
import { ComponentConfigurationTabsComponent } from './components/component-configuration-tabs/component-configuration-tabs.component';
import { ParametersConfigurationComponent } from './components/component-configuration-tabs/parameters-configuration/parameters-configuration.component';
import { DeleteConfigurationComponent } from './components/delete-configuration/delete-configuration.component';
import { IpAddressRestrictionsComponent } from './components/ip-address-restrictions/ip-address-restrictions.component';
import { DefaultValueComponent } from './components/default-value/default-value.component';
import { CalendarModule } from 'primeng/calendar';
import { PanelModule } from 'primeng/panel';
import { TabViewModule } from 'primeng/tabview';
import { InputTextModule } from 'primeng/inputtext';
import { RadioButtonModule } from 'primeng/radiobutton';
import { FieldsetModule } from 'primeng/fieldset';
import { MainPageConfigComponent } from './components/main-page-config/main-page-config.component';
import { DisplayConfigService } from './services/DisplayConfig.service';
import { TranslateModule } from '@ngx-translate/core';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { PasswordPolicyComponent } from './components/password-policy/password-policy.component';
import { PaginatorModule } from 'primeng/paginator';
import { DropdownModule } from 'primeng/dropdown';
import { AddCashflowFieldLinkComponent } from './components/component-configuration-tabs/add-cashflow-field-link/add-cashflow-field-link.component';
import { UtilsModule } from '../utils/utils.module';
import { TooltipModule } from 'primeng/tooltip';
import {TextInputAutocompleteModule} from "form-builder-lib";
import { ButtonDirective } from 'primeng/button';

@NgModule({
  imports: [
    CommonModule,
    ToastModule,
    FormsModule,
    BlockUIModule,
    ProgressSpinnerModule,
    ToolbarModule,
    TreeTableModule,
    CheckboxModule,
    DialogModule,
    CalendarModule,
    AutoCompleteModule,
    NumberFormatDirectiveModule,
    SearchDirectiveModule,
    UtilsModule,
    InputValidationDirectiveModule,
    DragDropModule,
    TableModule,
    LimitToPipeModule,
    ToastModule,
    PanelModule,
    TabViewModule,
    RadioButtonModule,
    InputTextModule,
    FieldsetModule,
    TranslateModule,
    FeatureToggleDirectiveModule,
    OverlayPanelModule,
    PaginatorModule,
    DropdownModule,
    TooltipModule,
    FormsModule,
    NgIf,
    TextInputAutocompleteModule,
    ButtonDirective,
    FormsModule,
    InputTextModule,
    NgForOf,
    NgIf,
    GlobalSearchModule,
  ],
  declarations: [
    ParameterNewComponent,
    EditNodeComponent,
    ParametersConfigurationComponent,
    ComponentConfigurationTabsComponent,
    DeleteConfigurationComponent,
    IpAddressRestrictionsComponent,
    DefaultValueComponent,
    MainPageConfigComponent,
    PasswordPolicyComponent,
    AddCashflowFieldLinkComponent,
  ],
  // entryComponents: [
  //   ParameterComponent,
  //   ParameterNewComponent,
  //   EditNodeComponent,
  //   ParametersConfigurationComponent,
  //   ComponentConfigurationTabsComponent,
  //   DeleteConfigurationComponent,
  //   IpAddressRestrictionsComponent,
  //   DefaultValueComponent,
  //   MainPageConfigComponent,
  // ],
})
export class ParametersModule {}
