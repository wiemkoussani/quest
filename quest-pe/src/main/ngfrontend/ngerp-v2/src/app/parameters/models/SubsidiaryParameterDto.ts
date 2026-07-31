import { Parameter } from 'models-lib';

export class SubsidiaryParameterDto extends Parameter {

  subsidiaryLink: string;

  constructor() {
    super();
    this.active = true;
  }
}