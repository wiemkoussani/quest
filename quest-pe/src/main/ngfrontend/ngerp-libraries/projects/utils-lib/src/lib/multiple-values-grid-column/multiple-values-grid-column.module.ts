import { ModuleWithProviders, NgModule } from '@angular/core';
import { MultipleValuesGridColumnDirective } from './directives/multiple-values-grid-column-directive/multiple-values-grid-column.directive';
import { MultipleValuesGridColumnComponent } from './components/multiple-values-grid-component/multiple-values-grid-column.component';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { CommonModule } from '@angular/common';
import { TooltipModule } from 'primeng/tooltip';
import { QuestTableModule } from '../quest-table/quest-table.module';

@NgModule({
  declarations: [MultipleValuesGridColumnDirective, MultipleValuesGridColumnComponent],
  imports: [OverlayPanelModule, CommonModule, QuestTableModule, TooltipModule],
  exports: [MultipleValuesGridColumnDirective, MultipleValuesGridColumnComponent],
})
export class MultipleValuesGridColumnDirectiveModule {
  public static forRoot(MultipleValuesGridColumnService): ModuleWithProviders<any> {
    return {
      ngModule: MultipleValuesGridColumnDirectiveModule,
      providers: [{ provide: MultipleValuesGridColumnService, useExisting: 'MultipleValuesGridColumnService' }],
    };
  }
}
