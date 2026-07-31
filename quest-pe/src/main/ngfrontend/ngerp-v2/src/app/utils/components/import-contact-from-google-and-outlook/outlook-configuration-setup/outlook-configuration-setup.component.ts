import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { ApiConfigurationStepsService } from '../../../../api-configuration-steps/services/api-configuration-steps.service';
import { OutlookContactService } from '../outlook-contact.service';
import { NotificationStatusEnum } from 'src/app/utils/models/NotificationStatusEnum';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
@Component({
  selector: 'app-outlook-configuration-setup',
  templateUrl: './outlook-configuration-setup.component.html',
  styleUrls: ['./outlook-configuration-setup.component.css'],
})
export class OutlookConfigurationSetupComponent extends Window {
  clientId: string;
  secretValue: string;
  tenantID: string;
  email: string;
  submitted: boolean = false;
  constructor(
    private globalMessageService: GlobalMessageService,
    private outlookContactService: OutlookContactService,
    private apiConfigurationService: ApiConfigurationStepsService,
  ) {
    super();
  }
  save() {
    this.submitted = true;
    const clientIdElem = document.getElementById('clientId');
    const secretValueElem = document.getElementById('secret');
    const tenantIdElem = document.getElementById('tenantID');
    const emailElem = document.getElementById('email');
    if (!this.clientId) {
      clientIdElem.scrollIntoView({ behavior: 'smooth' });
      return;
    }
    if (!this.tenantID) {
      tenantIdElem.scrollIntoView({ behavior: 'smooth' });
      return;
    }
    if (!this.email) {
      emailElem.scrollIntoView({ behavior: 'smooth' });
      return;
    }
    if (!this.secretValue) {
      secretValueElem.scrollIntoView({ behavior: 'smooth' });
      return;
    }
    const microsoftCredential = {
      clientId: this.clientId,
      tenantId: this.tenantID,
      username: this.email,
      secret: this.secretValue,
    };
    this.outlookContactService.configureMicrosoftApi(microsoftCredential).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Import configuration saved successfully',
        'Success',
      );
      this.dataChangeEvent.emit();
      this.closeWindow();
    }),
      (error) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Import configuration save failed',
          'Error',
        );
      };
  }
  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }
}
