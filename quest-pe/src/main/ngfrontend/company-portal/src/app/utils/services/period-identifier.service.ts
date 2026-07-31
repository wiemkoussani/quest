import { Injectable } from '@angular/core';
import { Parameter } from '../../utils/models/parameter';
import { isUndefined } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class PeriodIdentifierService {
  constructor() {}
  public extractPotentialSelectedDateOrPeriod(identifier: String): string {
    const numberOfPoints = identifier.split('.').length - 1;
    if (numberOfPoints == 0) return 'At entry | At exit';
    else if (identifier.indexOf('/') != -1) return 'Date';
    return 'Period';
  }
  public tokenizeIdentifier(identifier: String): string[] {
    const numberOfPoints = identifier.split('.').length - 1;
    const hasExtraPoints = ![0, 2, 3].some((n) => n == numberOfPoints);
    if (hasExtraPoints) {
      throw new Error(
        `Identifier with points must be a Date Pattern like 'FY.01/01/2020.F' or Period Pattern like 'CY.2Q.2020.A' but found '${identifier}'`,
      );
    }
    if (numberOfPoints != 2 && identifier.indexOf('/') != -1) {
      throw new Error(`Date Pattern must be like 'FY.01/01/2020.F' but found '${identifier}'`);
    }
    const result: string[] = identifier.split('.');
    if (identifier.indexOf('/') == -1 && result.length == 3) {
      result.splice(1, 0, 'annual');
      console.log({ result });
    }
    return result;
  }
  public createYearTypeFromToken(token: string): string {
    if (token == 'FY') return 'Fiscal Year';
    else if (token == 'CY') return 'Calendar Year';
    throw new Error(`Year type must equal 'FY' or 'CY', but found '${token}'`);
  }
  public createExactDateFromToken(token: string) {
    if (Date.parse(this.convertDayMonthYearToMonthDayYear(token))) {
      return new Date(Date.parse(this.convertDayMonthYearToMonthDayYear(token)));
    }
    throw new Error(`Date doesn\'t match 'dd/mm/yyyy' format`);
  }
  public createPeriodTypeAndValueFromToken(
    token: string,
    monthsList: any[],
    quartersList: any[],
    halfYearsList: any[],
    anuual: any[],
  ): string[] {
    if (token == 'annual' || token == 'Y') return ['Annual', null];

    const periodType = this.createPeriodType(token);
    const periodValue = this.createPeriodValue(periodType, token, monthsList, quartersList, halfYearsList, anuual);
    return [periodType, periodValue];
  }
  private convertDayMonthYearToMonthDayYear(token: string) {
    const arr: string[] = token.split('/');
    if (arr[0].length != 2) throw new Error("Date doesn't match 'dd/mm/yyyy' format");
    if (arr[1].length != 2) throw new Error("Date doesn't match 'dd/mm/yyyy' format");
    [arr[0], arr[1]] = [arr[1], arr[0]];
    return arr.toString();
  }
  private createPeriodType(token: any): string {
    const lastLetter = token[token.length - 1];
    if (lastLetter == 'M') return 'Month';
    else if (lastLetter == 'Q') return 'Quarter';
    else if (lastLetter == 'H') return 'Half year';
    else if (lastLetter == 'Y') return 'Annual';
    throw new Error(`Year period must equal 'M', 'Q' or 'H',Y, but found '${token}'`);
  }

  private createPeriodValue(
    periodType: string,
    token: string,
    monthsList: any[],
    quartersList: any[],
    halfYearsList: any[],
    annual: any[],
  ): string {
    const index: number = +token.slice(0, -1);
    let result: any = null;
    switch (periodType) {
      case 'Month':
        if (index >= 1 && index <= 12) result = monthsList[index - 1].toString();
        else throw new Error(`Months value between 1 and 12, but found ${index}`);
        break;
      case 'Quarter':
        if (index >= 1 && index <= 4) result = quartersList[index - 1];
        else throw new Error(`Quarters value between 1 and 4, but found ${index}`);
        break;
      case 'Half year':
        if (index >= 1 && index <= 2) result = halfYearsList[index - 1];
        else throw new Error(`Half year value between 1 and 2, but found ${index}`);
        break;
      case 'Annual':
        if (index == 1) result = annual[index - 1];
        else throw new Error(`Year value must be 1, but found ${index}`);
        break;
      default:
        throw new Error(`Can not extract period type from identifier`);
    }
    return result;
  }
  public createYearFromToken(token: string): number {
    if (+token) return +token;
    throw new Error(`year must be numeric value, but found '${token}'`);
  }
  public createScenarioFromToken(token: string, scenarios: Parameter[]) {
    const result: Parameter = scenarios.find(
      (scenario) => scenario.value[0].toUpperCase() == token[0] && scenario.value[1].toUpperCase() == token[1],
    );
    if (!isUndefined(result)) {
      return result;
    }
    throw new Error(`Scenarios are represented by the two first characters (capital letter), but found '${token}'`);
  }
}
