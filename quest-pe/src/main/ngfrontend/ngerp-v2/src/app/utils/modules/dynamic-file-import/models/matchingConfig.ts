export class MatchingConfig {
  id: number;
  name: string;
  type: string;
  selectedSheets: string[];
  selectedFileColumns: string[];
  selectedTemplateColumns: string[];
  allFileSheetsAndColumns: string[];

  constructor(
    id: number,
    name: string,
    type: string,
    selectedSheets: string[],
    selectedFileColumns: string[],
    selectedTemplateColumns: string[],
    allFileSheetsAndColumns: string[],
  ) {
    this.id = id;
    this.name = name;
    this.type = type;
    this.selectedSheets = selectedSheets;
    this.selectedFileColumns = selectedFileColumns;
    this.selectedTemplateColumns = selectedTemplateColumns;
    this.allFileSheetsAndColumns = allFileSheetsAndColumns;
  }
}
