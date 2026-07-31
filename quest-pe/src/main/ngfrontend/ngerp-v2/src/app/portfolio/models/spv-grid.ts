export class SpvGrid {
  id: number;
  shortName: string;
  active: boolean;
  dealsName: string[];
  dealsNameString: string = '';
  juridiction: any;
  directors: any[];
  directorsString: string = '';
  authorizedSignatories: any[];
  authorizedSignatoriesString: string = '';

  constructor() {
    this.directors = [];
    this.authorizedSignatories = [];
    this.dealsName = [];
  }

  convertToSpvGrid(spv: any) {
    if (spv.id != null) this.id = spv.id;
    if (spv.shortName != null) this.shortName = spv.shortName;
    this.active = spv.active;
    if (spv.juridiction != null) this.juridiction = spv.juridiction;
    if (spv.dealsName != null) {
      spv.dealsName.map((deal) => {
        this.dealsName.push(deal);
        this.dealsNameString += `${deal},`;
      });
    }
    if (spv.directors != null) {
      spv.directors.map((director) => {
        this.directors.push(director);
        this.directorsString += `${director.name},`;
      });
    }
    if (spv.authorizedSignatories != null) {
      spv.authorizedSignatories.map((auth) => {
        this.authorizedSignatories.push(auth);
        this.authorizedSignatoriesString += `${auth.name},`;
      });
    }
    return this;
  }
}
