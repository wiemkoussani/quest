import {
  Component,
  ElementRef,
  EventEmitter,
  OnInit,
  OnChanges,
  SimpleChanges,
  DoCheck,
  Renderer2,
} from '@angular/core';
import { DynamicWindowComponent } from './dynamic-window/dynamic-window.component';

@Component({
  template: '',
})
export class Window {
  data: any;
  reference: DynamicWindowComponent;
  footerMessage: string;
  headerComponent: any;
  closeEvent: EventEmitter<any> = new EventEmitter();
  dataChangeEvent: EventEmitter<any> = new EventEmitter();
  sizeChangeEvent: EventEmitter<any> = new EventEmitter();
  closeHandler() {}
  resizeHandler() {}
  windowParameters(): any {
    return {};
  }
  closeWindow() {
    this.closeEvent.emit();
  }
}
