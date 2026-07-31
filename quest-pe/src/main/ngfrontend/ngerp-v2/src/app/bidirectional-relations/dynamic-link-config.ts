import { Injectable } from '@angular/core';
import { TableColumn } from '../utils/models/table-column';

@Injectable({
  providedIn: 'root',
})
export class DynamicLinkConfig {
  public static getDynamicLinkTableColumns() {
    return [
      new TableColumn('Entity', 'entity.name', 'entityName', null, null, '', '', false, false),
      new TableColumn('Entity Type', 'entity.type', 'entityType', null, null, '', '', false, false),
      new TableColumn('Relation Type', 'linkType', 'linkType', null, null, '', '', false, false),
      new TableColumn('Description', 'description', 'description', null, null, '', '', false, false),
    ];
  }
}
