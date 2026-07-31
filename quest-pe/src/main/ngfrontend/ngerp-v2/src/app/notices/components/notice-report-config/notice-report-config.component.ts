import {
  Component,
  OnInit,
  ViewContainerRef,
  ViewChild,
  ComponentFactoryResolver,
  ViewChildren,
  QueryList,
} from '@angular/core';
import { MailComponent } from 'src/app/utils/components/mail/mail.component';
import { Window } from 'window-lib';
import { ReportContact } from '../../models/report-contact';
import { ReportSignature } from '../../models/report-signature';
import { NoticeReportConfig } from '../../models/notice-report-config';
import { NoticesService } from '../../services/notices.service';
import { isNil } from 'lodash';
import { ContactInfo } from 'models-lib';

@Component({
  selector: 'app-notice-report-config',
  templateUrl: './notice-report-config.component.html',
  styleUrls: ['./notice-report-config.component.css'],
})
export class NoticeReportConfigComponent extends Window implements OnInit {
  @ViewChildren('email', { read: ViewContainerRef }) emailContainerRef: QueryList<ViewContainerRef>;
  emailComponent: MailComponent;
  contacts: ReportContact[] = [new ReportContact()];
  infoDetails: any;
  signatures: ReportSignature[] = [new ReportSignature()];
  reportConfig: NoticeReportConfig = new NoticeReportConfig();
  public tabs = [];
  constructor(private componentFactoryResolver: ComponentFactoryResolver, private noticesService: NoticesService) {
    super();
  }

  ngOnInit() {
    this.noticesService.getNoticeReportConfigById(this.data.fundId).subscribe((res) => {
      if (!isNil(res)) {
        console.log(res);
        this.reportConfig = res;
        this.contacts = this.reportConfig.contacts;
        this.signatures = this.reportConfig.signatures;
      }
    });
  }
  onSelectedPhone(phoneList: any, index) {
    this.contacts[index].phoneNumbersInfo = [...phoneList.phones];
  }
  addSectionSignature() {
    this.signatures.push(new ReportSignature());
  }
  addSectionContact() {
    this.contacts.push(new ReportContact());
  }

  deleteSignatureSection(index: number) {
    if (this.signatures.length > 1) {
      this.signatures.splice(index, 1);
    } else if (this.signatures.length == 1) this.signatures = [new ReportSignature()];
  }

  deleteContactSection(index: number) {
    if (this.contacts.length > 1) {
      this.contacts.splice(index, 1);
    } else if (this.contacts.length == 1) this.contacts = [new ReportContact()];
  }

  save() {
    this.contacts.map((contact) => {
      let emails = '';
      if (contact.emailsInfo.length != 0) {
        emails = contact.emailsInfo.map((email) => email.value).join('/');
      }
      contact.emails = emails;
    });
    this.contacts.map((contact) => {
      let phones = '';
      if (contact.phoneNumbersInfo.length != 0) {
        phones = contact.phoneNumbersInfo.map((phone) => phone.value).join('/');
      }
      contact.phoneNumbers = phones;
    });
    this.reportConfig.contacts = this.contacts;
    this.reportConfig.signatures = this.signatures;
    this.noticesService.saveNoticeReportConfig(this.reportConfig, this.data.fundId).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
  log(event) {
    console.log(event);
  }
}
