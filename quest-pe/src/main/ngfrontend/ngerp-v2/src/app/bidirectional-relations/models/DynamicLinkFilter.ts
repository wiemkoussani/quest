import { isNil } from 'lodash';

export class DynamicLinkFilter {
  entityTypes: string[] = [];
  relationTypes: string[] = [];
  entityNames: string[] = [];
  constructor(filter?: any) {
    if (!isNil(filter)) {
      filter?.entityTypes.map((type) => this.entityTypes.push(type.value));
      filter?.relationTypes.map((type) => this.relationTypes.push(type.value));
      filter?.relatedEntity.map((type) => this.entityNames.push(type.value));
    }
  }
}
