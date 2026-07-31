import { isNil } from 'lodash';
import { noop } from 'rxjs';

export class TableColumn {
  header: string;
  fullHeader: string;
  field: string;
  template: string;
  sort: boolean = true;
  group: boolean = true;
  invisible: boolean = false;
  styleClass?: string;
  footerIndicator?: string; //represents a property of a dto

  constructor(
    header: string,
    field: string,
    template: string,
    fullHeader?: string,
    styleClass?: string,
    sort?: boolean,
    group?: boolean,
    invisible?: boolean,
    footerIndicator?: string,
  ) {
    this.header = header;
    this.field = field;
    this.template = template;
    this.fullHeader = fullHeader;
    this.styleClass = styleClass;
    !isNil(sort) ? (this.sort = sort) : noop();
    !isNil(group) ? (this.group = group) : noop();
    this.invisible = invisible;
    this.footerIndicator = footerIndicator;
  }
}
