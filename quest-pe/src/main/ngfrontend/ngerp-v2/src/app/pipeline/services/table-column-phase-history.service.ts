import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

export class TableColumnPhaseHistoryService {
  public static getPhaseHistoryTableColumns() {
    return [
      new TableColumn('Requested status', 'requestedStatus', 'requestedStatus'),
      new TableColumn('Date', 'date', 'date'),
      new TableColumn('Applicant', 'applicant', 'applicant'),
    ];
  }
}
