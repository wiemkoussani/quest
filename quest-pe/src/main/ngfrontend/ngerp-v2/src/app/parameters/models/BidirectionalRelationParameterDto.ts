import { Parameter } from 'models-lib';

export class BidirectionalRelationParameterDto extends Parameter {
  originalLink: string;
  reverseLink: string;

  constructor() {
    super();
    this.active = true;
  }
}
