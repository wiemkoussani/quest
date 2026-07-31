export class Action {
  id: number;
  actionDate: Date;
  comment: Text;
  note: Text;
  owners: any[];
  progress: number;
  owner: string;

  constructor() {
    this.owners = [];
    this.owner = '';
  }

  public setOwners() {
    if (this.owners.length != 0) {
      this.owners.map((user) => {
        if (this.owners.indexOf(user) == 0) {
          this.owner += user.name;
        } else {
          this.owner += `,${user.name}`;
        }
      });
    }
  }
}
