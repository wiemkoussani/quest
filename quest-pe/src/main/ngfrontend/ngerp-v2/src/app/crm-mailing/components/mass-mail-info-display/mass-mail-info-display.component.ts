import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { MailJobService } from '../../services/mail-job/mail-job.service';
import { MassMailInfo } from '../../models/massMailInfo';
import { WindowConfigService, WindowService } from 'window-lib';
import { TemplatePreviewComponent } from '../template-preview/template-preview.component';
import { LARGE, X_SMALL } from 'utils-lib';
import { MailJob } from '../../models/mailJob';
import { ContactDetailsComponent } from 'src/app/crm-contact/components/contact-details/contact-details.component';
import { ContactService } from 'src/app/crm-contact/services/contact.service';

@Component({
  selector: 'app-mass-mail-info-display',
  templateUrl: './mass-mail-info-display.component.html',
  styleUrls: ['./mass-mail-info-display.component.css'],
})
export class MassMailInfoDisplayComponent implements OnInit {
  massMailInfoList: MassMailInfo[] = [];
  mailJob: MailJob;
  templateId: number;
  totalRecords: number;
  constructor(
    private mailJobService: MailJobService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private contactService: ContactService,
  ) {}

  @Input() data: any;
  @Output() closeEvent = new EventEmitter();

  ngOnInit(): void {
    this.mailJobService.getMailJobById(this.data.jobId).subscribe((job) => {
      this.mailJob = job;
      this.templateId = this.mailJob.templateId;
    });
    this.loadMassMailInfo(this.data.jobId);
  }

  loadMassMailInfo(jobId: number) {
    this.mailJobService.getMassMailInfoByJob(jobId).subscribe((massMailInfoList) => {
      this.massMailInfoList = massMailInfoList;
    });
  }
  preview(contactId: any) {
    this.windowService.openWindow(
      TemplatePreviewComponent,
      { templateId: this.templateId, contactId },
      this.windowConfigService.createConfig(X_SMALL, 'preview'),
    );
  }
  openContactInfo(contactId: number) {
    this.contactService.getContactById(contactId).subscribe((contact) => {
      this.windowService.openWindow(
        ContactDetailsComponent,
        contact,
        this.windowConfigService.createConfig(LARGE, 'mass mail receivers'),
      );
    });
  }
  closeWindow() {
    this.closeEvent.emit();
  }
}
