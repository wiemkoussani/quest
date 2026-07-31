export class Document {
  id: number;
  name: string;
  belongsTo: any;
  type: string;
  date: number;
  checked: boolean;

  constructor() {}

  convertToDocument(data) {
    if (data != null && data != undefined) {
      this.id = data.id;
      this.name = data.name;
      this.belongsTo = data.africInvestEntityDto;
      this.type = data.category != null ? data.category.name : '';
      this.date = data.year;
    }
  }
}
