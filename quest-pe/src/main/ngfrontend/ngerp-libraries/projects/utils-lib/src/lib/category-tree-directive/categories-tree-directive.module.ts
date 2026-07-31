import { ModuleWithProviders, NgModule } from '@angular/core';
import { CategoriesTreeDirective } from './directives/categories-tree.directive';

@NgModule({
  declarations: [CategoriesTreeDirective],
  exports: [CategoriesTreeDirective],
  providers: [],
})
export class CategoriesTreeDirectiveModule {
  public static forRoot(ParameterStorageService): ModuleWithProviders<any> {
    return {
      ngModule: CategoriesTreeDirectiveModule,
      providers: [{ provide: 'ParameterStorageService', useClass: ParameterStorageService }],
    };
  }
}
