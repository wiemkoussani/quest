import { ComponentFactoryResolver } from '@angular/core';

export interface ModuleLoadServiceInterface {
  getCfr(): ComponentFactoryResolver;

  loadModule(component: any);

  getModule(component: string): string;
}
