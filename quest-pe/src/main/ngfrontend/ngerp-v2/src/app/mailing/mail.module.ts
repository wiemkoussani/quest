import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TableModule } from 'primeng/table';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { ToastModule } from 'primeng/toast';
import { TranslateModule } from '@ngx-translate/core';
import { MailReporterComponent } from './components/mail-reporter/mail-reporter.component';
import { MailObjectComponent } from './components/mail-object/mail-object.component';
import { QuestTableModule } from 'utils-lib';

@NgModule({
  imports: [TableModule, CommonModule, FormsModule, ButtonModule, ToastModule, TranslateModule, QuestTableModule],
  declarations: [MailReporterComponent, MailObjectComponent],
  exports: [MailReporterComponent, MailObjectComponent],
})
export class MailModule {}
