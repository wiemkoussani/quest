import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export class TableConfig {
  public static readonly profilePicture = 'CONTACTS.TABLE.PROFILE_PICTURE';
  public static readonly firstName = 'CONTACTS.TABLE.FIRST_NAME';
  public static readonly lastName = 'CONTACTS.TABLE.LAST_NAME';
  public static readonly company = 'CONTACTS.TABLE.COMPANY';
  public static readonly type = 'CONTACTS.TABLE.TYPE';
  public static readonly job = 'CONTACTS.TABLE.JOB';
  public static readonly email = 'CONTACTS.TABLE.EMAIL';
  public static readonly phone = 'CONTACTS.TABLE.PHONE';
  public static readonly contactOwner = 'CONTACTS.TABLE.CONTACT_OWNER';

  public static getContactsTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn(
        this.profilePicture,
        'profilePicture',
        'img',
        null,
        null,
        '',
        'tab-col-img',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.profilePicture),
      ),
      new TableColumn(
        this.firstName,
        'firstName',
        'firstName',
        'firstName',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.firstName),
      ),
      new TableColumn(
        this.lastName,
        'lastName',
        'lastName',
        'lastName',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.lastName),
      ),
      new TableColumn(
        this.company,
        'employerShortcut.name',
        'company',
        'company',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.company),
      ),
      new TableColumn(
        this.type,
        'employerShortcut.subType',
        'type',
        'type',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.type),
      ),
      new TableColumn(
        this.job,
        'jobTitle',
        'jobTitleName',
        'jobTitleName',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.job),
      ),
      new TableColumn(
        this.email,
        'mainMail',
        'email',
        'email',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.email),
      ),
      new TableColumn(
        this.phone,
        'mainPhone',
        'phone',
        'phone',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.phone),
      ),
      new TableColumn(
        this.contactOwner,
        'contactOwnerShortcut.name',
        'contactOwner',
        'contactOwnerShortcut',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.contactOwner),
      ),
    ];
  }

  public static getContactsMailingTableColumns = (translate: TranslateService): TableColumn[] => {
    var translateData: any;
    translate.get('TABLE').subscribe((data: any) => {
      translateData = data;
    });

    let tableColumns = [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn(translateData.FIRST_NAME, 'firstName', 'firstName'),
      new TableColumn(translateData.LAST_NAME, 'lastName', 'lastName'),
      new TableColumn(translateData.EMAIL, 'mainMail', 'email', null, null, null, '', false, false),
      new TableColumn(translateData.COMPANY, 'employerShortcut.name', 'company'),
      new TableColumn(translateData.TYPE, 'employerShortcut.subType', 'type'),
      new TableColumn(translateData.JOB, 'jobTitle', 'jobTitle'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('profilePicture', 'img');
    fieldMapping.set('firstName', 'firstName');
    fieldMapping.set('lastName', 'lastName');
    fieldMapping.set('employerShortcut.name', 'company');
    fieldMapping.set('employerShortcut.subType', 'type');
    fieldMapping.set('jobTitle', 'jobTitle');
    fieldMapping.set('mainMail', 'email');
    fieldMapping.set('mainPhone', 'phone');
    fieldMapping.set('contactOwnerShortcut.name', 'contactOwnerShortcut');

    return fieldMapping;
  }

  public static getAddressesTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('Address', 'address', 'address'),
      new TableColumn('City', 'city', 'city'),
      new TableColumn('State/Province', 'state', 'state'),
      new TableColumn('Country', 'country', 'country'),
      new TableColumn('zip Code', 'zipCode', 'zipCode'),
      new TableColumn('Type', 'type', 'type'),
    ];

    return [...tableColumns];
  };

  public static getFieldAdressesMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('address', 'address');
    fieldMapping.set('city', 'city');
    fieldMapping.set('state', 'state');
    fieldMapping.set('country', 'country');
    fieldMapping.set('zipCode', 'zipCode');
    fieldMapping.set('type', 'type');

    return fieldMapping;
  }
}
