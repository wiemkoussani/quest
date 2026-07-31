import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class TableColumnFilterUtilService {
  removeColumnsWithHeaderEqual(tableColumns: TableColumn[], ...headers: string[]) {
    return tableColumns.filter((column) => {
      return !headers.some((header) => column.header === header);
    });
  }
  removeElementWithKeyEqual<T, K extends keyof T>(list: T[], key: K, valuesToRemove: T[K][]): T[] {
    return list.filter((item) => !valuesToRemove.some((value) => item[key] === value));
  }

  keepElementWithKeyEqual<T, K extends keyof T>(list: T[], key: K, valuesToRemove: T[K][]): T[] {
    return list.filter((item) => valuesToRemove.some((value) => item[key] === value));
  }
}
