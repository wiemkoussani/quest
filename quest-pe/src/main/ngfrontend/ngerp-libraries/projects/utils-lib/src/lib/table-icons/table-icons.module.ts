import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SortIconComponent } from './sort-icon/sort-icon.component';
import { GroupByIconComponent } from './group-by-icon/group-by-icon.component';

@NgModule({
  imports: [CommonModule],
  declarations: [SortIconComponent, GroupByIconComponent],
  exports: [SortIconComponent, GroupByIconComponent],
})
export class TableIconsModule {}
