import { Injectable, Injector, NgModuleRef, NgModuleFactory, ComponentFactoryResolver, Compiler } from '@angular/core';
import { from, Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { LazyModulesMap } from 'src/app/shared/config/Lazy-Modules-Map';
import { ModulesComponentsMap } from 'src/app/shared/config/modules-components';
import { ModulesComponentsSelectorsMap } from '../config/modules-components-selectors';

@Injectable({
  providedIn: 'root',
})
export class LazyLoadService {
  // Deprecated
  modulesMap: any = LazyModulesMap.LAZYMODULESMAP;
  // Deprecated
  componentsMap: any = ModulesComponentsMap.MODULESCOMPONENTSMAP;
  componentsSelectorsMap: any = ModulesComponentsSelectorsMap.MODULESCOMPONENTSSELECTORSMAP;
  moduleRef: NgModuleRef<any>;
  cfr: ComponentFactoryResolver;
  private loadedModules: Map<string, any> = new Map();
  originModule: string = '';

  constructor(private injector: Injector, private resolver: ComponentFactoryResolver, private compiler: Compiler) {}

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
      case 'ComparatorModule':
        moduleImport = import('src/app/comparator/comparator/comparator.module').then((m) => m.ComparatorModule);
        break;
      case 'CoreModule':
        moduleImport = import('src/app/core/core.module').then((m) => m.CoreModule);
        break;
      case 'DashboardModule':
        moduleImport = import('reporting-lib').then((m) => m.DashboardModule);
        break;
      case 'DocumentsModule':
        moduleImport = import('src/app/documents/documents.module').then((m) => m.DocumentsModule);
        break;
      case 'RealTimeChatModule':
        moduleImport = import('chat-lib').then((m) => m.RealTimeChatModule);
        break;
      case 'FinancialComparatorModule':
        moduleImport = import('src/app/financial-comparator/financial-comparator.module').then(
          (m) => m.FinancialComparatorModule,
        );
        break;
      case 'FundModule':
        moduleImport = import('src/app/fund/fund.module').then((m) => m.FundModule);
        break;
      case 'ImpactDataComparatorModule':
        moduleImport = import('src/app/impact-data-comparator/impact-data-comparator.module').then(
          (m) => m.ImpactDataComparatorModule,
        );
        break;
      case 'PortfolioModule':
        moduleImport = import('src/app/portfolio/portfolio/portfolio.module').then((m) => m.PortfolioModule);
        break;
      case 'SharedModule':
        moduleImport = import('src/app/shared/shared.module').then((m) => m.SharedModule);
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
