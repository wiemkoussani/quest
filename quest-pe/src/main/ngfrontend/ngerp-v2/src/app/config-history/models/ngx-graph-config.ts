import { Edge, Node } from '@swimlane/ngx-graph';

export class NgxGraphConfig {
  nodes: Array<Node>;
  links: Array<Edge>;
  layout: string;
  constructor() {
    this.nodes = [];
    this.links = [];
    this.layout = 'dagre';
  }
}
