import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { EntityAuditEnum, ContactInfo, EntityEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { isNil } from 'lodash';
import { ContactService } from '../../services/contact.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'src/app/utils/models/NotificationStatusEnum';
import { NotificationTypeEnum } from 'src/app/utils/models/NotificationTypeEnum';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-other-emails',
  templateUrl: './other-emails.component.html',
  styleUrls: ['./other-emails.component.css'],
})
export class OtherEmailsComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  emails = [];
  contactInfo!: any;
  deletedEmails: any[] = [];
  emailTypes: any[] = [];
  submitted: boolean = false;
  alreadyExists: boolean = false;

  isEmailValid: boolean = true;
  emailRegex = /^[a-z0-9._%+-À-ÖØ-öø-ÿ]+@[a-z0-9.-À-ÖØ-öø-ÿ]+\.[a-z]{2,4}$/i;

  constructor(
    public featureToggleService: FeatureToggleService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private translateService: TranslateService,
    private contactService: ContactService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    if (this.data != undefined) {
      this.emails = this.data.otherEmails;
      this.emailTypes = this.data.emailTypes;
      this.emails.forEach((email) => {
        email.alreadyExists = false;
      });
    }
  }

  /*  edit(info) {
    let window: any;
    const data = {
      info: info,
      label: "Email",
    };
    this.windowService
      .openWindow(
        AddOtherDetailsComponent,
        data,
        this.windowConfigService.createConfig(SMALL, "Edit " + this.data.label)
      )
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          window.close();
          this.refresh(res);
        });
      });
  }*/
  refresh(other?) {
    let index = this.emails.findIndex((c) => c.id == other.info.id);
    this.emails[index] = other.info;
  }
  cancel() {
    this.closeEvent.emit();
  }
  remove(email, i) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this email ?').subscribe(() => {
      if (email.id != null) {
        this.deletedEmails.push(email.id);
      }
      this.emails.splice(this.emails.indexOf(email), 1);
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Delete,
        EntityEnum.EMAIL,
      );
    });
  }

  viewHistory(info?) {
    let title = 'Revisions';
    let data = { entity: info, label: this.data.label };
    data['entityName'] = EntityAuditEnum.EMAIL;
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }
  add() {
    let contactInfo = new ContactInfo('EMAIL');
    this.emails.push(contactInfo);
  }
  save() {
    const existingEmail = this.emails.find((element) => element.alreadyExists === true);
    if (existingEmail) {
      this.translateService.get('USER_MANAGER').subscribe((translation) => {
        this.confirmationDialogService.displayAlertModal(`${translation.EMAIL_EXIST} : ${existingEmail.value}`);
      });
    } else if (!this.isEmailValid) {
      this.translateService.get('USER_MANAGER').subscribe((translation) => {
        this.confirmationDialogService.displayAlertModal(translation.EMAIL_REQUIRED);
      });
    } else {
      this.submitted = true;
      for (let email of this.emails) {
        if (isNil(email.value) || email.value === '' || email.value.trim() === '') return;
      }

      let newEmails = this.emails.map((item) => {
        delete item.alreadyExists;
        return item;
      });

      let otherDetailsToSave = {
        emails: newEmails,
        deletedEmails: this.deletedEmails,
      };
      console.log(newEmails);
      this.dataChangeEvent.emit(otherDetailsToSave);
    }
  }

  validateEmail(email, index) {
    if (email.value != null) {
      if (email.value.length > 0) {
        this.contactService.testMailValidation(email.value).subscribe((res) => {
          this.alreadyExists = res.alreadyExists;
        });
        this.validateEmailRegex(email.value);
      }
    }
  }

  validateEmailRegex(email: string) {
    this.isEmailValid = this.emailRegex.test(email);
  }
}
