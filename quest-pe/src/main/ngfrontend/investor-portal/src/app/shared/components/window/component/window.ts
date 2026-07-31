import { ElementRef, EventEmitter } from '@angular/core';

export class Window {
  data: any;
  footerMessage: string;
  elementRef: ElementRef;
  closeEvent: EventEmitter<any> = new EventEmitter();
  dataChangeEvent: EventEmitter<any> = new EventEmitter();
  closeHandler() {}
  resizeHandler() {}
  windowParameters(): any {
    return {};
  }
}
