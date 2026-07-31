import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ConflictedContactComponent } from './components/conflicted-contact/conflicted-contact.component';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { MergeContactComponent } from './components/merge-contact/merge-contact.component';
import { RadioButtonModule } from 'primeng/radiobutton';
import { LoginComponent } from './components/login/login.component';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { FieldsetModule } from 'primeng/fieldset';
import { ToastModule } from 'primeng/toast';
import { PasswordModule } from 'primeng/password';
@NgModule({
  imports: [
    CommonModule,
    TableModule,
    ButtonModule,
    DropdownModule,
    FormsModule,
    RadioButtonModule,
    ConfirmDialogModule,
    FieldsetModule,
    ToastModule,
    PasswordModule,
  ],
  declarations: [ConflictedContactComponent, MergeContactComponent, LoginComponent],
  // entryComponents: [ConflictedContactComponent, MergeContactComponent],
})
export class OutlookModule {}
