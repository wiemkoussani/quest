import { SelectItem } from 'primeng/api';
import { Document } from 'models-lib';

export class DocumentHistoryParameters {
  filteredDocuments: Document[];
  documentsDates: SelectItem[] = [];
  selectedDate: number;
  allDates: number[];
  maxDate: number;
  filterOn: boolean;

  constructor() {
    this.filteredDocuments = [];
    this.allDates = [];
  }
}
