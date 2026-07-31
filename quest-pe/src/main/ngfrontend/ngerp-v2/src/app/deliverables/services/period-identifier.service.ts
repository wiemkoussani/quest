import { Injectable } from '@angular/core';
import { Parameter } from 'models-lib';
import { isUndefined } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class PeriodIdentifierService {
  constructor() {}
  public extractPotentialSelectedDateOrPeriod(identifier: String): string {
    return identifier.indexOf('/') != -1 ? 'Date' : 'Period';
  }
  public tokenizeIdentifier(identifier: String): string[] {
    const numberOfPoints = identifier.split('.').length - 1;
    const hasExtraPoints = ![0, 1, 2, 3].some((n) => n == numberOfPoints);
    const tokens: string[] = identifier.split('.');
    if (hasExtraPoints) {
      throw new Error(
        `Identifier with points must be a Date Pattern like 'FY.01/01/2020.F' or Period Pattern like 'CY.2Q.2020.A' but found '${identifier}'`,
      );
    }
    if (numberOfPoints != 2 && identifier.indexOf('/') != -1) {
      throw new Error(`Date Pattern must be like 'FY.01/01/2020.F' but found '${identifier}'`);
    }
    if (numberOfPoints == 2 && identifier.indexOf('/') != -1 && !['FY', 'CY'].includes(tokens[0])) {
      throw new Error(`Date Pattern must be like 'FY.01/01/2020.F' but found '${identifier}'`);
    }
    if (numberOfPoints == 2 && identifier.indexOf('/') != -1 && tokens[2].length != 2) {
      throw new Error(`Date Pattern must be like 'FY.01/01/2020.F' but found '${identifier}'`);
    }
    const result: string[] = identifier.split('.');
    // if((identifier.indexOf('/') == -1) && (result.length == 3)){
    //   result.splice(1, 0, 'annual');
    //   console.log({result: result});
    // }
    return result;
  }
  public createYearTypeFromToken(token: string): string {
    if (token == 'FY') return 'FISCAL_YEAR';
    else if (token == 'CY') return 'CALENDAR_YEAR';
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
    else if (token.length == 4) {
      //isYear
      return 'Annual';
    }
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
    const periodIndex: number = +token.slice(0, -1);
    let result: any = null;
    console.log({ annual });
    switch (periodType) {
      case 'Month':
        if (periodIndex >= 1 && periodIndex <= 12) result = monthsList[periodIndex - 1].toString();
        else throw new Error(`Months value between 1 and 12, but found ${periodIndex}`);
        break;
      case 'Quarter':
        if (periodIndex >= 1 && periodIndex <= 4) result = quartersList[periodIndex - 1];
        else throw new Error(`Quarters value between 1 and 4, but found ${periodIndex}`);
        break;
      case 'Half year':
        if (periodIndex >= 1 && periodIndex <= 2) result = halfYearsList[periodIndex - 1];
        else throw new Error(`Half year value between 1 and 2, but found ${periodIndex}`);
        break;
      case 'Annual':
        if (periodIndex == 1) result = annual[periodIndex - 1];
        else if (token.length == 4) result = annual[0];
        else throw new Error(`Year value must be 1, but found ${periodIndex}`);
        break;
      default:
        throw new Error(`Can not extract period type from identifier`);
    }
    console.log({ result });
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
