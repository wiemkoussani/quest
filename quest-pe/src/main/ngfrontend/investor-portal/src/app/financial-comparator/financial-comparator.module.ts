import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FinancialComparatorComponent } from './components/financial-comparator/financial-comparator.component';

@NgModule({
  imports: [CommonModule, FormsModule],
  declarations: [FinancialComparatorComponent],
  // entryComponents: [FinancialComparatorComponent],
})
export class FinancialComparatorModule {}
