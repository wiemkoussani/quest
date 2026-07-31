export class ImportTask {
  id: number;
  name: string;
  fileId: number;
  templateId: number;
  relatedId: number;
  relatedData: string;
  type: string;
  selectedSheets: string[];
  selectedFileColumns: string[];
  selectedTemplateColumns: string[];
  enabledEntities: { row: number; sheetName: string; enabled: boolean }[];
  creationDate: Date;

  constructor(
    id: number,
    name: string,
    fileId: number,
    templateId: number,
    relatedId: number,
    relatedData: string,
    type: string,
    selectedSheets: string[],
    selectedFileColumns: string[],
    selectedTemplateColumns: string[],
    enabledEntities: { row: number; sheetName: string; enabled: boolean }[],
    creationDate: Date,
  ) {
    this.id = id;
    this.name = name;
    this.fileId = fileId;
    this.templateId = templateId;
    this.relatedId = relatedId;
    this.relatedData = relatedData;
    this.type = type;
    this.selectedSheets = selectedSheets;
    this.selectedFileColumns = selectedFileColumns;
    this.selectedTemplateColumns = selectedTemplateColumns;
    this.enabledEntities = enabledEntities;
    this.creationDate = creationDate;
  }
}
