import value from '*.json';

export class DelegationParameter {
  id: number;
  value: string;
  name: string;
  active: boolean;
  latitude: number = 0;
  longitude: number = 0;
  sortRank: number;
  regionalDevelopmentArea: boolean = false;
  group1: boolean;
  group2: boolean;
  nogroup: boolean;

  constructor(value?: string, name?: string, active?: boolean, sortRank?: number, group1?: boolean, group2?: boolean) {
    if (
      value !== undefined &&
      name !== undefined &&
      active !== undefined &&
      sortRank !== undefined &&
      group1 !== undefined &&
      group2 !== undefined
    ) {
      this.value = value;
      this.name = name;
      this.active = active;
      this.sortRank = sortRank;
      this.group1 = group1;
      this.group2 = group2;
    }
  }
}
