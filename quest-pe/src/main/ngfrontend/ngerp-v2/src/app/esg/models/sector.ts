import { GICS } from './gics';
import { GroupIndustry } from './group-industry';

export class Sector extends GICS {
  active: boolean;

  groupIdustries: Array<GroupIndustry>;
}
