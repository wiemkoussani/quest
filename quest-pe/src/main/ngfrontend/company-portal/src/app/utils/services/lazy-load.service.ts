import { Injectable, Injector, ComponentFactoryResolver, Compiler } from '@angular/core';

import { ModulesComponentsMap } from 'src/app/utils/config/modules-components';
import { ModuleLoadServiceInterface } from 'window-lib';
import { Observable } from 'rxjs';
import { ModulesComponentsSelectorsMap } from '../config/modules-components-selectors';

@Injectable({
  providedIn: 'root',
})
export class LazyLoadService implements ModuleLoadServiceInterface {
  // Deprecated
  componentsMap: any = ModulesComponentsMap.MODULESCOMPONENTSMAP;
  componentsSelectorsMap: any = ModulesComponentsSelectorsMap.MODULESCOMPONENTSSELECTORSMAP;
  cfr: ComponentFactoryResolver;
  private loadedModules: Map<string, any> = new Map();
  originModule: string = '';

  constructor(private injector: Injector, private compiler: Compiler, private resolver: ComponentFactoryResolver) {}

  async loadModule(component: any) {
    const factory = this.resolver.resolveComponentFactory(component);
    let moduleName =
      this.originModule.length != 0 ? this.originModule : this.getModuleByComponentSelector(factory.selector);
    if (!this.loadedModules.has(moduleName)) {
      await this.loadAndCompileModule(moduleName);
    }
    const moduleRef = this.loadedModules.get(moduleName);
    if (moduleRef != null) {
      this.cfr = moduleRef.componentFactoryResolver;
    }
    this.originModule = '';
  }

  async loadAndCompileModule(moduleName: string): Promise<void> {
    let moduleImport;
    switch (moduleName) {
      case 'CompanyModule':
        moduleImport = import('src/app/company/company.module').then((m) => m.CompanyModule);
        break;
      case 'DealModule':
        moduleImport = import('src/app/deal/deal.module').then((m) => m.DealModule);
        break;
      case 'TaskModule':
        moduleImport = import('src/app/task/task.module').then((m) => m.TaskModule);
        break;
      case 'TemplateModule':
        moduleImport = import('src/app/deliverables/template.module').then((m) => m.TemplateModule);
        break;
    }
    const module = await moduleImport;
    if (module != null) {
      const moduleFactory = await this.compiler.compileModuleAsync(module);
      const moduleRef = moduleFactory.create(this.injector);
      this.loadedModules.set(moduleName, moduleRef);
    }
  }

  getModuleByComponentSelector(componentSelector: string): string {
    let moduleName: string = '';
    Object.keys(this.componentsSelectorsMap).map((entry) => {
      if (this.componentsSelectorsMap[entry].includes(componentSelector)) {
        moduleName = entry;
      }
    });
    return moduleName;
  }

  getModule(component: string): string {
    let moduleName: string = '';
    Object.keys(this.componentsMap).map((entry) => {
      if (this.componentsMap[entry].includes(component)) {
        moduleName = entry;
      }
    });
    return moduleName;
  }

  getCfr(): ComponentFactoryResolver {
    return this.cfr;
  }
}
