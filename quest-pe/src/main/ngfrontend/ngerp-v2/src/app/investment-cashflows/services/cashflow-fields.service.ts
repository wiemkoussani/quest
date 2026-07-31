import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CashflowFieldSingularValue } from '../models/CashflowFieldSingularValue';
import { LanguageService } from 'utils-lib';
import { CashflowFields } from '../models/cashflow-fields';
import { CashflowFieldsConfigurationsMap } from '../models/cashflow-fields-map';
import { Cashflow } from '../models/cashflow';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class CashflowFieldsService extends BaseHttpService {
  cashflowFieldsConfiguration: Map<string, string>;
  cashflowList: any[] = [];
  cashflowFieldsMap = new Map<string, CashflowFields>();

  constructor(private http: HttpClient, private languageService: LanguageService) {
    super('');
    this.cashflowFieldsConfiguration = CashflowFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  }

  getActiveAndNonPrincipalCashflowFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/cashflow-fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }
  getActiveCashflowFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/cashflow-fields/withPrincipal`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }
  public getCashflowFieldsByTransactionType(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getFieldValue(
    cashflow: Cashflow,
    field: CashflowFields,
    valuesList: CashflowFieldSingularValue[],
    entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT' | 'SEARCH' | 'FILE' | 'CASHFLOW_LIST',
  ): any {
    if (field.staticField) {
      if (field.fieldType === 'SEARCH') {
        if (field.label === 'Currency') {
          return cashflow[this.cashflowFieldsConfiguration[field.label]]?.name;
        } else if (field.label === 'Calculation method') {
          return cashflow[this.cashflowFieldsConfiguration[field.label]];
        }
        return cashflow[this.cashflowFieldsConfiguration[field.label]]?.value;
      }
      return cashflow[this.cashflowFieldsConfiguration[field.label]];
    }
    let value;
    switch (entityType) {
      case 'COMPANY':
        value = 0;
        if (valuesList?.length > 0) {
          value = valuesList[0]?.amountValue?.amountCC;
        }
        break;
      case 'FUND':
        value = 0;
        if (valuesList?.length > 0) {
          value = valuesList[0]?.amountValue?.amountFC;
        }
        break;
      case 'INSTRUMENT':
        value = 0;
        if (valuesList?.length > 0) {
          value = valuesList[0]?.amountValue?.amountIC;
        }
        break;
      case 'SEARCH':
        value = '';
        if (valuesList?.length > 0) {
          if (this.languageService.lang == 'en') {
            value = valuesList[0]?.value;
          } else {
            value = valuesList[0]?.frenchValue;
          }
        }
        break;
      case 'FILE':
        if (valuesList?.length > 0) {
          value = this.parseDocuments(valuesList[0].value);
        }
        break;
      case 'CASHFLOW_LIST':
        {
          let displayLabel = '';
          if (valuesList?.length > 0) {
            if (!isNil(field.cashflowListFieldConfigurations)) {
              field.cashflowListFieldConfigurations.forEach((configuration) => {
                if (
                  configuration?.currentTransactionTypeList != null &&
                  configuration.currentTransactionTypeList.some((tr) => tr.code == cashflow?.transactionNature?.code)
                ) {
                  displayLabel = configuration.displayLabel;
                }
              });
            }
          }
          value = this.getCashflow(valuesList[0].value, displayLabel);
        }

        break;
      default:
        if (valuesList?.length > 0) {
          value = valuesList[0].value;
        }
        break;
    }
    if (entityType == 'FILE') {
      return value;
    }
    return value != null ? value : '';
  }

  parseDocuments(value: string): any[] {
    try {
      return value ? (JSON.parse(value) as any[]) : [];
    } catch (e) {
      console.error('Erreur de parsing JSON :', e);
      return [];
    }
  }
  getCashflow(id: number, displayLabel: string) {
    let fundCashflow: Cashflow;

    this.cashflowList.forEach((cashflow) => {
      if (cashflow.id == id) {
        fundCashflow = cashflow;
      }
    });
    return this.addDisplayLabelToCashflow(fundCashflow, displayLabel);
  }
  extractKeys(template: string): string[] {
    const matches = [...template.matchAll(/\$\{([^}]+)\}/g)];
    return matches.map((match) => match[1]);
  }
  buildDisplayLabel(template: string, valueMap: Map<string, string>): string {
    return template.replace(/\$\{([^}]+)\}/g, (_, key) => {
      return valueMap.get(key) ?? '';
    });
  }

  addDisplayLabelToCashflow(cashflow: any, template: string): any {
    if (!isNil(cashflow)) {
      let cashflowFieldValueMap = new Map<string, string>();
      let keys: string[] = this.extractKeys(template);
      cashflow.cashflowFieldValues.forEach((fieldValue) => {
        let field = fieldValue.cashflowField;
        if (field.active && keys.includes(field.labelKey)) {
          let entityType: any = field.fieldType != 'MULTICURRENCY' ? field.fieldType : 'INSTRUMENT';
          let value = this.getFieldValue(cashflow, field, fieldValue.values, entityType);
          cashflowFieldValueMap.set(field.labelKey, value);
        }
      });
      keys.forEach((key) => {
        if (this.cashflowFieldsMap.has(key) && this.cashflowFieldsMap.get(key).principalField) {
          let value = '';
          switch (key) {
            case 'CASHFLOW.CASHFLOW_DIALOG.FUND':
              value = cashflow.fund.name;
              break;
            case 'CASHFLOW.CASHFLOW_DIALOG.COMPANY':
              value = cashflow.company.name;
              break;
            case 'CASHFLOW.CASHFLOW_DIALOG.INSTRUMENT':
              value = cashflow.instrument.name;
              break;
            case 'CASHFLOW.CASHFLOW_DIALOG.SUBFUND':
              value = cashflow.subFund.releaseYear;
              break;
            case 'CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_NATURE':
              value = cashflow.transactionNature.code;
              break;
            case 'CASHFLOW.CASHFLOW_DIALOG.INVESTMENT_SCOPE':
              value = this.snakeUpperToLabel(cashflow.investmentScope);
              break;
            case 'CASHFLOW.CASHFLOW_DIALOG.DATE':
              value = this.formatDate(cashflow.date);
              break;

            default:
              value = cashflow.fund.name;
              break;
          }
          cashflowFieldValueMap.set(key, value);
        }
      });
      let displayLabel = this.buildDisplayLabel(template, cashflowFieldValueMap);
      cashflow.displayLabel = displayLabel;
      return cashflow;
    }
  }
  formatDate(date: Date | number | string): string {
    if (!date) {
      return '';
    }

    const d = new Date(date);

    const day = String(d.getDate()).padStart(2, '0');
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const year = d.getFullYear();

    return `${day}/${month}/${year}`;
  }
  snakeUpperToLabel(value: string): string {
    return value
      .toLowerCase()
      .split('_')
      .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ');
  }
}
