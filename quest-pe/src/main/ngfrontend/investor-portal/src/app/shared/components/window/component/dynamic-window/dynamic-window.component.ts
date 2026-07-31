import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  Input,
  EventEmitter,
  ComponentRef,
  ComponentFactoryResolver,
  TemplateRef,
  ElementRef,
} from '@angular/core';
import { Window } from '../window';
import { Dialog } from 'primeng/dialog';

@Component({
  selector: 'app-dynamic-window',
  templateUrl: './dynamic-window.component.html',
  styleUrls: ['./dynamic-window.component.css'],
})
export class DynamicWindowComponent implements OnInit {
  @ViewChild('vc', { read: ViewContainerRef, static: true }) vc: ViewContainerRef;
  @ViewChild('dialog', { static: true }) dialog: Dialog;

  display: boolean;
  modal: boolean;
  width: number;
  height: number;
  resizable: boolean;
  maximizable: boolean;
  @Input() title: string;
  @Input() positionTop: number;
  @Input() positionLeft: number;
  @Input() component: any;
  @Input() data: any;
  endDrag: EventEmitter<any> = new EventEmitter();
  startDrag: EventEmitter<any> = new EventEmitter();
  onClose: EventEmitter<any> = new EventEmitter();
  defaultClose: EventEmitter<any> = new EventEmitter();
  onDataChange: EventEmitter<any> = new EventEmitter();
  onMinimize: EventEmitter<any> = new EventEmitter();
  private windowComponentRef: ComponentRef<{}>;

  constructor(private cfr: ComponentFactoryResolver) {}

  ngOnInit() {
    this.windowComponentRef = this.vc.createComponent(this.cfr.resolveComponentFactory(this.component));
    const instance: Window = <Window>this.windowComponentRef.instance;

    const options = instance.windowParameters();
    // this.title = this.getValue(options.title, this.title);
    // this.modal = this.getValue(options.modal, false);
    this.width = options.width;
    this.height = options.height;
    // this.resizable = this.getValue(options.resizable, true);
    // this.maximizable = this.getValue(options.maximizable, true);

    this.modal = false;
    //this.width=500;

    this.resizable = true;
    this.maximizable = true;
    this.display = true;
    instance.data = this.data;
    if (instance.dataChangeEvent) {
      instance.dataChangeEvent.subscribe((res) => {
        this.dataChange(res);
      });
    }
    // instance.closeEvent.subscribe(this.close.bind(this));
    //  instance.dataChangeEvent.subscribe(this.dataChange.bind(this));
    // if (options.closeHandler) {
    //   this.onClose.subscribe(options.closeHandler);
    // }
    // if (options.dataChangeHandler) {
    //   this.onDataChange.subscribe(options.dataChangeHandler);
    // }
    // if (options.defaultClose) {
    //   this.defaultClose.subscribe(options.defaultClose);
    // }
  }

  getWindow(): Window {
    return <Window>this.windowComponentRef.instance;
  }

  private getValue(value: any, defaultValue: any): any {
    if (value === undefined) {
      return defaultValue;
    }
    return value;
  }

  dataChange(data) {
    this.onDataChange.emit(data);
  }

  close(cancel: boolean) {
    if (!cancel) {
      this.onClose.emit(this.data);
    }
    this.display = false;
  }

  onHideHandler() {
    this.defaultClose.emit();
  }

  dragStart(event) {
    if (!event.ctrlKey) {
      if (event.srcElement.nodeName == 'P-DIALOG') event.preventDefault();
    } else {
      this.startDrag.emit();
    }
  }

  dragEnd() {
    this.dialog.dragging = false;
    this.endDrag.emit();
  }

  minimizeWindow() {
    this.onMinimize.emit();
  }
}
