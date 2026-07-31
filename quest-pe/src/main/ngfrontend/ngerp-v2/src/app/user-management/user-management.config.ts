import { TranslateService } from '@ngx-translate/core';
import { WindowConfig, WindowUtil } from 'window-lib';
import { SelectItem } from 'primeng/api';
import { TableColumn } from '../utils/models/table-column';
import { UserManagement } from 'models-lib';

export const ROLE_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'ADD ROLE',
};

export const ADD_USER_CONFIG: WindowConfig = {
  width: 500,
  title: 'ADD USER',
};

export const EDIT_USER_CONFIG: WindowConfig = {
  width: 650,
  title: 'EDIT USER',
};

export const ADD_INVESTOR_PORTAL: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'ADD INVESTOR PORTAL MANAGEMENT',
};
export const ADD_OTHER_TEAM: WindowConfig = {
  width: 500,
  title: 'ADD TEAM',
};
export const OTHER_TEAM: WindowConfig = {
  width: 580,
  title: 'OTHER TEAM',
};

export const ROLE_TYPES: SelectItem[] = [
  { label: 'Static', value: 'STATIC' },
  { label: 'Dynamic', value: 'DYNAMIC' },
];

export const TEAM_OPTIONS: SelectItem[] = [
  { label: 'Deal', value: 'DEAL' },
  { label: 'Fund', value: 'FUND' },
];

export const USRE_LOG_CONFIG: WindowConfig = {
  width: 500,
  title: 'User Log',
};
export const USER_HISTORY_CONFIG: WindowConfig = {
  width: 1000,
};
export const MAIL_OBJECT_CONFIG: WindowConfig = {
  width: 1300,
};
export class TableConfig {
  public static getUsersTableColumns = (translateService: TranslateService): TableColumn[] => {
    let translateData;
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });

    let tableColumns = [
      new TableColumn('USERS.TABLE.PROFILE_PICTURE', 'imageDto', 'img', null, null, null, 'tab-col-img', false, false),
      new TableColumn(translateData.NAME, 'summary.name', 'name', null, null, null, '', true, false),
      new TableColumn(translateData.USERNAME, 'login', 'login', null, null),
      new TableColumn('Email', 'email', 'email', null, null, null, '', false, false),
      new TableColumn('Created on', 'creationDate', 'createdOn', null, null, null, '', true, false),
      new TableColumn('Last activity', 'lastLoginDate', 'lastLoginDate'),
      new TableColumn('Status', 'disabled', 'status', null, null, null, '', true, false),
      new TableColumn('Account Status', 'accountStatus', 'accountStatus'),
      new TableColumn('Password Status', 'passwordStatus', 'passwordStatus'),
      new TableColumn(translateData.UNLOCKED, '', 'enabled', null, null, null, 'enabled-user-col', false, false),
    ];
    // tableColumns[0].invisible = true
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('imageDto', 'img');
    fieldMapping.set('summary.name', 'name');
    fieldMapping.set('login', 'login');
    fieldMapping.set('email', 'email');
    fieldMapping.set('creationDate', 'creationDate');
    fieldMapping.set('lastLoginDate', 'lastLoginDate');
    fieldMapping.set('accountStatus', 'accountStatus');
    fieldMapping.set('passwordStatus', 'passwordStatus');
    return fieldMapping;
  }

  public static converter = (entry): UserManagement => {
    let convertedUser: UserManagement = new UserManagement();
    convertedUser = convertedUser.convertUserListDTO(entry);
    return convertedUser;
  };

  public static getMailsTableColumns(translateService: TranslateService) {
    let translateData;
    translateService.get('USER_MANAGER').subscribe((res) => {
      translateData = res;
    });
    let columns = [
      new TableColumn(translateData.MAIL_SUBJECT, 'mailSubject', 'mailSubject', null, null, null, '', false, false),
      new TableColumn(translateData.SENT_DATE, 'executionDate', 'sentDate', null, null, null, '', false, false),
      new TableColumn(translateData.STATUS, 'mailReporter.quartzSatatus', 'status', null, null, null, '', false, false),
      new TableColumn(
        translateData.SNET_NUMBER,
        'mailReporter.sentNumber',
        'sentNumber',
        null,
        null,
        null,
        '',
        false,
        false,
      ),
      new TableColumn(translateData.VIEWED, 'mailReporter.opened', 'viewed', null, null, null, '', false, false),
      new TableColumn(translateData.EMAIL_ADDRESS, 'mailObject.mailTo', 'email', null, null, null, '', false, false),
    ];
    return [...columns];
  }
}
