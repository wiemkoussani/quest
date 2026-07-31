import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from '../utils/models/table-column';
import { Investor } from './models/investor';

export class InvestorTableConfig {
  public static getUsersTableColumns = (translateService: TranslateService): TableColumn[] => {
    let translateData;
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });

    let tableColumns = [
      new TableColumn('Image', 'imageDto', 'img', null, null, null, 'tab-col-img', false, false),
      new TableColumn(translateData.NAME, 'fullName', 'name', null, null, null, '', false, false),
      new TableColumn('Email', 'email', 'email', null, null, null, '', false, false),
      new TableColumn('Investor', 'investors', 'investors', null, null, null, '', false, false),
      new TableColumn(translateData.USERNAME, 'login', 'login'),
      new TableColumn('Created on', 'creationDate', 'createdOn'),
      new TableColumn('Last activity', 'lastLoginDate', 'lastLoginDate'),
      new TableColumn('Account Status', 'accountStatus', 'accountStatus'),
      new TableColumn('Password Status', 'passwordStatus', 'passwordStatus'),
      new TableColumn(translateData.ENABLED, '', 'enabled', null, null, null, 'enabled-user-col', false, false),
    ];
    // tableColumns[0].invisible = true
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('imageDto', 'img');
    fieldMapping.set('investors', 'investors');
    fieldMapping.set('fullName', 'name');
    fieldMapping.set('login', 'login');
    fieldMapping.set('email', 'email');
    fieldMapping.set('creationDate', 'creationDate');
    fieldMapping.set('lastLoginDate', 'lastLoginDate');
    fieldMapping.set('accountStatus', 'accountStatus'), fieldMapping.set('passwordStatus', 'passwordStatus');
    return fieldMapping;
  }

  public static converter = (entry): Investor => {
    let convertedInvestor: Investor = new Investor();
    convertedInvestor = convertedInvestor.convertInvestor(entry);
    return convertedInvestor;
  };
}
