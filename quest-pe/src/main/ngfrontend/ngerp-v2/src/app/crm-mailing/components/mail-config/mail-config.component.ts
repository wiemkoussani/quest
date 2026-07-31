import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ContactForMassMailing } from '../../models/contactsForMassMailing';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { Template } from '../../models/template';
import { TemplateService } from '../../services/template/template.service';
import { MailSenderService } from '../../services/mail-sender/mail-sender.service';
import { MailInfo } from '../../models/mailInfo';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-mail-config',
  templateUrl: './mail-config.component.html',
  styleUrls: ['./mail-config.component.css'],
})
export class MailConfigComponent implements OnInit {
  allContacts: ContactForMassMailing[];
  contactsExist: Boolean;
  contactString!: string;
  template: Template;
  sendOption: string = 'immediate';
  scheduledDate: string = '';
  scheduledTime: string = '';
  showDropdown: boolean = false;
  subject: string;
  sendMail = true;

  constructor(
    private contactService: ContactService,
    private templateService: TemplateService,
    private mailSenderService: MailSenderService,
    private globalMessageService: GlobalMessageService,
  ) {}

  @Input() data: any;
  @Output() closeEvent = new EventEmitter();

  ngOnInit(): void {}

  initializeConfig() {
    if (this.data.templateId) {
      this.templateService.getTemplate(this.data.templateId).subscribe((template) => {
        this.template = template;
      });
    }
    if (this.data.contactIds) {
      this.contactsExist = true;
      this.contactService.getContactsForMassMailById(this.data.contactIds).subscribe((contacts) => {
        this.allContacts = contacts;
        if (this.allContacts.length == 0) {
          this.contactsExist = false;
          this.contactString = '';
          this.contactsExist = false;
        } else if (this.allContacts.length == 1) {
          this.contactString = `${this.allContacts[0].firstName} ${this.allContacts[0].lastName}`;
        } else if (this.allContacts.length == 2) {
          this.contactString = `${this.allContacts[0].firstName} ${this.allContacts[0].lastName} & ${this.allContacts[1].firstName} ${this.allContacts[1].lastName}`;
        } else {
          this.contactString = `${this.allContacts[0].firstName} ${this.allContacts[0].lastName}, ${
            this.allContacts[1].firstName
          } ${this.allContacts[1].lastName}, ${this.allContacts[2].firstName[0]}...&${
            this.allContacts.length - 2
          } more`;
        }
      });
    }
  }

  isMailSendable() {
    if (this.sendMail == true) {
      this.sendMail = false;
      return true;
    }
    return false;
  }

  sendEmail() {
    let scheduleMilliseconds = null;
    const contactIds = this.allContacts.map((contact) => contact.id);

    if (this.isMailSendable()) {
      if (this.scheduledTime && this.scheduledDate) {
        const dateTimeString = `${this.scheduledDate} ${this.scheduledTime}`;
        const dateTime = new Date(dateTimeString);
        scheduleMilliseconds = dateTime.getTime();
      }
      let mailInfo = new MailInfo();
      mailInfo.receiversIds = contactIds;
      mailInfo.templateId = this.template.id;
      mailInfo.subject = this.subject;
      mailInfo.time = scheduleMilliseconds;
      this.mailSenderService.sendEmail(mailInfo).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Mail sent successfully",',
          'Success',
        );
      });
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  // toggleDropdown() {
  //   this.showDropdown = !this.showDropdown;
  // }
}
