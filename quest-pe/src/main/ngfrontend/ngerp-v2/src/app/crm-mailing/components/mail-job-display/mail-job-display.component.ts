import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { MailJob } from '../../models/mailJob';
import { MailJobService } from '../../services/mail-job/mail-job.service';
import { TemplatePreviewComponent } from '../template-preview/template-preview.component';
import { WindowConfigService, WindowService } from 'window-lib';
import { DatePipe } from '@angular/common';
import { MEDIUM, X_SMALL, TableDirective } from 'utils-lib';
import { MassMailInfoDisplayComponent } from '../mass-mail-info-display/mass-mail-info-display.component';
import { SearchService } from 'src/app/utils/services/search.service';

@Component({
  selector: 'app-mail-job-display',
  templateUrl: './mail-job-display.component.html',
  styleUrls: ['./mail-job-display.component.css'],
})
export class MailJobDisplayComponent implements OnInit {
  mailJobs: MailJob[] = [];
  tableDirective: TableDirective;

  constructor(
    private mailJobService: MailJobService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private datePipe: DatePipe,
    private searchService: SearchService,
  ) {}

  @Output() closeEvent = new EventEmitter();

  ngOnInit(): void {
    this.loadJobs();
  }

  loadJobs() {
    this.mailJobService.getAllMailJobs().subscribe((mailJobs) => {
      this.mailJobs = mailJobs;
    });
  }

  preview(id: any) {
    this.windowService.openWindow(
      TemplatePreviewComponent,
      { templateId: id },
      this.windowConfigService.createConfig(X_SMALL, 'preview'),
    );
  }
  openMassMailInfoDisplay(jobId: number) {
    this.windowService.openWindow(
      MassMailInfoDisplayComponent,
      { jobId },
      this.windowConfigService.createConfig(MEDIUM, 'mass mail receivers'),
    );
  }
  closeWindow() {
    this.closeEvent.emit();
  }
}
