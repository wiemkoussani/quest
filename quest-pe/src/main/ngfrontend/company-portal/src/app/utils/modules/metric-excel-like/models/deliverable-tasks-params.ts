export class DeliverableTasksParameters {
  categories: TemplateCategory[];
  companyProfiles: any[];
  templates: any[];
  userProfiles: any[];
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
