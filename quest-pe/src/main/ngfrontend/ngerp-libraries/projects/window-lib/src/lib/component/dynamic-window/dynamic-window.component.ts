import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  Input,
  EventEmitter,
  ComponentRef,
  ComponentFactoryResolver,
  NgZone,
  AfterViewInit,
  ElementRef,
  OnDestroy,
  Renderer2,
  Inject,
  Injector,
  Optional,
} from '@angular/core';
import { Window } from '../window';
import { Dialog } from 'primeng/dialog';
import { WindowConfig } from '../windowConfig';
import { ModuleLoadServiceInterface } from '../../interface/module-load-service-interface';
import { isUndefined } from 'lodash';
import { Util } from '../util';
import { FullScreenUtilsService } from '../../service/full-screen-utils.service';
import { DynamicWindowHeaderComponent } from '../dynamic-window-header/dynamic-window-header.component';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-dynamic-window',
  templateUrl: './dynamic-window.component.html',
  styleUrls: ['./dynamic-window.component.css'],
})
export class DynamicWindowComponent implements OnInit, OnDestroy, AfterViewInit {
  @ViewChild('vc', { read: ViewContainerRef, static: true }) vc: ViewContainerRef;
  @ViewChild('dialog', { static: true }) dialog: Dialog;

  display: boolean;
  modal: boolean;
  hasElementInFullScreen: boolean = false;

  @Input() title: string;
  @Input() positionTop: number;
  @Input() positionLeft: number;
  @Input() component: any;
  @Input() data: any;
  @Input() config: WindowConfig;
  @Input() reference?: DynamicWindowComponent;

  @Input() width: string = '';

  @Input() isAutowired: boolean = false;
  @ViewChild('headerContainer', { read: ViewContainerRef, static: true }) headerContainer: ViewContainerRef;

  private dialogSizeChangeEventListeners = [];

  endDrag: EventEmitter<any> = new EventEmitter();
  startDrag: EventEmitter<any> = new EventEmitter();
  onClose: EventEmitter<any> = new EventEmitter();
  defaultClose: EventEmitter<any> = new EventEmitter();
  onDataChange: EventEmitter<any> = new EventEmitter();
  onMinimize: EventEmitter<any> = new EventEmitter();

  windowInstance: Window;

  componentRef: any;

  private windowComponentRef: ComponentRef<{}>;
  private documentResizeListener: any;
  private documentResizeEndListener: any;

  constructor(
    private cfr?: ComponentFactoryResolver,
    @Inject('ModuleLoadServiceInterface') protected lazyLoadService?: ModuleLoadServiceInterface,
    private zone?: NgZone,
    public renderer?: Renderer2,
    private elementRef?: ElementRef,
    private fullscreenService?: FullScreenUtilsService,
    private injector?: Injector,
    @Optional() @Inject('TranslateService') private translateService?: any,
  ) {}

  ngOnInit() {
    if (!isUndefined(this.lazyLoadService.getCfr())) {
      this.cfr = this.lazyLoadService.getCfr();
    }
    if (this.fullscreenService != null) {
      this.fullscreenService.isFullScreen.subscribe((fullscreen) => (this.hasElementInFullScreen = fullscreen));
    }
    this.windowComponentRef = this.vc.createComponent(this.cfr.resolveComponentFactory(this.component));
    const instance: Window = <Window>this.windowComponentRef.instance;
    this.windowInstance = <Window>this.windowComponentRef.instance;
    this.modal = false;
    this.display = true;
    instance.data = this.data;

    if (this.isAutowired && this.data != undefined) {
      let dataCopy = this.data;
      try {
        dataCopy = Util.copy(this.data);
      } catch (error) {
        console.warn('DynamicWindow: deep copy of window data failed, autowiring by reference', error);
      }
      Object.keys(dataCopy).forEach((key) => {
        instance[key] = dataCopy[key];
      });
    }

    if (this.reference !== null) {
      instance.reference = this.reference;
    }
    if (instance.closeEvent) {
      instance.closeEvent.subscribe(this.close.bind(this));
    }
    if (instance.dataChangeEvent) {
      instance.dataChangeEvent.subscribe((res) => {
        this.dataChange(res);
      });
    }
    this.createWindowHeader();
    this.bindDocumentResizeListeners();
    this.clearLocalStorage();
  }

  clearLocalStorage(): void {
    localStorage.removeItem('introCompleted');
  }

  bindDocumentResizeListeners() {
    this.documentResizeEndListener = this.onResizeEnd.bind(this);
    window.document.addEventListener('mouseup', this.documentResizeEndListener);
  }

  unbindDocumentResizeListeners() {
    if (this.documentResizeEndListener) {
      window.document.removeEventListener('mouseup', this.documentResizeEndListener);
      this.documentResizeEndListener = null;
    }
  }

  ngAfterViewInit(): void {
    this.injectWindowHeader();
    this.bindDialogSizeChangeEventListeners();
  }

  injectWindowHeader() {
    const dialogHeaderMaximizeElement = this.dialog.el.nativeElement.querySelector('.p-dialog-header');
    this.renderer.appendChild(dialogHeaderMaximizeElement, this.componentRef.location.nativeElement);
  }
  createWindowHeader() {
    const componentFactory = this.cfr.resolveComponentFactory(DynamicWindowHeaderComponent);
    this.componentRef = this.headerContainer.createComponent(componentFactory);
    this.componentRef.instance.config = this.config;
    this.componentRef.instance.component = this.windowInstance;

    if (this.translateService) {
      this.componentRef.instance.translateService = this.translateService;
    } else {
    }

    this.componentRef.instance.onMinimize.subscribe(() => {
      this.minimizeWindow();
    });
  }
  private bindDialogSizeChangeEventListeners() {
    this.zone.runOutsideAngular(() => {
      this.bindMaximizeAndMinimizeDialogEventListeners();
    });
  }

  private bindMaximizeAndMinimizeDialogEventListeners() {
    const dialogMaximizeMinimiseHtmlElement =
      this.dialog.el.nativeElement.getElementsByClassName('p-dialog-header-maximize')[0];
    const maximizeAndMinimiseMousedownListener = this.renderer.listen(
      dialogMaximizeMinimiseHtmlElement,
      'mouseup',
      () => this.windowInstance.sizeChangeEvent.emit(true),
    );
    this.dialogSizeChangeEventListeners.push(maximizeAndMinimiseMousedownListener);
  }

  onResizeEnd() {
    if (this.dialog.resizing && this.windowInstance.sizeChangeEvent) this.windowInstance.sizeChangeEvent.emit(true);
  }

  onDialogDisplay(event) {
    if (this.config.fullScreen) {
      this.dialog.maximize();
    }
  }

  getWindow(): Window {
    return <Window>this.windowComponentRef.instance;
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

  minimizeWindow() {
    this.onMinimize.emit();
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

  ngOnDestroy(): void {
    this.unbindDocumentResizeListeners();
  }
  updateTitle(newTitle: string) {
    if (this.config) {
      this.config.title = newTitle;
    }
  }
}
