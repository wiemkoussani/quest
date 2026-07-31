import { TableColumn } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';

export class ReservationConfig {
  public static getMissionTransportReservationRequestsTableColumns = (
    translateService: TranslateService,
  ): TableColumn[] => {
    let transportReservationTranslateData;
    translateService.get('TRASPORT_RESERVATION').subscribe((res) => {
      transportReservationTranslateData = res;
    });
    return [
      new TableColumn(
        transportReservationTranslateData.DEPARTURE_POINT,
        'departurePoint',
        'departurePoint',
        null,
        null,
        '',
        '',
        false,
        false,
      ),
      new TableColumn(
        transportReservationTranslateData.ARRIVAL_POINT,
        'arrivalPoint',
        'arrivalPoint',
        null,
        null,
        '',
        '',
        false,
        false,
      ),
      new TableColumn(
        transportReservationTranslateData.DEPARTURE_DATE,
        'departureDate',
        'departureDate',
        null,
        null,
        '',
        '',
        false,
        false,
      ),
      new TableColumn(
        transportReservationTranslateData.TIME_PREFERENCE,
        'timePreference',
        'timePreference',
        null,
        null,
        '',
        '',
        false,
        false,
      ),
      new TableColumn(
        transportReservationTranslateData.CLASS_PREFERENCE,
        'classPreference',
        'classPreference',
        null,
        null,
        '',
        '',
        false,
        false,
      ),
      new TableColumn(transportReservationTranslateData.TYPE, 'type', 'type', null, null, '', '', false, false),
      new TableColumn(transportReservationTranslateData.BUDGET, 'budget', 'budget', null, null, '', '', false, false),
      new TableColumn(
        transportReservationTranslateData.CURRENCY,
        'currency',
        'currency',
        null,
        null,
        '',
        '',
        false,
        false,
      ),
      new TableColumn(transportReservationTranslateData.STATUS, 'status', 'status', null, null, '', '', false, false),
    ];
  };

  public static getTransportReservationFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    return fieldMapping;
  };

  public static getMissionOtherReservationRequestsTableColumns = (
    translateService: TranslateService,
  ): TableColumn[] => {
    let otherReservationTranslateData;
    translateService.get('OTHER_RESERVATION').subscribe((res) => {
      otherReservationTranslateData = res;
    });
    return [
      new TableColumn(otherReservationTranslateData.PLACE, 'place', 'place', null, null, '', '', false, false),
      new TableColumn(
        otherReservationTranslateData.START_DATE,
        'startDate',
        'startDate',
        null,
        null,
        '',
        '',
        false,
        false,
      ),
      new TableColumn(otherReservationTranslateData.END_DATE, 'endDate', 'endDate', null, null, '', '', false, false),
      new TableColumn(otherReservationTranslateData.TYPE, 'type', 'type', null, null, '', '', false, false),
      new TableColumn(otherReservationTranslateData.BUDGET, 'budget', 'budget', null, null, '', '', false, false),
      new TableColumn(otherReservationTranslateData.CURRENCY, 'currency', 'currency', null, null, '', '', false, false),
      new TableColumn(otherReservationTranslateData.STATUS, 'status', 'status', null, null, '', '', false, false),
    ];
  };

  public static getOtherReservationFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    return fieldMapping;
  };
}
