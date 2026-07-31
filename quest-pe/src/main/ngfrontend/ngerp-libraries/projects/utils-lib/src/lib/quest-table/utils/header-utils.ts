import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class HeaderUtils {
  public static filterVisibleTemplates(tableColumns: TableColumn[], headerConfigTemplates: string[], minus: boolean) {
    let visibleTemplates = tableColumns
      .filter((tableColumn) => !tableColumn.invisible && tableColumn.clientVisible)
      .map((tableColumn) => tableColumn.template);

    let visibleTemplatesNumber = headerConfigTemplates.filter((template) => visibleTemplates.includes(template)).length;

    if (minus) {
      return 3;
    }
    return visibleTemplatesNumber;
  }
}
