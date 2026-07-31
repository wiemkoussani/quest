import { NgModule } from '@angular/core';
import { SearchService } from './services/search.service';
import { SearchDirective } from './directives/search.directive';

@NgModule({
  declarations: [SearchDirective],
  providers: [SearchService],
  exports: [SearchDirective],
})
export class SearchDirectiveModule {}
