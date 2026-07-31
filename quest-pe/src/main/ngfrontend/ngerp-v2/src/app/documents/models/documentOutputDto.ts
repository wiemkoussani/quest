export class DocumentOutputDto {
  id: number;
  name: string;
  fund: string;
  type: string;
  date: number;
  checked: boolean;

  constructor() {}

  convertToDocument(data) {
    this.id = data.id;
    this.name = data.name;
    this.fund = data.africInvestEntityDto ? data.africInvestEntityDto.name : '';
    this.type = data.category ? data.category.name : null;
    this.date = data.year;
  }
}
