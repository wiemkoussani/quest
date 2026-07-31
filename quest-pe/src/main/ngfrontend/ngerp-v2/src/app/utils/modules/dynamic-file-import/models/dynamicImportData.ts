import { MetricFilter } from '../../../../deliverables/models/metric-filter';

export class DynamicImportData {
  taskId: number;
  taskName: string;
  fileId: number;
  templateId: number;
  type: string;
  matchingColumns: { selectedFileColumns: string[]; selectedTemplateColumns: string[] };
  selectedSheets: string[];
  enabledEntities: { row: number; sheetName: string; enabled: boolean }[];
  relatedData: string;
  relatedId: number;
  filter: MetricFilter;

  constructor(
    taskId: number,
    taskName: string,
    fileId: number,
    templateId: number,
    type: string,
    matchingColumns: { selectedFileColumns: string[]; selectedTemplateColumns: string[] },
    selectedSheets: string[],
    enabledEntities: { row: number; sheetName: string; enabled: boolean }[],
    relatedData: string,
    relatedId: number,
    filter: MetricFilter,
  ) {
    this.taskId = taskId;
    this.taskName = taskName;
    this.fileId = fileId;
    this.templateId = templateId;
    this.type = type;
    this.matchingColumns = matchingColumns;
    this.selectedSheets = selectedSheets;
    this.enabledEntities = enabledEntities;
    this.relatedData = relatedData;
    this.relatedId = relatedId;
    this.filter = filter;
  }
}
