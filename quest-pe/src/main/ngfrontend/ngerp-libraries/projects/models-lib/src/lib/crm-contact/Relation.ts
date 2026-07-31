import { Parameter } from '../utils/parameter';
import { AfricinvestEntity } from '../utils/africinvest-entity';

export class Relation {
  id: number;
  role: Parameter;
  name: AfricinvestEntity;
  description: Text;

  constructor() {}
}
