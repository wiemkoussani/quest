import { CompanyStatusEnum } from '../esg/company-status-enum.enum';
import { isUndefined } from 'lodash';

export class Status {
  id: number;
  label: string = '';
  rank: number;
  originalStatus: Status;
  color: string;
  relatedConcreteStatus: CompanyStatusEnum;
  deletable: boolean = true;
  constructor();
  constructor(label: string);
  constructor(label: string, rank: number);
  constructor(label?: string, rank?: number, color?: string) {
    this.id = null;
    this.originalStatus = null;
    if (!isUndefined(label)) {
      this.label = label;
    }
    if (!isUndefined(rank)) {
      this.rank = rank;
    }
    if (!isUndefined(color)) {
      this.color = color;
    }
  }
}
