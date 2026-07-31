import { Component, OnInit } from '@angular/core';
import { Window, WindowConfigService, WindowService } from 'window-lib';
import { TableUtil } from '../../../utils/models/table-util';
import { MAIL_OBJECT_CONFIG, TableConfig } from '../../../user-management/user-management.config';
import { MailsService } from '../../services/mails.service';
import { MailInjector } from '../../services/mail-injector.service';
import { MailObjectComponent } from '../mail-object/mail-object.component';
import { TranslateService } from '@ngx-translate/core';
import { MailHistory } from '../../../user-management/models/MailHistory';
import { ReceiverMailTypeEnum } from '../../../user-management/models/receiver-mail-type.enum';

@Component({
  selector: 'app-mail-reporter',
  templateUrl: './mail-reporter.component.html',
  styleUrls: ['./mail-reporter.component.css'],
  providers: [MailsService, MailInjector],
})
export class MailReporterComponent extends Window implements OnInit {
  receiverMailTypeEnum: ReceiverMailTypeEnum;
  tableUtil: TableUtil;
  componentName: any;
  userId: number;
  constructor(
    private mailsService: MailsService,
    private windowService: WindowService,
    private mailInjector: MailInjector,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
  ) {
    super();
  }
  ngOnInit(): void {
    this.userId = this.data.user.id;
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.mailInjector.setUserId(this.data.user.id);
    this.mailInjector.setUserType(this.receiverMailTypeEnum);
    this.tableUtil = new TableUtil(
      this.mailsService.loadMailHistoriesPage,
      this.getMailsTableColumns,
      null,
      this.fieldMapper(),
    );
  }

  fieldMapper(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    return fieldMapping;
  }
  showMailObject(mail: any) {
    this.windowService
      .openWindow(MailObjectComponent, mail, this.windowConfigService.createConfig(MAIL_OBJECT_CONFIG, 'Mail Object'))
      .then(() => {});
  }
  getMailsTableColumns = () => {
    return TableConfig.getMailsTableColumns(this.translateService);
  };
  isMailOpened(mail: MailHistory) {
    return mail.mailReporter.opened;
  }
}
