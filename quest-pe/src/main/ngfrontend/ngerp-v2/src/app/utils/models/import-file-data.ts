import { MetricFilter } from '../../deliverables/models/metric-filter';

export class ImportFileData {
  type: string;
  isDynamic: boolean;
  category: string;
  companyId: number;
  filter: MetricFilter;
  shareHoldingData: string;
  relatedId: number;
  importName: string;

  constructor(type: string, isDynamic: boolean, importName: string) {
    this.type = type;
    this.isDynamic = isDynamic;
    this.importName = importName;
  }
}
