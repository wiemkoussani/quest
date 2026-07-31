import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { WindowConfigService, WindowService } from 'window-lib';
import { saveAs } from 'file-saver';
import { UploadService } from 'src/app/utils/services/upload.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GrantManagementService } from '../../services/grant-management.service';
import { AppConstants, DocumentPreviewComponent } from 'utils-lib';
import { FileUploader } from 'ng2-file-upload';
import { FtiGrant } from '../../models/FtiGrant';
@Component({
  selector: 'app-grant-order-upload',
  templateUrl: './grant-order-upload.component.html',
  styleUrls: ['./grant-order-upload.component.css'],
})
export class GrantOrderUploadComponent implements OnInit {
  @Input() data: any;

  @Output() onUploadFinished: EventEmitter<any> = new EventEmitter();
  @Output() onDocumentDelete = new EventEmitter<any>();
  stepStatus: string;
  desiredUnlockRequest: any;
  originalDocuments: any[] = [];
  uploadUrl: string = `${AppConstants.BASE_URL}/files/upload`;
  uploader: FileUploader = new FileUploader({ url: this.uploadUrl });
  grant: FtiGrant;
  imagePath: File;
  responseIconList = {
    FINISHED: 'fa fa-check response-item',
    REFUSED: 'fa fa-times response-item',
    PENDING: 'fa fa-refresh response-item',
  };
  responseClassMap = {
    FINISHED: 'check',
    REFUSED: 'times',
    PENDING: 'refresh',
  };
  response: string[] = [];
  displayDate = false;
  constructor(
    private globalMessageService: GlobalMessageService,
    private uploadService: UploadService,
    private windowService: WindowService,
    public featureToggleService: FeatureToggleService,
    private grantManagementService: GrantManagementService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit(): void {
    this.getCurrentStep();
    this.getGrantByUnlockRequestHistory();
  }

  getCurrentStep() {
    this.desiredUnlockRequest = this.data.datas.unlockRequestHistory.find(
      (item) => item.id === this.data.datas.requestId,
    );
    let currentStepsList: Array<any> = this.desiredUnlockRequest.steps.sort((a, b) =>
      Number(a.id) > Number(b.id) ? 1 : -1,
    );
    let currentStep = currentStepsList.find((step) => step.name === 'TRANSFER_ORDER_GENERATION');

    this.stepStatus = currentStep.processStepStateEnum;
    if (this.stepStatus) {
      this.response[0] = this.stepStatus;
    } else {
      this.response[0] = 'PENDING';
    }
    if (this.stepStatus != 'PENDING' && this.stepStatus) {
      this.displayDate = true;
    }
  }
  downloadFile(fileId, fileName) {
    this.uploadService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/pdf' });
      saveAs(data, fileName);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Document had been downloaded ",',
        'Success',
      );
    });
  }

  viewFile(id: number, name: string) {
    this.windowService
      .openWindowDeprecated(
        DocumentPreviewComponent,
        { id, name: `${name}.pdf` },
        this.windowConfigService.createConfig({ width: 1000, title: '' }, 'Preview'),
      )
      .then((editWindow) => {});
  }

  getGrantByUnlockRequestHistory() {
    this.grantManagementService.getGrantByUnlockRequest(this.desiredUnlockRequest.id).subscribe((grant) => {
      this.grant = grant;
    });
  }
}
