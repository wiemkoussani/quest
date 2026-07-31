import { Component, OnInit } from '@angular/core';
import { ImportExceptionsHistoryServices } from '../../services/import-exceptions-history.services';
import { ImportExceptionHistory } from '../../models/ImportExceptionHistory';
import { TableUtil } from '../../../utils/models/table-util';
import { ImportExceptionsHistoryTableConfig } from '../../import-exceptions-history-table-config';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-grant-import-history',
  templateUrl: './grant-import-history.component.html',
  styleUrls: ['./grant-import-history.component.css'],
})
export class GrantImportHistoryComponent implements OnInit {
  translationData: any;
  histories: ImportExceptionHistory[] = [];
  tableUtil = new TableUtil(
    this.importExceptionsHistoryService.loadImportExceptionsHistoryPage,
    this.importExceptionsHistoryService.getImportExceptionsHistoryTableColumns,
    null,
    ImportExceptionsHistoryTableConfig.getImportExceptionsHistoryFieldMapping(),
  );

  constructor(
    private importExceptionsHistoryService: ImportExceptionsHistoryServices,
    private translate: TranslateService,
  ) {
    this.getTranslatedLabels();
  }

  ngOnInit(): void {
    this.importExceptionsHistoryService.getAll().subscribe((res) => (this.histories = res));
  }

  getTranslatedLabels() {
    this.translate.get('GRANT_IMPORT_EXCEPTIONS_HISTORY').subscribe((res) => {
      this.translationData = res;
    });
  }

  getField(history): string {
    if (history.relatedEntity == 'COMPANY') {
      switch (history.details) {
        case '10':
          return this.translationData.COMPANY_NAME;
        case '11':
          return this.translationData.LEGAL_FORM;
        case '14':
          return this.translationData.UNIQUE_IDENTIFIER;
        case '15':
          return this.translationData.ISSUANCE_DATE;
        case '16':
          return this.translationData.RIB;
        case '17':
          return this.translationData.ADDRESS;
        case '24':
          return this.translationData.ACTIVITY_START_DATE;
      }
    } else if (history.relatedEntity == 'NATIONAL_INTEREST_PROJECT') {
      switch (history.details) {
        case '8':
          return this.translationData.BENEFIT_DECISION_NUMBER;
        case '10':
          return this.translationData.NATIONAL_INTEREST_PROJECT_GRANT_CATEGORY;
        case '11':
          return this.translationData.DECREE_REFERENCES;
      }
    } else if (history.relatedEntity == 'ECONOMIC_PERFORMANCE') {
      switch (history.details) {
        case '8':
          return this.translationData.BENEFIT_DECISION_NUMBER;
        case '10':
          return this.translationData.ECONOMIC_PERFORMANCE_GRANT_TYPE;
        case '11':
          return this.translationData.ECONOMIC_PERFORMANCE_COMPANY;
        case '12':
          return this.translationData.ECONOMIC_PERFORMANCE_GRANT_CATEGORY;
        case '13':
          return this.translationData.INVESTMENT_AMOUNT;
      }
    } else if (history.relatedEntity == 'ECONOMIC_SECTORS') {
      switch (history.details) {
        case '8':
          return this.translationData.BENEFIT_DECISION_NUMBER;
        case '10':
          return this.translationData.ECONOMIC_SECTORS_GRANT_CATEGORY;
        case '11':
          return this.translationData.INVESTMENT_AMOUNT;
      }
    } else if (history.relatedEntity == 'PRIORITY_SECTORS') {
      switch (history.details) {
        case '8':
          return this.translationData.BENEFIT_DECISION_NUMBER;
        case '10':
          return this.translationData.PRIORITY_SECTORS_GRANT_CATEGORY;
        case '11':
          return this.translationData.INVESTMENT_AMOUNT;
        case '22':
          return this.translationData.BENEFIT_NAME;
      }
    } else if (history.relatedEntity == 'PROJECT') {
      switch (history.details) {
        case '9':
          return this.translationData.PROJECT_NATURE_OF_INVESTMENT;
        case '12':
          return this.translationData.PROJECT_SECTOR;
        case '13':
          return this.translationData.PROJECT_ACTIVITY;
        case '18':
          return this.translationData.PROJECT_GOVERNORATE;
        case '19':
          return this.translationData.PROJECT_DELEGATION;
        case '7':
          return this.translationData.PROJECT_DECLARATION_DEPOSIT_CERTIFICATE_NUMBER;
        case '20':
          return this.translationData.PROJECT_APPROVED_INVESTMENT_COST;
        case '21':
          return this.translationData.PROJECT_OCCUPATIONS_NUMBER;
        case '23':
          return this.translationData.PROJECT_GRANT_AMOUNT;
        case '24':
          return this.translationData.PROJECT_ACTIVITY_START_DATE;
        case '25':
          return this.translationData.PROJECT_INVESTMENT_PROCESS_PROGRESS_PERCENTAGE;
      }
    } else if (history.relatedEntity == 'CONTACT') {
      switch (history.details) {
        case '1':
          return this.translationData.FULLNAME;
        case '2':
          return this.translationData.CONTACT_NATIONALITY;
        case '3':
          return this.translationData.CINPASSPORT;
        case '4':
          return this.translationData.ADDRESS;
        case '5':
          return this.translationData.PHONE;
      }
    } else if (history.relatedEntity == 'REGIONAL_DEVELOPMENT_GRANT') {
      switch (history.details) {
        case '8':
          return this.translationData.BENEFIT_DECISION_NUMBER;
        case '10':
          return this.translationData.REGIONAL_DEVELOPMENT_GRANT_TYPE;
        case '12':
          return this.translationData.INVESTMENT_AMOUNT;
      }
    } else if (history.relatedEntity == 'SUSTAINABLE_DEVELOPMENT') {
      switch (history.details) {
        case '8':
          return this.translationData.BENEFIT_DECISION_NUMBER;
        case '10':
          return this.translationData.SUSTAINABLE_DEVELOPMENT_GRANT_CATEGORY;
        case '11':
          return this.translationData.INVESTMENT_AMOUNT;
      }
    } else if (history.relatedEntity == 'FINANCIAL_PLAN') {
      switch (history.details) {
        case '2':
          return this.translationData.SOCIAL_CAPITAL_REQUIRED_FIELD;
        case '3':
          return this.translationData.EQUITY_CAPITAL_REQUIRED_FIELD;
        case '4':
          return this.translationData.ASSOCIATED_CURRENT_ACCOUNTS_REQUIRED_FIELD;
        case '5':
          return this.translationData.TERM_CREDIT_REQUIRED_FIELD;
        case '6':
          return this.translationData.SHORT_TERM_CREDIT_REQUIRED_FIELD;
        case '7':
          return this.translationData.MEDIUM_TERM_CREDIT_REQUIRED_FIELD;
        case '8':
          return this.translationData.LEASING_CREDIT_REQUIRED_FIELD;
        case '9':
          return this.translationData.FOREIGN_CREDIT_REQUIRED_FIELD;
        case '10':
          return this.translationData.OTHER_CREDIT_REQUIRED_FIELD;
        case '11':
          return this.translationData.ENDOWMENT_REQUIRED_FIELD;
        case '12':
          return this.translationData.DONATION_REQUIRED_FIELD;
        case '13':
          return this.translationData.CAPITAL_INCREASE_REQUIRED_FIELD;
        case '14':
          return this.translationData.LOCAL_SUPPLIER_CREDIT_REQUIRED_FIELD;
        case '15':
          return this.translationData.FOREIGN_SUPPLIER_CREDIT_REQUIRED_FIELD;
      }
    } else if (history.relatedEntity == 'INVESTMENT_PLAN') {
      switch (history.details) {
        case '29':
          return this.translationData.LAND_FIELD_REQUIRED;
        case '30':
          return this.translationData.CIVIL_ENGINEERING_EXPENDITURE_FIELD_REQUIRED;
        case '31':
          return this.translationData.FURNISHING_EXPENDITURE_FIELD_REQUIRED;
        case '32':
          return this.translationData.IMPORTED_EQUIPMENT_FIELD_REQUIRED;
        case '33':
          return this.translationData.LOCAL_EQUIPMENT_FIELD_REQUIRED;
        case '34':
          return this.translationData.TRANSPORT_EQUIPMENT_FIELD_REQUIRED;
        case '35':
          return this.translationData.APPROACH_AND_MISCELLANEOUS_EXPENSES_FIELD_REQUIRED;
        case '36':
          return this.translationData.WORKING_CAPITAL_FIELD_REQUIRED;
      }
    }
  }
}
