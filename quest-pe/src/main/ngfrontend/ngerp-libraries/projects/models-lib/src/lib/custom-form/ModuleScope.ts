import { ModuleScopeEnum } from './ModuleScopeEnum';
import { SubModuleScopeEnum } from './SubModuleScopeEnum';

export class ModuleScope {
  parent: ModuleScopeEnum;
  subModules: SubModuleScopeEnum[];
}
