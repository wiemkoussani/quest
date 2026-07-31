import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { ContactEmail } from '../../models/contact-eamil';
import { isNil } from 'lodash';
import { Contact, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ContactService } from '../../services/contact.service';
import { WindowService, WindowConfigService, INTRO_CONFIG_FUNDRAISING, INTRO_CONFIG_MEDIA } from 'window-lib';
import { LoginComponent } from '../../../outlook/components/login/login.component';
import { SMALL } from 'utils-lib';
import { LoginService } from '../../../outlook/services/login.service';
import { UsersService } from '../../../user-management/services/users.services';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { ImapConfigService } from 'src/app/crm-mailing/services/imap-config/imap-config.service';

@Component({
  selector: 'app-send-email',
  templateUrl: './send-email.component.html',
  styleUrls: ['./send-email.component.css'],
})
export class SendEmailComponent implements OnInit {
  @Input() data: Contact;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  domains: any[] = [];
  selectedDomain: any = {
    value: '',
  };
  currentUserEmail: string = 'email';
  contactEmail: ContactEmail = new ContactEmail();
  mails: any[] = [];
  emails: any[] = [];
  submitted: boolean;
  senders: any[] = [];
  sender: any = {
    value: '',
  };
  mailSender: any = {
    contactEmail: ContactEmail,
    domain: '',
  };
  itSystemEmail: string;

  constructor(
    private globalMessageService: GlobalMessageService,
    private contactService: ContactService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private loginService: LoginService,
    private userService: UsersService,
    private imapService: ImapConfigService,
  ) {}

  ngOnInit() {
    console.log(this.data);
    if (!isNil(this.data)) {
      this.data.infos
        .filter((info) => info.infoType == 'EMAIL' && info.main == true)
        .map((elt) => this.emails.push({ value: elt.value }));
      this.data.infos.filter((info) => info.infoType == 'EMAIL').map((elt) => this.mails.push({ value: elt.value }));
      console.log('mails==>', this.mails);
    }

    this.userService.getUser().subscribe((res) => {
      this.currentUserEmail = res.email;
    });

    this.imapService.getDefaultConfig().subscribe((res) => {
      this.selectedDomain = { ...res };
    });
  }

  validSave(invalidForm: boolean): boolean {
    let isValid =
      !isNil(this.currentUserEmail) &&
      this.currentUserEmail.length > 0 &&
      !isNil(this.emails) &&
      this.emails.length > 0 &&
      !isNil(this.contactEmail.subject) &&
      !isNil(this.contactEmail.body);
    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    return isValid;
  }

  save(invalidForm: boolean) {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.sendEmail;
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.emails.map((elt) => this.contactEmail.mails.push(elt.value));
    this.contactEmail.contact = this.data;
    this.mailSender.senderEmail = this.currentUserEmail;
    this.mailSender.contactEmail = this.contactEmail;
    this.mailSender.domain = this.selectedDomain;
    this.windowService
      .openWindowDeprecated(LoginComponent, this.mailSender, this.windowConfigService.createConfig(windowConf, 'Login'))
      .then((inst) => {
        inst.onDataChange.subscribe((res) => {});
      });

    //  else {
    //   this.contactService.sendEmail(this.contactEmail).subscribe((res) => {
    //     this.dataChangeEvent.emit(res);
    //   });
    //   this.globalMessageService.customNotificationPopupGenerator(
    //     NotificationStatusEnum.Success,
    //     'Email had been sent successfully',
    //     'Success',
    //   );
    //   this.closeEvent.emit();
    // }
  }
  cancel() {
    this.closeEvent.emit();
  }

  // isDomainRequired() {
  //   if (this.sender.value.value !== this.itSystemEmail) return true;
  //   return false;
  // }
}
