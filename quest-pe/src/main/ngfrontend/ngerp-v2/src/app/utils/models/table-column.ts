import { noop } from 'rxjs';
import { PipeTransform } from '@angular/core';

export class TableColumn {
  header: string;
  fullHeader: string;
  field: string;
  template: string;
  sort: boolean = true;
  group: boolean = true;
  /**
   * invisible always to be set to false (true means invisible)
   * qtable: the value is handled by the table column modifier
   * stable: not supported (always to be set to false)
   */
  invisible: boolean = false;
  /**
   * toggledInvisible (true means invisible)
   * qtable: handles visibility for expendable column headers like portfolio table
   * stable: handles header visibility
   */
  toggledInvisible: boolean = false;
  styleClass?: string;
  footerIndicator?: string; //represents a property of a dto
  dtoField?: string = null;
  pipeTransformer?: PipeTransform = null;
  clientVisible: boolean = true; // to manage clients visibility based on quest config
  frozen:boolean=false; // applies pfrozencolumn


    constructor(
    header: string,
    field: string,
    template: string,
    dtoField?: string,
    pipeTransformer?: PipeTransform,
    fullHeader?: string,
    styleClass?: string,
    sort?: boolean,
    group?: boolean,
    invisible?: boolean,
    toggledInvisible?: boolean,
    footerIndicator?: string,
    clientVisible?: boolean,
    frozen?: boolean,
  ) {
    this.header = header;
    this.field = field;
    this.template = template;
    this.fullHeader = fullHeader;
    this.styleClass = styleClass;
    sort != null ? (this.sort = sort) : noop();
    group != null ? (this.group = group) : noop();
    toggledInvisible != null ? (this.toggledInvisible = toggledInvisible) : noop();
    this.invisible = invisible;
    this.footerIndicator = footerIndicator;
    this.dtoField = dtoField;
    this.pipeTransformer = pipeTransformer;
    clientVisible != null ? (this.clientVisible = clientVisible) : true;
    frozen != null ? this.frozen = frozen : false;
    }
}
