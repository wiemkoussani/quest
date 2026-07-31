import { Company } from './company';
import { Row } from './row';

export class Aggregation {
  groupName: string;
  companies: Row[];
  vAggregation: Row;
}
