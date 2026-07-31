import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class InputExpressionValidationService {
  exportRegex: RegExp = new RegExp('^[=|+|\\-|@]');

  constructor() {}

  validateInputByExportRegex(value: string): boolean {
    return this.exportRegex.test(value.trim());
  }
}
