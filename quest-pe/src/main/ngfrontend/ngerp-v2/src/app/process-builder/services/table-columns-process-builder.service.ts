import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

export class TableColumnsProcessBuilderService {
  public static getTableColumns() {
    return [
      new TableColumn('Document title', 'label', 'label'),
      new TableColumn('Description', 'description', 'description'),
    ];
  }
}
