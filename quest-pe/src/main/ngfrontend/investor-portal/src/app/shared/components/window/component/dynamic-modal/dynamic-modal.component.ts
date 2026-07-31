import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  Input,
  EventEmitter,
  ComponentRef,
  ComponentFactoryResolver,
} from '@angular/core';
import { Dialog } from 'primeng/dialog';
import { Window } from '../window';

@Component({
  selector: 'app-dynamic-modal',
  templateUrl: './dynamic-modal.component.html',
  styleUrls: ['./dynamic-modal.component.css'],
})
export class DynamicModalComponent implements OnInit {
  @ViewChild('vc', { read: ViewContainerRef, static: true }) vc: ViewContainerRef;
  @ViewChild('dialog', { static: true }) dialog: Dialog;

  display = true;
  width: number;
  height: number;
  resizable: boolean;
  maximizable: boolean;
  @Input() title: string;
  @Input() component: any;
  @Input() data: any;

  onClose: EventEmitter<any> = new EventEmitter();
  defaultClose: EventEmitter<any> = new EventEmitter();
  onDataChange: EventEmitter<any> = new EventEmitter();

  private modalComponentRef: ComponentRef<{}>;

  constructor(private cfr: ComponentFactoryResolver) {}

  ngOnInit() {
    const factory = this.cfr.resolveComponentFactory(this.component);
    this.modalComponentRef = this.vc.createComponent(factory);
    const instance: Window = <Window>this.modalComponentRef.instance;
    const options = instance.windowParameters();
    this.title = this.getValue(options.title, this.title);
    this.width = options.width;
    this.height = options.height;
    this.resizable = this.getValue(options.resizable, true);
    this.maximizable = this.getValue(options.maximizable, true);
    instance.data = this.data;
    instance.closeEvent.subscribe(this.close.bind(this));
    instance.dataChangeEvent.subscribe(this.dataChange.bind(this));
    if (options.closeHandler) {
      this.onClose.subscribe(options.closeHandler);
    }
    if (options.dataChangeHandler) {
      this.onDataChange.subscribe(options.dataChangeHandler);
    }
    if (options.defaultClose) {
      this.defaultClose.subscribe(options.defaultClose);
    }
  }

  private getValue(value: any, defaultValue: any): any {
    if (value === undefined) {
      return defaultValue;
    }
    return value;
  }

  dataChange() {
    this.onDataChange.emit(this.data);
  }

  close(cancel: boolean) {
    if (!cancel) {
      this.onClose.emit(this.data);
    }
    this.display = false;
  }

  onHideHandler() {
    (<Window>this.modalComponentRef.instance).closeHandler();
    this.defaultClose.emit();
  }
}
