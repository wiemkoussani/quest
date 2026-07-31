import { Observable } from 'rxjs';
import { ComponentFactoryResolver } from '@angular/core';

export interface ModuleLoadServiceInterface {
  getCfr(): ComponentFactoryResolver;

  loadModule(component: any);

  getModuleByComponentSelector(componentSelector: string): string;

  // Deprecated
  getModule(component: string): string;
}
