import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReleaseNotesDetailsComponent } from './components/release-notes-details/release-notes-details.component';
import { CalendarModule } from 'primeng/calendar';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { PanelModule } from 'primeng/panel';
import { CardModule } from 'primeng/card';
import { VirtualScrollerModule } from 'primeng/virtualscroller';
import { FieldsetModule } from 'primeng/fieldset';
import { PaginatorModule } from 'primeng/paginator';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { SearchDirectiveModule, NumberFormatPipeModule } from 'utils-lib';
import { TranslateModule } from '@ngx-translate/core';
import { BuildDetailsComponent } from './components/build-details/build-details.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { CommitDetailsComponent } from './components/commit-details/commit-details.component';
import { VersionsListComponent } from './components/versions-list/versions-list.component';
import { TableModule } from 'primeng/table';
import { VersionDetailsComponent } from './components/version-details/version-details.component';
import { SelectButtonModule } from 'primeng/selectbutton';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { TooltipModule } from 'primeng/tooltip';

@NgModule({
  declarations: [
    ReleaseNotesDetailsComponent,
    BuildDetailsComponent,
    CommitDetailsComponent,
    VersionsListComponent,
    VersionDetailsComponent,
  ],
  imports: [
    CommonModule,
    ScrollPanelModule,
    CalendarModule,
    FormsModule,
    PanelModule,
    CardModule,
    VirtualScrollerModule,
    FieldsetModule,
    PaginatorModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    ReactiveFormsModule,
    TranslateModule,
    FroalaEditorModule,
    TableModule,
    FroalaViewModule,
    SelectButtonModule,
    NumberFormatPipeModule,
    OverlayPanelModule,
    TooltipModule,
  ],
})
export class ReleaseNotesModule {}
