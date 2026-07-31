export class SavedSearchViewContent {
  public name: string;
  public jsonToSave: any;
  constructor(name: string, jsonToSave: any) {
    this.name = name;
    this.jsonToSave = jsonToSave;
  }
}
