import { ElementRef, EventEmitter } from '@angular/core';

export interface Modal {
  data: any;
  elementRef: ElementRef;
  close: EventEmitter<any>;
}
