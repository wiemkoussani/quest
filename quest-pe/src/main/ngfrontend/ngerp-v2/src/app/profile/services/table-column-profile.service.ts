import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TableColumn } from 'models-lib';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

export class TableColumnProfileService {
  constructor() {}
  public static getUserTableColumns() {
    return [
      new TableColumn('TABLE.NAME', 'name', 'name'),
      new TableColumn('Description', 'description', 'description'),
      new TableColumn('TABLE.ROLES', 'roles', 'roles'),
    ];
  }
  public static getCompanyTableColumns(featureToggleService: FeatureToggleService) {
    return [
      new TableColumn('TABLE.NAME', 'name', 'name'),
      new TableColumn('TABLE.COUNTRY', 'countries', 'countries'),
      new TableColumn('TABLE.OFFICE_IN_CHARGE', 'office', 'office'),
      new TableColumn(
        'TABLE.SECTORS',
        'sectors',
        'sectors',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        featureToggleService.isApplicable('SECTORS_MODE.PRIMARY_SECONDARY_SECTOR'),
      ),
      new TableColumn(
        'TABLE.SECTORS',
        'sector',
        'sector',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        featureToggleService.isApplicable('SECTORS_MODE.GICS_SECTOR'),
      ),
      new TableColumn(
        'TABLE.FUNDS',
        'funds',
        'funds',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        !featureToggleService.isVisible('USER_MANAGER.FUNDS'),
      ),
      new TableColumn('Description', 'description', 'description'),
    ];
  }
}
