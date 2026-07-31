import { TranslateService } from '@ngx-translate/core';
import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { InvestorDTO } from './models/InvestorDTO';
import { InvestorVehicleDTO } from './models/investor-vehicle-dto';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const INVESTOR_DETAILS_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(70, 1000, 1950),
  title: '',
};

export const ADD_Relation_CONFIG: WindowConfig = {
  width: 300,
  title: 'Add Relation',
};

export const VEHICLE_CONFIG: WindowConfig = {
  width: 300,
  title: 'Add Vehicle',
};
export const BANK_ACCOUNT_CONFIG: WindowConfig = {
  width: 360,
  title: 'Add Bank Account',
};
export const ADD_INVESTOR_CONFIG: WindowConfig = {
  width: 600,
  title: 'New Investor',
};
export const INVESTOR_STATUS_PARAMS: any[] = [
  { displayName: 'Current Investor', value: 'CURRENT_INVESTOR' },
  { displayName: 'Prospective Investor', value: 'PROSPECTIVE_INVESTOR' },
];

export class TableConfig {
  public static SHORT_NAME = 'INVESTORS.TABLE.NAME';
  public static readonly CATEGORY = 'INVESTORS.TABLE.CATEGORY';
  public static readonly STATUS = 'INVESTORS.TABLE.STATUS';
  public static readonly ADDRESS = 'INVESTORS.TABLE.ADDRESS';
  public static readonly ABOUT = 'INVESTORS.TABLE.ABOUT';
  public static readonly COUNTRY = 'INVESTORS.TABLE.COUNTRY';

  public static getInvestorsTableColumns(toggleService: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.SHORT_NAME,
        'shortName',
        'shortName',
        'shortName',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggleService.isVisible(this.SHORT_NAME),
      ),
      new TableColumn(
        this.CATEGORY,
        'category.value',
        'category',
        'category.value',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggleService.isVisible(this.CATEGORY),
      ),
      new TableColumn(
        this.STATUS,
        'status',
        'status',
        'status',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggleService.isVisible(this.STATUS),
      ),
      new TableColumn(
        this.ADDRESS,
        'adress',
        'address',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggleService.isVisible(this.ADDRESS),
      ),
      new TableColumn(
        this.ABOUT,
        'about',
        'about',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggleService.isVisible(this.ABOUT),
      ),
      new TableColumn(
        this.COUNTRY,
        'countries.name',
        'countries',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggleService.isVisible(this.COUNTRY),
      ),
    ];
  }
  public static getInvestorVehiclesTableColumns = (translateService: TranslateService): TableColumn[] => {
    let vehicleTranslateData;
    translateService.get('VEHICLES').subscribe((data) => {
      vehicleTranslateData = data;
    });
    let contactTranslateData;
    translateService.get('CONTACTS').subscribe((data) => {
      contactTranslateData = data;
    });

    let investorVehiclesTableColumns: TableColumn[] = [
      new TableColumn(vehicleTranslateData.NAME, 'name', 'name', 'name', null),
      new TableColumn(vehicleTranslateData.TYPE, 'type.value', 'type', 'type.value', null),
      new TableColumn(
        vehicleTranslateData.PARENT_INVESTOR,
        'parentInvestor.name',
        'parentInvestor',
        'parentInvestor.name',
        null,
      ),
      new TableColumn(contactTranslateData.COUNTRY, 'countries.name', 'countries', null, null, null, '', false, false),
    ];
    return [...investorVehiclesTableColumns];
  };

  public static getInvestorFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('shortName', 'shortName');
    fieldMapping.set('category.value', 'category.value');
    fieldMapping.set('status', 'status');
    fieldMapping.set('adress', 'adress');
    fieldMapping.set('about', 'about');
    fieldMapping.set('countries.name', 'countries');

    return fieldMapping;
  };
  public static getVehicleFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('name', 'name');
    fieldMapping.set('type.value', 'type.value');
    fieldMapping.set('parentInvestor.name', 'parentInvestor.name');
    fieldMapping.set('adress', 'adress');
    fieldMapping.set('countries.name', 'countries');

    return fieldMapping;
  };

  public static investorConverter = (entry): InvestorDTO => {
    let investor: InvestorDTO = new InvestorDTO();
    investor.convertToInvestorDTO(entry);
    return investor;
  };

  public static vehicleConverter = (entry): InvestorVehicleDTO => {
    let investor: InvestorVehicleDTO = new InvestorVehicleDTO();
    investor.convertToInvestorVehicleDTO(entry);
    return investor;
  };
}
