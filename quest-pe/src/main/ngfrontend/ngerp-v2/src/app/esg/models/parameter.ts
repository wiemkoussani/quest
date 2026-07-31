export class Parameter {
  id: number;
  value: string;
  active: boolean;

  constructor(id: number, value: string, active: boolean) {
    this.id = id;
    this.value = value;
    this.active = active;
  }
}
