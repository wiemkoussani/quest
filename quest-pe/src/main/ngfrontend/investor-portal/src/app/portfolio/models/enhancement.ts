export class Enhancement {
  id: number;
  enhancement: string;
  year: number;
  description: string;
  completionDate: Date;

  constructor() {}

  convert(data: any) {
    this.id = data.id;
    if (data.type != null) {
      this.enhancement = data.type.value;
    }
    this.year = data.year;
    this.description = data.description;
  }
}
