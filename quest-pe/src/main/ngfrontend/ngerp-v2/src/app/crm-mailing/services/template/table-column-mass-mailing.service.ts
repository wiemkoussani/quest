import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

export class TableColumnMassMailingService {
  public static getMassMailingTableColumns() {
    return [
      new TableColumn('Template Name', 'name', 'name'),
      new TableColumn('Creation Date ', 'creationDate', 'creationDate'),
      new TableColumn('Select ', 'select', 'select', '', null, '', '', false, false, false),
      new TableColumn('Update', 'update', 'update', '', null, '', '', false, false, false),
      new TableColumn('Delete', 'delete', 'delete', '', null, '', '', false, false, false),
      new TableColumn('Preview', 'preview', 'preview'),
    ];
  }
}
