import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AccessRightsComponent } from './components/access-rights/access-rights.component';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { FormsModule } from '@angular/forms';
import { DropdownModule } from 'primeng/dropdown';
import { TableModule } from 'primeng/table';
import { ListboxModule } from 'primeng/listbox';
import { DialogModule } from 'primeng/dialog';
import { PrivilegeComponent } from './components/privilege/privilege.component';
import { AddSharingRuleComponent } from './components/add-sharing-rule/add-sharing-rule.component';
import { FroalaDirectiveModule, QuestTableModule, StripHtmlPipeModule, GlobalSearchModule } from 'utils-lib';
import { FieldsetModule } from 'primeng/fieldset';
import { PaginatorModule } from 'primeng/paginator';
import { SharingRuleListComponent } from './components/sharing-rule-list/sharing-rule-list.component';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ToastModule } from 'primeng/toast';
import { MessagesModule } from 'primeng/messages';
import { RadioButtonModule } from 'primeng/radiobutton';
import { TranslateModule } from '@ngx-translate/core';
import { DefaultAccessRightsComponent } from './components/default-access-rights/default-access-rights.component';

@NgModule({
  declarations: [
    AccessRightsComponent,
    PrivilegeComponent,
    AddSharingRuleComponent,
    SharingRuleListComponent,
    DefaultAccessRightsComponent,
  ],
  imports: [
    QuestTableModule,
    CommonModule,
    ButtonModule,
    CheckboxModule,
    FormsModule,
    DropdownModule,
    TableModule,
    ListboxModule,
    DialogModule,
    FroalaDirectiveModule,
    FieldsetModule,
    PaginatorModule,
    StripHtmlPipeModule,
    FieldsetModule,
    GlobalSearchModule,
    OverlayPanelModule,
    BrowserAnimationsModule,
    AutoCompleteModule,
    MessagesModule,
    ToastModule,
    RadioButtonModule,
    TranslateModule,
  ],
})
export class AccessRightsModule {}
