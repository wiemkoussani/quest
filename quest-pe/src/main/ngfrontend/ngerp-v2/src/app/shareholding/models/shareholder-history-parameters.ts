import { Shareholder } from 'src/app/shareholding/models/shareholder';
import { SelectItem } from 'primeng/api';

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
