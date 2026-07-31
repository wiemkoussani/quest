import { GroupIndustry } from './group-industry';
import { Industry } from './industry';
import { Sector } from './sector';

export class GICS {
  id: number;

  name: string;

  industry: Industry;

  groupIndustry: GroupIndustry;

  sector: Sector;
}
