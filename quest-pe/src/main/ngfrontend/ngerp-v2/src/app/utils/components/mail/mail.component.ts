import { ChangeDetectorRef, Component, EventEmitter, Input, OnInit, Output, NgModule } from '@angular/core';
import { isNil, isUndefined } from 'lodash';
import { noop, timer } from 'rxjs';
import { ConfirmationDialogService } from 'window-lib';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { ContactInfo, NotificationStatusEnum } from 'models-lib';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { GlobalMessageService } from '../../services/global-message.service';

@Component({
  selector: 'app-mail',
  templateUrl: './mail.component.html',
  styleUrls: ['./mail.component.css'],
})
export class MailComponent implements OnInit {
  @Input() emails: any[];
  @Input() mainMail: ContactInfo;
  @Input() required: boolean = true;

  @Output() emailsList = new EventEmitter<any>();
  @Output() mainMailChange = new EventEmitter<any>();
  @Output() addEmail: EventEmitter<any> = new EventEmitter();

  @Input() myemails: ContactInfo[] = [];
  newEmail: string = '';
  validmail: boolean = true;
  editMode: boolean = false;
  editIndex: number = null;
  mainMailIndex: number = null;
  mainEmail: ContactInfo;
  @Input() showRequiredMessage: boolean = false;
  isMainMail: boolean;
  submitted: boolean;
  isByFund: boolean;
  hasPrivate: boolean;
  hasMain: boolean;
  firstMainCheck: boolean = false;
  contactId: number;
  originalMails: ContactInfo[] = [];
  deletedMails: number[] = [];

  constructor(
    private cd: ChangeDetectorRef,
    private confirmationDialogService: ConfirmationDialogService,
    private contactService: ContactService,
    private globalMessageService: GlobalMessageService,
  ) {
    this.mainEmail = new ContactInfo();
  }

  ngOnInit() {
    this.originalMails = [...this.myemails];
    if (!isUndefined(this.myemails.find((email) => email.main == true))) {
      this.mainEmail = this.myemails.find((email) => email.main == true);
    }
  }

  add(email: string) {
    if (!this.editMode) {
      if (!isNil(this.contactId)) {
        this.contactService.checkContactInfo(this.contactId, email, 'EMAIL').subscribe((res) => {
          console.log(this.hasMain);
          if (res.alreadyExists == false) {
            this.addEmail.emit(email);
            let info: ContactInfo = new ContactInfo();
            info.value = email;
            if (this.myemails.length == 0) {
              this.hasMain ? (info.main = false) : (info.main = true);
              this.hasMain ? noop() : (this.mainEmail = info);
            } else info.main = false;
            isNil(this.myemails.find((info) => info.value == email)) ? this.myemails.push(info) : noop();
            this.newEmail = '';
          } else {
            console.log('exists');
            this.newEmail = '';
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Email already exists',
              'Error',
            );
          }
        });
      } else {
        this.addEmail.emit(email);
        let info: ContactInfo = new ContactInfo();
        info.value = email;
        if (this.myemails.length == 0) {
          this.hasMain ? (info.main = false) : (info.main = true);
          this.hasMain ? noop() : (this.mainEmail = info);
        } else info.main = false;
        isNil(this.myemails.find((info) => info.value == email)) ? this.myemails.push(info) : noop();
        this.emailsList.emit(this.myemails);
        this.newEmail = '';
      }
    } else {
      if (this.isMainMail) {
        this.mainEmail.value = email;
        this.isMainMail = false;
      }
      this.myemails[this.editIndex].value = email;
      this.editMode = false;
      this.newEmail = '';
    }
  }
  validateEmail() {
    this.showRequiredMessage = false;
    var re =
      /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    this.validmail = re.test(String(this.newEmail).toLowerCase());
    return re.test(String(this.newEmail).toLowerCase());
  }
  delete(index: number) {
    if (this.originalMails.find((doc) => doc.id == this.myemails[index].id)) {
      this.deletedMails.push(this.myemails[index].id);
    }
    if (this.myemails[index] == this.mainEmail) {
      this.myemails.splice(index, 1);
      if (this.myemails.length !== 0) {
        this.mainEmail = this.myemails[0];
        this.myemails[0].main = true;
      } else {
        this.mainEmail = null;
        this.showRequiredMessage = true;
      }
    } else {
      this.myemails.splice(index, 1);
    }
    this.emailsList.emit(this.myemails);
  }
  edit(oldEmail: string, index: number) {
    this.newEmail = oldEmail;
    this.editMode = true;
    this.editIndex = index;
    if (oldEmail === this.mainEmail.value) this.isMainMail = true;
  }
  selectEmail(email) {
    if (this.myemails.some((email) => email.main == true)) {
      email.main = true;
      this.mainEmail = email;
      this.myemails
        .filter((obj) => obj.value != email.value)
        .map((mail) => {
          mail.main = false;
          this.cd.detectChanges();
        });
    } else {
      if (!this.firstMainCheck && this.hasMain) {
        this.confirmationDialogService
          .displayConfirmModal('A private main mail already exists, do you want to override it ?')
          .subscribe(() => {
            this.firstMainCheck = true;
            email.main = true;
            this.mainEmail = email;
            this.myemails
              .filter((obj) => obj.value != email.value)
              .map((mail) => {
                mail.main = false;
                this.cd.detectChanges();
              });
          });
      } else {
        email.main = true;
        this.mainEmail = email;
        this.myemails
          .filter((obj) => obj.value != email.value)
          .map((mail) => {
            mail.main = false;
            this.cd.detectChanges();
          });
      }
    }
  }

  changeMainMail(i: number) {
    if (i != this.mainMailIndex) {
      this.myemails[i].main = true;
      this.myemails[this.mainMailIndex].main = false;
      this.mainMailIndex = i;
      this.mainMail = { ...this.myemails[i] };
    }
  }
}
@NgModule({
  declarations: [MailComponent],
  imports: [FormsModule, CommonModule, ButtonModule],
  exports: [MailComponent],
  // entryComponents: [MailComponent],
})
export class MailModule {}
