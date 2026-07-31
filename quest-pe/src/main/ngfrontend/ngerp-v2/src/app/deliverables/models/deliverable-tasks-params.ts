import { Company } from '../../profile/models/company';
import { UserProfile } from '../../profile/models/user';
export class DeliverableTasksParameters {
  categories: TemplateCategory[];
  companyProfiles: Company[];
  templates: any[];
  userProfiles: UserProfile[];
  periods: string[];

  constructor() {
    this.categories = [];
    this.companyProfiles = [];
    this.templates = [];
    this.userProfiles = [];
    this.periods = [];
  }
}
interface TemplateCategory {
  id: number;
  sortRank: number;
  value: string;
  active: boolean;
}
