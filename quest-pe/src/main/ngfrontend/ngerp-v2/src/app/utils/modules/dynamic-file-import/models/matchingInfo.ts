export class MatchingInfo {
  fileId: number;
  templateId: number;
  type: string;
  selectedSheets: string[];
  selectedFileColumns: string[];
  selectedTemplateColumns: string[];

  constructor(
    fileId: number,
    templateId: number,
    type: string,
    selectedSheets: string[],
    selectedFileColumns: string[],
    selectedTemplateColumns: string[],
  ) {
    this.fileId = fileId;
    this.templateId = templateId;
    this.type = type;
    this.selectedSheets = selectedSheets;
    this.selectedFileColumns = selectedFileColumns;
    this.selectedTemplateColumns = selectedTemplateColumns;
  }
}
