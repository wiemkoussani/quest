import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TableColumn } from 'models-lib';

export class TableColumnShareholdingService {
  public static getAffiliateTableColumns() {
    return [
      new TableColumn('Name', 'name.name', 'name'),
      new TableColumn('Hold', 'hold', 'hold'),
      new TableColumn('Activity', 'activity', 'activity'),
      new TableColumn('Board Representatives', 'convertedBoardRepresentatives', 'board'),
    ];
  }
}
