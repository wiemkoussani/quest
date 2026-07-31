import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class TableColumnRoleService {
  public static getTableColumnRole() {
    return [new TableColumn('TABLE.NAME', 'roleDto', 'name')];
  }
}
