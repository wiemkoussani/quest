import { Status } from '../status/status';
import { OverviewFields } from './overview-fields';

export class OverviewFieldsStatusConfiguration {
  id: number;
  mandatory: boolean;
  displayed: boolean;
  status: Status;
  associatedField: OverviewFields;
  constructor() {
    this.mandatory = false;
    this.displayed = false;
  }
}
