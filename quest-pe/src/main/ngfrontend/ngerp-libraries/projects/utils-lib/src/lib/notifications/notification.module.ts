import { ModuleWithProviders, NgModule } from '@angular/core';
import { NotificationsListComponent } from './components/notifications-list/notifications-list.component';
import { ToolbarModule } from 'primeng/toolbar';
import { SelectButtonModule } from 'primeng/selectbutton';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { ToastModule } from 'primeng/toast';
import { MessagesModule } from 'primeng/messages';
import { TranslatePipeModule } from '../pipes/translate.pipe';
@NgModule({
  declarations: [NotificationsListComponent],
  exports: [NotificationsListComponent],
  imports: [
    ToolbarModule,
    SelectButtonModule,
    FormsModule,
    CommonModule,
    ButtonModule,
    ToastModule,
    MessagesModule,
    TranslatePipeModule,
  ],
})
export class NotificationModule {
  public static forRoot(NotificationService, GlobalMessageService): ModuleWithProviders<any> {
    return {
      ngModule: NotificationModule,
      providers: [
        { provide: 'NotificationService', useClass: NotificationService },
        { provide: 'GlobalMessageService', useClass: GlobalMessageService },
      ],
    };
  }
}
