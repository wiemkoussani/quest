import { ComponentFactoryResolver, EventEmitter, Inject, Injectable, ViewContainerRef } from '@angular/core';
import { Util } from '../component/util';
import { DynamicWindowComponent } from '../component/dynamic-window/dynamic-window.component';
import { DynamicModalComponent } from '../component/dynamic-modal/dynamic-modal.component';
import { WindowConfig } from '../component/windowConfig';
import { ModuleLoadServiceInterface } from '../interface/module-load-service-interface';

@Injectable({
  providedIn: 'root',
})
export class WindowService {
  desktops: any[];
  actualDesktop: number;
  draggedWindow: DynamicWindowComponent;
  minimizedWindows: DynamicWindowComponent[][];
  activeWindows: DynamicWindowComponent[][];
  instance: DynamicWindowComponent;
  done: boolean = false;

  private readonly init = { x: 80, y: 125 };
  private readonly initPos = 70;
  private x_pos = 120;
  private y_pos = 72;
  private viewContainerRef: ViewContainerRef;
  private readonly centerRate: number = 0.4;

  constructor(
    private _componentFactoryResolver: ComponentFactoryResolver,
    @Inject('ModuleLoadServiceInterface') protected moduleLoadService: ModuleLoadServiceInterface,
  ) {
    this.desktops = [
      { label: 'Desk 1', value: 0, x_pos: this.init.x, y_pos: this.init.y },
      { label: 'Desk 2', value: 1, x_pos: this.init.x, y_pos: this.init.y },
      { label: 'Desk 3', value: 2, x_pos: this.init.x, y_pos: this.init.y },
      /* { label: 'Desk 4', value: 3, x_pos: this.initPos, y_pos: this.initPos } */
    ];
    this.activeWindows = [];
    this.minimizedWindows = [];
    for (let i = 0; i < this.desktops.length; i++) {
      this.activeWindows.push([]);
      this.minimizedWindows.push([]);
    }
    this.actualDesktop = 0;
  }

  public setViewContainer(viewContainerRef: ViewContainerRef) {
    this.viewContainerRef = viewContainerRef;
  }

  public openWindowDeprecated(
    component,
    data = null,
    config: WindowConfig = null,
    handlers = null,
    positionConfig?: any,
  ): Promise<DynamicWindowComponent> {
    return this.moduleLoadService.loadModule(component).then(() => {
      const modalComponentFactory = this._componentFactoryResolver.resolveComponentFactory(DynamicWindowComponent);
      const modalComponentRef = this.viewContainerRef.createComponent(modalComponentFactory);
      const instance: DynamicWindowComponent = <DynamicWindowComponent>modalComponentRef.instance;
      instance.component = component;
      instance.reference = instance;
      instance.data = Util.copy(data);
      let defaultWindowConfig: WindowConfig = {
        maximizable: true,
        resizable: true,
        width: 1415,
      };

      let windowConfig = Util.extendAndOmitUndefined(defaultWindowConfig, config);
      instance.config = windowConfig;
      let scrollRateY = window.scrollY / window.innerHeight;
      let scrollRateX = window.scrollX / window.innerWidth;
      if (typeof positionConfig === 'undefined') {
        instance.positionTop =
          config.centered == true ? window.innerHeight * (this.centerRate + scrollRateY) : window.innerHeight * 0.1;
        instance.positionLeft =
          config.centered == true ? window.innerWidth * (this.centerRate + scrollRateX) : window.innerWidth * 0.1;
      } else {
        instance.positionTop =
          config.centered == true
            ? window.innerHeight * (this.centerRate + scrollRateY)
            : window.innerHeight * (positionConfig.positionTop + scrollRateY);
        instance.positionLeft =
          config.centered == true
            ? window.innerWidth * (this.centerRate + scrollRateX)
            : window.innerWidth * (positionConfig.positionLeft + scrollRateX);
      }
      this.updatePosition();
      this.activeWindows[this.actualDesktop].push(instance);

      instance.defaultClose.subscribe(() => {
        this.removeFromActiveWindow(instance);
        modalComponentRef.destroy();
      });
      instance.onClose.subscribe(() => {
        this.removeFromActiveWindow(instance);
        modalComponentRef.destroy();
      });

      if (handlers != null && handlers.dataChangeHandler) {
        instance.onDataChange.subscribe(handlers.dataChangeHandler);
      }

      instance.startDrag.subscribe(() => {
        this.draggedWindow = instance;
      });
      instance.endDrag.subscribe(() => {
        this.draggedWindow = null;
      });
      instance.onMinimize.subscribe(() => {
        instance.display = false;
        this.minimizedWindows[this.actualDesktop].push(instance);
      });
      this.instance = instance;
      return instance;
    });
  }

  public minimizeAllWindows() {
    this.activeWindows[this.actualDesktop].map((instance) => {
      if (instance.display) {
        instance.display = false;
        this.minimizedWindows[this.actualDesktop].push(instance);
      }
    });
  }

  public openModal(component, data = null, config = null): EventEmitter<any> {
    const modalComponentFactory = this._componentFactoryResolver.resolveComponentFactory(DynamicModalComponent);
    const modalComponentRef = this.viewContainerRef.createComponent(modalComponentFactory);
    const instance: DynamicModalComponent = <DynamicModalComponent>modalComponentRef.instance;
    instance.component = component;
    instance.data = Util.copy(data);
    instance.config = Util.copy(config);
    return instance.acceptEventEmitter;
  }

  public openDynamicModal(component, data = null, config = null): DynamicModalComponent {
    const modalComponentFactory = this._componentFactoryResolver.resolveComponentFactory(DynamicModalComponent);
    const modalComponentRef = this.viewContainerRef.createComponent(modalComponentFactory);
    const instance: DynamicModalComponent = <DynamicModalComponent>modalComponentRef.instance;
    instance.component = component;
    instance.data = Util.copy(data);
    instance.config = Util.copy(config);
    return instance;
  }

  public changeDesktop(selectedDesktop: number): void {
    if (selectedDesktop !== this.actualDesktop) {
      for (let i = 0; i < this.activeWindows[this.actualDesktop].length; i++) {
        this.activeWindows[this.actualDesktop][i].display = false;
      }
      for (let i = 0; i < this.activeWindows[selectedDesktop].length; i++) {
        let minimized = false;
        for (let j = 0; j < this.minimizedWindows[selectedDesktop].length; j++) {
          if (this.activeWindows[selectedDesktop][i] === this.minimizedWindows[selectedDesktop][j]) {
            minimized = true;
            break;
          }
        }
        if (!minimized) {
          this.activeWindows[selectedDesktop][i].display = true;
        }
      }
      this.actualDesktop = selectedDesktop;
    }
  }

  public displayMinimizedWindow(window: DynamicWindowComponent): void {
    window.display = true;
    const index = this.minimizedWindows[this.actualDesktop].findIndex((o) => {
      return o === window;
    });
    this.minimizedWindows[this.actualDesktop].splice(index, 1);
  }

  public drop(event): void {
    const selectedDesktop = this.desktops.findIndex((e) => {
      return e.label === event.target.textContent;
    });
    if (selectedDesktop !== this.actualDesktop) {
      this.activeWindows[selectedDesktop].push(this.draggedWindow);
      const index = this.activeWindows[this.actualDesktop].findIndex((e) => {
        return e === this.draggedWindow;
      });
      this.activeWindows[this.actualDesktop][index].display = false;
      this.activeWindows[this.actualDesktop].splice(index, 1);
    }
  }

  public removeFromActiveWindow(window: DynamicWindowComponent) {
    const index = this.activeWindows[this.actualDesktop].findIndex((o) => {
      return window === o;
    });
    this.activeWindows[this.actualDesktop].splice(index, 1);
  }

  public closeWindow(window: DynamicWindowComponent) {
    window.display = false;
    this.removeFromActiveWindow(window);
  }

  public openWindow(
    component,
    data = null,
    config: WindowConfig = null,
    handlers = null,
    deepClone = true,
  ): Promise<DynamicWindowComponent> {
    return this.moduleLoadService.loadModule(component).then(() => {
      const modalComponentFactory = this._componentFactoryResolver.resolveComponentFactory(DynamicWindowComponent);
      const modalComponentRef = this.viewContainerRef.createComponent(modalComponentFactory);
      const instance: DynamicWindowComponent = <DynamicWindowComponent>modalComponentRef.instance;
      instance.component = component;
      instance.reference = instance;
      instance.data = deepClone ? Util.copy(data) : data;
      instance.isAutowired = true;
      let defaultWindowConfig: WindowConfig = {
        maximizable: true,
        resizable: true,
        width: 1415,
      };

      let windowConfig = Util.extendAndOmitUndefined(defaultWindowConfig, config);
      instance.config = windowConfig;
      let scrollRateY = window.scrollY / window.innerHeight;
      let scrollRateX = window.scrollX / window.innerWidth;

      instance.positionTop =
        config.centered == true ? window.innerHeight * (this.centerRate + scrollRateY) : window.innerHeight * 0.1;
      instance.positionLeft =
        config.centered == true ? window.innerWidth * (this.centerRate + scrollRateX) : window.innerWidth * 0.1;
      this.updatePosition();
      this.activeWindows[this.actualDesktop].push(instance);

      instance.defaultClose.subscribe(() => {
        this.removeFromActiveWindow(instance);
        modalComponentRef.destroy();
      });
      instance.onClose.subscribe(() => {
        this.removeFromActiveWindow(instance);
        modalComponentRef.destroy();
      });

      if (handlers != null && handlers.dataChangeHandler) {
        instance.onDataChange.subscribe(handlers.dataChangeHandler);
      }

      instance.startDrag.subscribe(() => {
        this.draggedWindow = instance;
      });
      instance.endDrag.subscribe(() => {
        this.draggedWindow = null;
      });
      instance.onMinimize.subscribe(() => {
        instance.display = false;
        this.minimizedWindows[this.actualDesktop].push(instance);
      });
      this.instance = instance;
      return instance;
    });
  }

  private updatePosition(): void {
    if (this.desktops[this.actualDesktop].x_pos > 80) {
      this.desktops[this.actualDesktop].x_pos = this.init.x;
      this.desktops[this.actualDesktop].y_pos = this.init.y;
    } else {
      this.desktops[this.actualDesktop].x_pos += 10;
      this.desktops[this.actualDesktop].y_pos += 10;
    }
  }
}
