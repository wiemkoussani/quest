import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { SearchDirectiveModule } from '../utils/directives/search.directive';
import { ButtonModule } from 'primeng/button';
import { InputValidationDirectiveModule } from '../utils/directives/input-validation.directive';
import { CompaniesListComponent } from './components/companies-list/companies-list.component';
import { TableModule } from 'primeng/table';
import { StatusPipe } from '../utils/pipes/status.pipe';
import { MenubarModule } from 'primeng/menubar';
import { SharedModule } from 'primeng/api';
import { TabViewModule } from 'primeng/tabview';
import { CompanyStatusHistoryComponent } from './components/company-status-history/company-status-history.component';
import { PaginatorModule } from 'primeng/paginator';
import { CustomAboutCompanyComponent } from './components/custom-about-company/custom-about-company.component';
import { CompanyAndDealModule } from 'company-deal-lib';
import { TranslateModule } from '@ngx-translate/core';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    AutoCompleteModule,
    ButtonModule,
    ReactiveFormsModule,
    InputValidationDirectiveModule,
    TableModule,
    MenubarModule,
    TabViewModule,
    ButtonModule,
    CommonModule,
    SharedModule,
    FormsModule,
    ReactiveFormsModule,
    PaginatorModule,
    ButtonModule,
    CommonModule,
    CompanyAndDealModule,
    SharedModule,
    TranslateModule,
    CommonModule,
    TranslateModule,
    TranslateModule,
  ],
  declarations: [CompanyStatusHistoryComponent, CompaniesListComponent, StatusPipe, CustomAboutCompanyComponent],
  exports: [CustomAboutCompanyComponent],
})
export class CompanyModule {}
