import { Injectable, ComponentFactoryResolver, EventEmitter, ViewContainerRef } from '@angular/core';
import { Util } from '../component/util';
import { DynamicWindowComponent } from '../component/dynamic-window/dynamic-window.component';
import { DynamicModalComponent } from '../component/dynamic-modal/dynamic-modal.component';
import { LazyLoadService } from 'src/app/shared/services/lazy-load.service';

@Injectable({
  providedIn: 'root',
})
export class WindowService {
  desktops: any[];
  actualDesktop: number;
  draggedWindow: DynamicWindowComponent;
  minimizedWindows: DynamicWindowComponent[][];
  activeWindows: DynamicWindowComponent[][];

  private readonly initPos = 100;
  private x_pos = 100;
  private y_pos = 100;
  private viewContainerRef: ViewContainerRef;

  constructor(private _componentFactoryResolver: ComponentFactoryResolver, private lazyLoadService: LazyLoadService) {
    this.desktops = [
      { label: 'Desk 1', value: 0, x_pos: this.initPos, y_pos: this.initPos },
      { label: 'Desk 2', value: 1, x_pos: this.initPos, y_pos: this.initPos },
      { label: 'Desk 3', value: 2, x_pos: this.initPos, y_pos: this.initPos },
      { label: 'Desk 4', value: 3, x_pos: this.initPos, y_pos: this.initPos },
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

  private updatePosition(): void {
    if (this.x_pos > 400) {
      this.x_pos = 100;
      this.y_pos = 100;
    } else {
      this.x_pos += 50;
      this.y_pos += 50;
    }
  }

  public openWindow(component, data = null, title = null, handlers = null): Promise<DynamicWindowComponent> {
    return this.lazyLoadService.loadModule(component).then(() => {
      const modalComponentFactory = this.lazyLoadService.cfr.resolveComponentFactory(DynamicWindowComponent);
      const modalComponentRef = this.viewContainerRef.createComponent(modalComponentFactory);
      const instance: DynamicWindowComponent = <DynamicWindowComponent>modalComponentRef.instance;
      instance.component = component;
      instance.data = Util.copy(data);
      instance.title = title;
      instance.positionTop = this.desktops[this.actualDesktop].x_pos;
      instance.positionLeft = this.desktops[this.actualDesktop].y_pos;
      this.updatePosition();
      this.activeWindows[this.actualDesktop].push(instance);

      instance.onMinimize.subscribe(() => {
        instance.display = false;

        this.minimizedWindows[this.actualDesktop].push(instance);
      });

      instance.defaultClose.subscribe(() => {
        this.removeFromActiveWindow(instance);
      });

      instance.onClose.subscribe(() => {
        this.removeFromActiveWindow(instance);
      });

      if (handlers != null && handlers.dataChangeHandler) {
        instance.onDataChange.subscribe(handlers.dataChangeHandler);
      }
      instance.startDrag.subscribe(() => {
        console.log('drag started');
        this.draggedWindow = instance;
      });

      instance.endDrag.subscribe(() => {
        console.log('drag ended');
        this.draggedWindow = null;
      });

      return instance;
    });
  }

  public displayMinimizedWindow(window: DynamicWindowComponent): void {
    window.display = true;
    const index = this.minimizedWindows[this.actualDesktop].findIndex((o) => {
      return o === window;
    });
    this.minimizedWindows[this.actualDesktop].splice(index, 1);
  }

  public openModal(component, data, title = null, closeHandler = null, dataChangeHandler = null, defaultClose = null) {
    const modalComponentFactory = this._componentFactoryResolver.resolveComponentFactory(DynamicModalComponent);
    const modalComponentRef = this.viewContainerRef.createComponent(modalComponentFactory);
    const instance: DynamicModalComponent = <DynamicModalComponent>modalComponentRef.instance;
    instance.component = component;
    instance.data = Util.copy(data);
    instance.title = title;
    if (closeHandler) {
      instance.onClose.subscribe(closeHandler);
    }
    if (dataChangeHandler) {
      instance.onDataChange.subscribe(dataChangeHandler);
    }
    if (defaultClose) {
      instance.defaultClose.subscribe(defaultClose);
    }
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

  private removeFromActiveWindow(window: DynamicWindowComponent) {
    const index = this.activeWindows[this.actualDesktop].findIndex((o) => {
      return window === o;
    });

    this.activeWindows[this.actualDesktop].splice(index, 1);
  }
}
