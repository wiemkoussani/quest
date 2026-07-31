import { SelectItem } from 'primeng/api';
import { Shareholder } from './shareholder';

export class ShareholderHistoryParameters {
  filteredShareholders: Shareholder[];
  shareholdersDates: SelectItem[] = [];
  selectedDate: number;
  allDates: number[];
  maxDate: number;
  filterOn: boolean;

  constructor() {
    this.filteredShareholders = [];
    this.allDates = [];
  }
}
