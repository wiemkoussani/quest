import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ImpactDataComparatorComponent } from './components/impact-data-comparator/impact-data-comparator.component';

@NgModule({
  imports: [CommonModule, FormsModule],
  declarations: [ImpactDataComparatorComponent],
  // entryComponents: [ImpactDataComparatorComponent],
})
export class ImpactDataComparatorModule {}
