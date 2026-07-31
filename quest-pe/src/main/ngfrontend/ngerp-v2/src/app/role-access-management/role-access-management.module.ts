import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { OperationByRoleComponent } from './components/operation-by-role/operation-by-role.component';
import { OperationAccessDetailsComponent } from './components/operation-access-details/operation-access-details.component';
import { CheckboxModule } from 'primeng/checkbox';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { FieldsetModule } from 'primeng/fieldset';
import { SearchDirectiveModule, CategoriesTreeDirectiveModule } from 'utils-lib';
import { DialogModule } from 'primeng/dialog';
import { RoleDialogComponent } from './components/role-dialog/role-dialog.component';
import { ToastModule } from 'primeng/toast';
import { InputSwitchModule } from 'primeng/inputswitch';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { AccordionModule } from 'primeng/accordion';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    CheckboxModule,
    TableModule,
    ButtonModule,
    AutoCompleteModule,
    DropdownModule,
    InputTextModule,
    FieldsetModule,
    SearchDirectiveModule,
    DialogModule,
    CategoriesTreeDirectiveModule,
    ToastModule,
    InputSwitchModule,
    TooltipModule,
    TranslateModule,
    AccordionModule,
  ],
  declarations: [OperationByRoleComponent, OperationAccessDetailsComponent, RoleDialogComponent],
  // entryComponents: [OperationByRoleComponent, OperationAccessDetailsComponent, RoleDialogComponent],
})
export class RoleAccessManagementModule {}
