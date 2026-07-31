import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

export class TableColumnTeamStructureService {
  public static getTableColumnTeamStructure() {
    return [new TableColumn('Role', 'label', 'Member'), new TableColumn('Simple/Multiple', 'type', 'type')];
  }
}
