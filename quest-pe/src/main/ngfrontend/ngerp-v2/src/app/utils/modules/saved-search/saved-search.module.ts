import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SavedSearchComponent } from './components/saved-search/saved-search.component';
import { DropdownModule } from 'primeng/dropdown';
import { DividerModule } from 'primeng/divider';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { ChipsModule } from 'primeng/chips';
import { DockModule } from 'primeng/dock';
import { AccordionModule } from 'primeng/accordion';
import { TranslateModule } from '@ngx-translate/core';
import { SavedSearchModelComponent } from './components/saved-search-model/saved-search-model.component';
import { FieldsetModule } from 'primeng/fieldset';

@NgModule({
  declarations: [SavedSearchComponent, SavedSearchModelComponent],
  imports: [
    CommonModule,
    DropdownModule,
    DividerModule,
    FormsModule,
    ButtonModule,
    ChipsModule,
    DockModule,
    AccordionModule,
    TranslateModule,
    FieldsetModule,
  ],
  exports: [SavedSearchComponent, SavedSearchModelComponent],
})
export class SavedSearchModule {}
