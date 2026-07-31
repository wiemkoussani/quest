import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ContactsListComponent } from './components/contacts-list/contacts-list.component';
import { ContactDialogComponent } from './components/contact-dialog/contact-dialog.component';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { TooltipModule } from 'primeng/tooltip';
import {
  GlobalSearchModule,
  MultipleValuesGridColumnDirectiveModule,
  SearchDirectiveModule,
  TextLimitPipeModule,
  QuestTableModule,
} from 'utils-lib';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TranslateModule } from '@ngx-translate/core';
import { ContactTeamsGroupsComponent } from './components/contact-teams-groups/contact-teams-groups.component';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { AddContactTeamsGroupMembersComponent } from './components/add-contact-teams-group-members/add-contact-teams-group-members.component';
import { RippleModule } from 'primeng/ripple';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ToastModule,
    TableModule,
    TooltipModule,
    TextLimitPipeModule,
    CardModule,
    ButtonModule,
    DialogModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    MultipleValuesGridColumnDirectiveModule,
    TranslateModule,
    OverlayPanelModule,
    GlobalSearchModule,
    RippleModule,
    QuestTableModule,
  ],
  declarations: [
    ContactsListComponent,
    ContactDialogComponent,
    ContactTeamsGroupsComponent,
    AddContactTeamsGroupMembersComponent,
  ],
  // entryComponents: [ContactsListComponent, ContactDialogComponent],
})
export class ContactsModule {}
