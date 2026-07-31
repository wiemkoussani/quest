import { Component, OnInit } from '@angular/core';
import { ChatMessageGrid } from '../../models/chat-msg-grid';
import { ChatService } from '../../services/chat.service';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';
import { DocumentsListComponent } from 'src/app/documents/components/documents-list/documents-list.component';
import { WindowService, WindowConfigService } from 'window-lib';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { DocumentLinkedToEnum } from 'models-lib';

@Component({
  selector: 'app-inbox-msg',
  templateUrl: './inbox-msg.component.html',
  styleUrls: ['./inbox-msg.component.css'],
})
export class InboxMsgComponent implements OnInit {
  messages: ChatMessageGrid[] = [];

  constructor(
    private chatService: ChatService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private notificationService: NotificationService,
  ) {}

  ngOnInit() {
    this.notificationService.markMessagesAsSeen().subscribe(() => {
      this.notificationService.updateMsgsNumber(0);
    });
    this.chatService.loadInboxManualTasks().subscribe((res) => {
      res.map((elt) => {
        let msg = new ChatMessageGrid();
        msg.convert(elt);
        this.messages.push(msg);
      });
      //this.messages=res;
    });
  }

  viewDocuments(msg: ChatMessageGrid) {
    let data = { documentLinkedToEnums: [DocumentLinkedToEnum.MESSAGE], documents: msg.attachment };
    this.windowService
      .openWindowDeprecated(
        DocumentsListComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, 'Documents'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {});
      });
  }
}
