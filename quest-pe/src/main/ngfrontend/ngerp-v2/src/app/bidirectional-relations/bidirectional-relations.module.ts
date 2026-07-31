import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BidirectionalRelationsListComponent } from './components/bidirectional-relations-list/bidirectional-relations-list.component';
import { AddBidirectionalRelationsComponent } from './components/add-bidirectional-relations/add-bidirectional-relations.component';
import { TranslateModule } from '@ngx-translate/core';
import { TableModule } from 'primeng/table';
import { ToastModule } from 'primeng/toast';
import {
  GlobalSearchModule,
  SearchDirectiveModule,
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  QuestTableModule,
} from 'utils-lib';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { ContactTypeTreeModule } from '../utils/components/contact-type/contact-type.component';
import { CountryTreeModule } from '../utils/components/country-tree/country-tree.component';
import { FieldsetModule } from 'primeng/fieldset';
import { InputTextModule } from 'primeng/inputtext';
import { SavedSearchModule } from '../utils/modules/saved-search/saved-search.module';
import { SidebarModule } from 'primeng/sidebar';
import { SpeedDialModule } from 'primeng/speeddial';
import { ToolbarModule } from 'primeng/toolbar';
import { TooltipModule } from 'primeng/tooltip';
import { DropdownModule } from 'primeng/dropdown';
import { DynamicLinkDescriptionComponent } from './components/dynamic-link-description/dynamic-link-description.component';
import { RippleModule } from 'primeng/ripple';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  declarations: [
    BidirectionalRelationsListComponent,
    AddBidirectionalRelationsComponent,
    DynamicLinkDescriptionComponent,
  ],
  imports: [
    CommonModule,
    TranslateModule,
    TableModule,
    ToastModule,
    GlobalSearchModule,
    AutoCompleteModule,
    FormsModule,
    SearchDirectiveModule,
    ButtonModule,
    FeatureToggleDirectiveModule,
    FroalaDirectiveModule,
    FroalaViewModule,
    QuestTableModule,
    ContactTypeTreeModule,
    CountryTreeModule,
    FieldsetModule,
    InputTextModule,
    ReactiveFormsModule,
    SavedSearchModule,
    SidebarModule,
    SpeedDialModule,
    ToolbarModule,
    TooltipModule,
    DropdownModule,
    RippleModule,
    OverlayPanelModule,
    UtilsModule,
  ],
})
export class BidirectionalRelationsModule {}
