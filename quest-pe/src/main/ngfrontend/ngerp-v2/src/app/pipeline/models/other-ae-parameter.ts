import { OtherParameter } from 'src/app/parameters/models/other-parameter';
import { AfricInvestEntityDto } from 'models-lib';

export class OtherAeParameter {
  id: number;
  creationDate: Date;
  value: string = '';
  relatedEntity: AfricInvestEntityDto;
  otherParameter: OtherParameter;
  section: string;

  constructor() {}
}
