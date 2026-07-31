import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ComparatorComponent } from './components/comparator/comparator.component';
import { ConfigurationListComponent } from './components/configuration-list/configuration-list.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DropdownModule } from 'primeng/dropdown';
import { TableModule } from 'primeng/table';
import { FieldsetModule } from 'primeng/fieldset';
import { HighchartsChartModule } from 'highcharts-angular';
import { DialogModule } from 'primeng/dialog';
import { ButtonModule } from 'primeng/button';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    AutoCompleteModule,
    DropdownModule,
    TableModule,
    FieldsetModule,
    HighchartsChartModule,
    DialogModule,
    ButtonModule,
  ],
  declarations: [ComparatorComponent, ConfigurationListComponent],
  providers: [],
  // entryComponents: [ComparatorComponent, ConfigurationListComponent],
})
export class ComparatorModule {}
