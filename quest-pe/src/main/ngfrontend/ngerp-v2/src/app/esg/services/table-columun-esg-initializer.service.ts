import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TableColumn } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class TableColumnEsgInitializer {
  public static getIncidentTableColumns() {
    return [
      new TableColumn('DateTime of Incident', 'date', 'date'),
      new TableColumn('Type of Incident', 'type.value', 'type'),
      new TableColumn('severity of Incident', 'severity.value', 'severity'),
      new TableColumn('Involved of person', 'personEnvolved', 'personEnvolved'),
      new TableColumn('Nar.Cont person', 'contextualInfos', 'contextualInfos'),
      new TableColumn('Work/non-Work', 'workRelated', 'workRelated'),
      new TableColumn('Cause of Incident', 'cause', 'cause'),
      new TableColumn('Actions Taken ', 'actionsTaken', 'actionsTaken'),
    ];
  }
  public static getEnhancementTableColumns() {
    return [
      new TableColumn('Enhancement', 'type.value', 'type'),
      new TableColumn('Year', 'year', ''),
      new TableColumn('Description', 'description', 'description'),
    ];
  }
  public static getVisitHistoryTableColumns() {
    return [
      new TableColumn('Date', 'date', 'date'),
      new TableColumn('Vist/Questionnaire', 'visitQues', 'visitQues'),
      new TableColumn('Visit made By', 'madeBy.name', 'madeByName'),
      new TableColumn('Due Dil.Monit', 'dueDilMon', 'dueDilMon'),
    ];
  }
  public static getCertificationsTableColumns() {
    return [
      new TableColumn('Name', 'name', 'name'),
      new TableColumn('Year', 'year', 'year'),
      new TableColumn('future Year', 'futureYear', 'futureYear'),
    ];
  }
}
