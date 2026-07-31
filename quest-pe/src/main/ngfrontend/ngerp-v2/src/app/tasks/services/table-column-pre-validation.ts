import { Injectable } from '@angular/core';
import { TableColumn } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class TableColumnPreValidation {
  public static getUserTableColumns() {
    return [
      new TableColumn('First Name', 'firstName', 'firstName'),
      new TableColumn('Last Name', 'lastName', 'lastName'),
      new TableColumn('Email', 'email', 'email'),
      new TableColumn('', 'validator', 'validatorButton'),
    ];
  }
  public static getCompanyTableColumns() {
    return [
      new TableColumn('Name', 'name', 'name'),
      new TableColumn('Short Name', 'shortName', 'shortName'),
      new TableColumn('Status', 'status', 'status'),
      new TableColumn('', 'validator', 'validatorButton'),
    ];
  }
}
