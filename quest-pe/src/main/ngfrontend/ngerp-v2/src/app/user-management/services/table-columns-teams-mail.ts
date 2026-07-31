import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

export class TableColumnsTeamsMailsService {
  public static getTableColumnsTeamsMails() {
    return [
      new TableColumn('TABLE.NAME', 'name', 'name'),
      new TableColumn('Email', 'email', 'email'),
      new TableColumn('Description', 'description', 'description'),
    ];
  }
}
