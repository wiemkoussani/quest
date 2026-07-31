import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from '../utils/models/table-column';
import { WindowConfig } from 'window-lib';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const missionReportPDF: WindowConfig = {
  width: 500,
};

export const MISSION_PDF_DIALOG_CONFIG: WindowConfig = {
  width: 500,
};

export class TableConfig {
  public static label_list = 'MISSION.LIST.TABLE.LABEL';
  public static startDate_list = 'MISSION.LIST.TABLE.START_DATE';
  public static endDate_list = 'MISSION.LIST.TABLE.END_DATE';
  public static departure_list = 'MISSION.LIST.TABLE.DEPARTURE';
  public static destination_list = 'MISSION.LIST.TABLE.DESTINATION';
  public static placesToVisit_list = 'MISSION.LIST.TABLE.PLACES_TO_VISIT';
  public static description_list = 'MISSION.LIST.TABLE.DESCRIPTION';
  public static validator_list = 'MISSION.LIST.TABLE.VALIDATOR';

  public static getMissionTableColumns(toggle: FeatureToggleService): TableColumn[] {
    let tableColumns = [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn(
        this.label_list,
        'label',
        'label',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.label_list),
      ),
      new TableColumn(
        this.startDate_list,
        'startDate',
        'startDate',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.startDate_list),
      ),
      new TableColumn(
        this.endDate_list,
        'endDate',
        'endDate',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.endDate_list),
      ),
      new TableColumn(
        this.departure_list,
        'departure',
        'departure',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.departure_list),
      ),
      new TableColumn(
        this.destination_list,
        'destination',
        'destination',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.destination_list),
      ),
      new TableColumn(
        this.placesToVisit_list,
        'placesToVisit',
        'placesToVisit',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.placesToVisit_list),
      ),
      new TableColumn(
        this.description_list,
        'description',
        'description',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.description_list),
      ),
      new TableColumn(
        this.validator_list,
        'validator',
        'validator',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.validator_list),
      ),
    ];
    return [...tableColumns];
  }
  public static label = 'MISSION.TABLE.LABEL';
  public static startDate = 'MISSION.TABLE.START_DATE';
  public static endDate = 'MISSION.TABLE.END_DATE';
  public static departure = 'MISSION.TABLE.DEPARTURE';
  public static destination = 'MISSION.TABLE.DESTINATION';
  public static placesToVisit = 'MISSION.TABLE.PLACES_TO_VISIT';
  public static description = 'MISSION.TABLE.DESCRIPTION';
  public static status = 'MISSION.TABLE.STATUS';
  public static validator = 'MISSION.TABLE.VALIDATOR';

  public static getMissionRequestTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn(
        this.label,
        'label',
        'label',
        'label',
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.label),
      ),
      new TableColumn(
        this.startDate,
        'startDate',
        'startDate',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.startDate),
      ),
      new TableColumn(
        this.endDate,
        'endDate',
        'endDate',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.endDate),
      ),
      new TableColumn(
        this.departure,
        'departure',
        'departure',
        'departure.name',
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.departure),
      ),
      new TableColumn(
        this.destination,
        'destination',
        'destination',
        'destination.name',
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.destination),
      ),
      new TableColumn(
        this.placesToVisit,
        'placesToVisit',
        'placesToVisit',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.placesToVisit),
      ),
      new TableColumn(
        this.description,
        'description',
        'description',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.description),
      ),
      new TableColumn(
        this.status,
        'status',
        'status',
        null,
        null,
        null,
        '',
        false,
        true,
        true,
        false,
        '',
        toggle.isVisible(this.status),
      ),
      new TableColumn(
        this.validator,
        'validator',
        'validator',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.validator),
      ),
    ];
  }

  public static getExpenseTableColumns = (translate: TranslateService): TableColumn[] => {
    var translateData: any;
    translate.get('TABLE').subscribe((data: any) => {
      translateData = data;
      //console.log(translateData);
    });

    let tableColumns = [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn(translateData.LABEL, 'label', 'label'),
      new TableColumn(translateData.DATE, 'date', 'date'),
      new TableColumn(translateData.CATEGORY, 'category', 'category'),
      new TableColumn(translateData.COST, 'cost', 'cost'),
      new TableColumn(translateData.CURRENCY, 'currency', 'currency'),
      new TableColumn(translateData.BILL, 'bill', 'bill'),
      new TableColumn(translateData.STATUS, 'status', 'status'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('label', 'label');
    fieldMapping.set('startDate', 'startDate');
    fieldMapping.set('endDate', 'endDate');
    fieldMapping.set('departure', 'departure');
    fieldMapping.set('destination', 'destination');
    fieldMapping.set('placesToVisit', 'placesToVisit');
    fieldMapping.set('description', 'description');
    fieldMapping.set('status', 'status');
    fieldMapping.set('validator', 'validator');

    return fieldMapping;
  }

  public static getFieldExpenseMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('label', 'label');
    fieldMapping.set('date', 'date');
    fieldMapping.set('category', 'category');
    fieldMapping.set('cost', 'cost');
    fieldMapping.set('currency', 'currency');
    fieldMapping.set('bill', 'bill');
    fieldMapping.set('status', 'status');

    return fieldMapping;
  }

  public static getMissionFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('label', 'label');
    fieldMapping.set('startDate', 'startDate');
    fieldMapping.set('endDate', 'endDate');
    fieldMapping.set('departure', 'departure');
    fieldMapping.set('destination', 'destination');
    fieldMapping.set('placesToVisit', 'placesToVisit');
    fieldMapping.set('description', 'description');
    fieldMapping.set('validator', 'validator');

    return fieldMapping;
  }

  public static getTransportReservationTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn('departurePoint', 'departurePoint', 'departurePoint'),
      new TableColumn('arrivalPoint', 'arrivalPoint', 'arrivalPoint'),
      new TableColumn('departureDate', 'departureDate', 'departureDate'),
      new TableColumn('type', 'type', 'type'),
      new TableColumn('timePreference', 'timePreference', 'timePreference'),
      new TableColumn('classPreference', 'classPreference', 'classPreference'),
      new TableColumn('budget', 'budget', 'budget'),
      new TableColumn('currency', 'currency', 'currency'),
    ];
    return [...tableColumns];
  };
  public static getOtherReservationTableColumns = (): TableColumn[] => {
    let tableColumns = [
      new TableColumn('', '', '', null, null, null, 'tab-col-btn', false, false),
      new TableColumn('Place', 'Place', 'Place'),
      new TableColumn('startDate', 'startDate', 'startDate'),
      new TableColumn('endDate', 'endDate', 'endDate'),
      new TableColumn('type', 'type', 'type'),
      new TableColumn('budget', 'budget', 'budget'),
      new TableColumn('currency', 'currency', 'currency'),
    ];
    return [...tableColumns];
  };

  public static getFieldTransportReservationMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('departurePoint', 'departurePoint');
    fieldMapping.set('arrivalPoint', 'arrivalPoint');
    fieldMapping.set('departureDate', 'departureDate');
    fieldMapping.set('type', 'type');
    fieldMapping.set('timePreference', 'timePreference');
    fieldMapping.set('classPreference', 'classPreference');
    fieldMapping.set('budget', 'budget');
    fieldMapping.set('currency', 'currency');

    return fieldMapping;
  }

  public static getFieldOtherReservationMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('Place', 'Place');
    fieldMapping.set('startDate', 'startDate');
    fieldMapping.set('endDate', 'endDate');
    fieldMapping.set('type', 'type');
    fieldMapping.set('budget', 'budget');
    fieldMapping.set('currency', 'currency');

    return fieldMapping;
  }
}
