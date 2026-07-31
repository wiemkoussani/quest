import { NgModule } from '@angular/core';
import { TableFilterDirective } from './directives/table-filter.directive';
import { FilterService } from './services/filter.service';

@NgModule({
  declarations: [TableFilterDirective],
  providers: [FilterService],
  exports: [TableFilterDirective],
})
export class TableFilterDirectiveModule {}
