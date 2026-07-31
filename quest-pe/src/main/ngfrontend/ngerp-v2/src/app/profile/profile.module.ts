import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AddUserProfileComponent } from './components/add-user-profile/add-user-profile.component';
import { AddCompanyProfileComponent } from './components/add-company-profile/add-company-profile.component';
import { UserProfileComponent } from './components/user-profile/user-profile.component';
import { CompanyProfileComponent } from './components/company-profile/company-profile.component';
import {
  CountriesTreeDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  SearchDirectiveModule,
  SectorsTreeDirectiveModule,
  TextLimitPipeModule,
  QuestTableModule,
} from 'utils-lib';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { ToastModule } from 'primeng/toast';
import { MultiSelectModule } from 'primeng/multiselect';
import { DialogModule } from 'primeng/dialog';
import { CompanyProfileMetricConfigComponent } from './components/company-profile-metric-config/company-profile-metric-config.component';
import { AddCompanyProfileMetricConfigComponent } from './components/add-company-profile-metric-config/add-company-profile-metric-config.component';
import { CheckboxModule } from 'primeng/checkbox';
import { ListboxModule } from 'primeng/listbox';
import { TranslateModule } from '@ngx-translate/core';
import { OverlayPanelModule } from 'primeng/overlaypanel';

@NgModule({
  imports: [
    CommonModule,
    SearchDirectiveModule,
    FroalaDirectiveModule,
    AutoCompleteModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    FormsModule,
    ButtonModule,
    TranslateModule,
    TableModule,
    ToastModule,
    MultiSelectModule,
    InputValidationDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    TextLimitPipeModule,
    CountriesTreeDirectiveModule,
    SectorsTreeDirectiveModule,
    DialogModule,
    CheckboxModule,
    ListboxModule,
    FeatureToggleDirectiveModule,
    OverlayPanelModule,
    QuestTableModule,
  ],
  declarations: [
    AddUserProfileComponent,
    AddCompanyProfileComponent,
    UserProfileComponent,
    CompanyProfileComponent,
    CompanyProfileMetricConfigComponent,
    AddCompanyProfileMetricConfigComponent,
  ],
  // entryComponents: [
  //   AddCompanyProfileComponent,
  //   AddUserProfileComponent,
  //   CompanyProfileComponent,
  //   UserProfileComponent,
  //   AddCompanyProfileMetricConfigComponent,
  //   CompanyProfileMetricConfigComponent,
  // ],
})
export class ProfileModule {}
