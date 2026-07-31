import { isNil } from 'lodash';
import { Parameter } from '../../utils/models/parameter';

export class ScenarioPeriod {
  scenario: Parameter;
  periodOrDate: string;
  periodType: string = null;
  exactDate: Date;
  value: string;
  year: number;
  identifier: string;
  yearType: string;

  constructor() {}

  public initializeEntryOrExit(identifier: string) {
    this.identifier = identifier;
    this.exactDate = null;
    this.value = null;
    this.periodType = null;
    this.year = null;
  }

  public initializeDatePeriod() {
    this.value = null;
    this.periodType = null;
    this.year = null;
  }
  convertTitleCaseToEnum(period: ScenarioPeriod) {
    this.periodOrDate = isNil(period.periodOrDate)
      ? null
      : period.periodOrDate.replace(' ', '_').toUpperCase();
    this.scenario = period.scenario;
    this.periodType = isNil(period.periodType) ? null : period.periodType.replace(' ', '_').toUpperCase();
    this.yearType = isNil(period.yearType) ? null : period.yearType.replace(' ', '_').toUpperCase();
    this.value = period.value;
    this.year = period.year;
    this.exactDate = period.exactDate;
    this.identifier = period.identifier;
  }
}
