import { TableColumn } from 'models-lib';
import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';

export class TableColumnExitService {
  public static getExitTableColumns() {
    return [
      new TableColumn('EXIT_OUTLOOK.EXPECTED_EXIT', 'expectedExits', 'expectedExits'),
      new TableColumn('EXIT_OUTLOOK.DATE_START_PROCESS', 'startProcessDate', 'startProcessDate'),
      new TableColumn('EXIT_OUTLOOK.EXPECTED_MULTIPLE', 'exitMultiples', 'exitMultiples'),
    ];
  }
}
