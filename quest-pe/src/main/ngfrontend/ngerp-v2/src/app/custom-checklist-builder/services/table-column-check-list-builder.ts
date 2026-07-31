import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class TableColumnCheckListBuilder {
  public static getCheckListBuilderTableColumns() {
    return [
      new TableColumn('TABLE.CHECKLIST_NAME', 'name', 'ChecklistName'),
      new TableColumn('Description', 'Description', 'Description'),
    ];
  }
}
