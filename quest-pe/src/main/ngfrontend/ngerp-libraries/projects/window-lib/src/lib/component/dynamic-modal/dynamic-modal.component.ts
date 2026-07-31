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
import { WindowConfig } from '../windowConfig';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-dynamic-modal',
  templateUrl: './dynamic-modal.component.html',
  styleUrls: ['./dynamic-modal.component.css'],
})
export class DynamicModalComponent implements OnInit {
  @ViewChild('vc', { read: ViewContainerRef, static: true }) vc: ViewContainerRef;
  @ViewChild('dialog', { static: true }) dialog: Dialog;

  display = true;
  @Input() config: WindowConfig;
  @Input() component: any;
  @Input() data: any;
  private modalComponentRef: ComponentRef<{}>;
  private sendCredentials: boolean = false;
  private disableBtn: boolean = false;
  acceptEventEmitter: EventEmitter<any> = new EventEmitter();
  closedEventEmitter: EventEmitter<any> = new EventEmitter();

  constructor(private cfr: ComponentFactoryResolver) {}

  ngOnInit() {
    const factory = this.cfr.resolveComponentFactory(this.component);
    this.modalComponentRef = this.vc.createComponent(factory);
    const instance: Window = <Window>this.modalComponentRef.instance;
    instance.data = this.data;
    // instance.closeEvent.subscribe(this.close.bind(this));
    // instance.dataChangeEvent.subscribe(this.dataChange.bind(this));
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

  private getValue(value: any, defaultValue: any): any {
    if (value === undefined) {
      return defaultValue;
    }
    return value;
  }

  private acceptButtonHandler() {
    this.acceptEventEmitter.emit();
  }

  // dataChange() {
  //   this.onDataChange.emit(this.data);
  // }

  // close(cancel: boolean) {
  //   if (!cancel) {
  //     this.onClose.emit(this.data);
  //   }
  //   this.display = false;
  // }

  // onHideHandler() {
  //   (<Window>this.modalComponentRef.instance).closeHandler();
  //   this.defaultClose.emit();
  // }
}
