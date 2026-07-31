import { Component, OnInit } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import {Window} from "window-lib";
import { PowerBiService } from '../services/power-bi.service';

@Component({
  selector: 'app-power-bi-config',
  templateUrl: './power-bi-config.component.html',
  styleUrls: ['./power-bi-config.component.css']
})
export class PowerBiConfigComponent extends Window implements OnInit {
  // SDK Embed fields
  clientId: string;
  tenantID: string;
  secretValue: string;
  workspaceID: string;
  reportID: string;
  sdkSubmitted: boolean = false;

  // iFrame fields
  iframeUrl: string;
  iframeSubmitted: boolean = false;

  constructor(private powerBiService: PowerBiService, private globalMessageService: GlobalMessageService) { super(); }

  ngOnInit(): void {
    this.powerBiService.getSdkConfig().subscribe({
      next: (res) => {
        this.tenantID = res.tenantId || '';
        this.clientId = res.clientId || '';
        this.workspaceID = res.workspaceId || '';
        this.reportID = res.reportId || '';
      },
      error: () => {}
    });

    this.powerBiService.getIframeUrl().subscribe({
      next: (res) => this.iframeUrl = res.iframeUrl || '',
      error: () => this.iframeUrl = ''
    });
  }

  saveSdk(): void {
    this.sdkSubmitted = true;
    if (!this.clientId || !this.secretValue || !this.tenantID || !this.workspaceID || !this.reportID) {
      return;
    }
    const powerBiCredential = {
      tenantId: this.tenantID,
      clientId: this.clientId,
      secret: this.secretValue,
      workspaceId: this.workspaceID,
      reportId: this.reportID
    };
    this.powerBiService.configurePowerBiApi(powerBiCredential).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, 'SDK configuration saved!', 'Success');
      this.closeWindow();
    });
  }

  saveIframe(): void {
    this.iframeSubmitted = true;
    if (!this.iframeUrl) {
      return;
    }
    this.powerBiService.saveIframeUrl(this.iframeUrl).subscribe({
      next: () => {
        this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, 'iFrame configuration saved!', 'Success');
        this.closeWindow();
      },
      error: () => {
        this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, 'Failed to save iFrame URL.', 'Error');
      }
    });
  }

  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }
}