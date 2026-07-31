import { Directive, ElementRef, HostListener, Input, TemplateRef, ViewContainerRef } from '@angular/core';

import { TableColumn } from 'models-lib';

@Directive({
  selector: '[tHeader]',
})
export class TableHeaderDirective {
  elem: any;
  @Input() set tHeader(tableColumnsAsInput: TableColumn[]) {
    this.elem = tableColumnsAsInput;
  }

  constructor(private ele: ElementRef) {
    console.log(ele);
  }
  @HostListener('click') onMouseEnter() {
    console.log(this.elem);
    console.log(this.ele.nativeElement);
  }
}
