import { Component, OnInit } from '@angular/core';
import { WindowService, WindowConfigService, INTRO_CONFIG_FUNDRAISING, INTRO_CONFIG_MEDIA } from 'window-lib';
import { MessageDialogComponent } from '../message-dialog/message-dialog.component';
import { TableDirective, SMALL } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { ChatService } from '../../services/chat.service';
import { TableConfig } from '../../chat-config';
import { ChatMessageGrid } from '../../models/chat-msg-grid';
import { TranslateService } from '@ngx-translate/core';
import { FUND_DETAILS_CONFIG } from '../../../fund/fund.config';

@Component({
  selector: 'app-outbox-msg',
  templateUrl: './outbox-msg.component.html',
  styleUrls: ['./outbox-msg.component.css'],
})
export class OutboxMsgComponent implements OnInit {
  messages: ChatMessageGrid[] = [];
  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.chatService.loadOutboxMsg,
    this.chatService.getOutboxMsgTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  componentName: any;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private chatService: ChatService,
    private translateService: TranslateService,
  ) {
    this.translateService.get('MESSAGE').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {}

  sendMsg() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.sendmsgs;
    this.windowService
      .openWindowDeprecated(
        MessageDialogComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.SEND_MESSAGE),
      )
      .then((inst) => {
        inst.onDataChange.subscribe((res) => {
          console.log('result=>', res);
          this.tableDirective.reloadTable();
        });
      });
  }
}
