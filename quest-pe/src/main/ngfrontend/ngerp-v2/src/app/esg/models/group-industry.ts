import { GICS } from './gics';
import { Industry } from './industry';

export class GroupIndustry extends GICS {
  active: boolean;

  industries: Array<Industry>;
}
