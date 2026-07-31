export class EntitiesToSave {
  templateId: number;
  fileId: number;
  entities: { entity: any[]; row: number }[];
  enabledEntities: { row: number; sheetName: string; enabled: boolean }[];
  selectedSheets: string[];
  selectedColumns: string[];

  constructor(
    templateId: number,
    fileId: number,
    entities: { entity: any[]; row: number }[],
    enabledEntities: { row: number; sheetName: string; enabled: boolean }[],
    selectedSheets: string[],
    selectedColumns: string[],
  ) {
    this.templateId = templateId;
    this.fileId = fileId;
    this.entities = entities;
    this.enabledEntities = enabledEntities;
    this.selectedSheets = selectedSheets;
    this.selectedColumns = selectedColumns;
  }
}
