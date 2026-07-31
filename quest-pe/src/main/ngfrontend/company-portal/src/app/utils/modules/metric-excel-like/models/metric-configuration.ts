import { Template } from './template';

export class MetricConfiguration {
  id: number;
  nbOfColumns: number;
  sort: any;
  templates: Template[];
  adaptable: any;
  category: string;

  constructor() {
    this.sort = true;
    this.adaptable = true;
    this.templates = [];
    this.nbOfColumns = 10;
  }
}
