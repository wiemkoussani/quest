export class DocumentSourceDto {
  moduleName: string;
  sectionName: string;
  constructor(moduleName: string, sectionName: string) {
    this.moduleName = moduleName;
    this.sectionName = sectionName;
  }
}
