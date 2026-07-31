export class CommitteeMember {
  id: number;
  name: string;
  representing: string;
  percentage: string;
  from: Date;
  to: Date;

  constructor() {}

  convertToMember(data: any) {
    this.id = data.id;
    if (data.name != null) {
      this.name = data.name.name;
    }
    if (data.representing != null) {
      this.representing = data.representing.name;
    }
    this.from = data.startDate;
    this.to = data.endDate;
  }
}
