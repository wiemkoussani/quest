import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { MISSION_PDF_DIALOG_CONFIG, missionReportPDF } from 'src/app/mission-request/missionRequest.config';
import { Mission } from 'src/app/mission-request/models/Mission';
import { WindowConfigService, WindowService } from 'window-lib';
import { MissionReportPdfComponent } from '../../PDF-generating/mission-report-pdf/mission-report-pdf.component';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { NotificationService } from 'src/app/utils/services/notification.service';

@Component({
  selector: 'app-mission-report-feedback',
  templateUrl: './mission-report-feedback.component.html',
  styleUrls: ['./mission-report-feedback.component.css'],
})
export class MissionReportFeedbackComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  idCurrentUser: number;
  allowEdit: boolean = false;
  mission: Mission;
  constructor(
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private missionService: MissionService,
    private notificationService?: NotificationService,
  ) {}

  ngOnInit(): void {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (this.data.validator != null) {
      this.idCurrentUser == this.data.validator?.id ? (this.allowEdit = true) : (this.allowEdit = false);
    }
  }
  downloadMissionReport() {
    this.missionService.updateFeedback(this.data.id, this.data.feedback).subscribe((data: Mission) => {});
    var data: any = this.data;
    this.windowService
      .openWindowDeprecated(
        MissionReportPdfComponent,
        data,
        this.windowConfigService.createConfig(missionReportPDF, 'Mission Report'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.invokeMissionReportPDFComponent(data);
        });
      });
  }

  invokeMissionReportPDFComponent(mission) {
    var data: any = mission;
    this.windowService
      .openWindowDeprecated(
        MissionReportPdfComponent,
        data,
        this.windowConfigService.createConfig(MISSION_PDF_DIALOG_CONFIG, 'Mission Report'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {});
      });
  }
  cancel() {
    this.closeEvent.emit();
  }
}
