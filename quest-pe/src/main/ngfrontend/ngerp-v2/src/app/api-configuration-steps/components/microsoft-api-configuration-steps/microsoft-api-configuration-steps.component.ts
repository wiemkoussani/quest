import { Component, OnInit } from '@angular/core';
import { ApiConfigurationStepsService } from '../../services/api-configuration-steps.service';
import { Window } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-microsoft-api-configuration-steps',
  templateUrl: './microsoft-api-configuration-steps.component.html',
  styleUrls: ['./microsoft-api-configuration-steps.component.css'],
})
export class MicrosoftApiConfigurationStepsComponent extends Window {
  clientId: string;
  secretValue: string;
  tenantID: string;
  email: string;
  configName: string;
  submitted: boolean = false;

  constructor(
    private apiConfigurationService: ApiConfigurationStepsService,
    private globalMessageService: GlobalMessageService,
  ) {
    super();
  }

  save() {
    this.submitted = true;
    const clientIdElem = document.getElementById('clientId');
    const secretValueElem = document.getElementById('secret');
    const tenantIdElem = document.getElementById('tenantID');
    const emailElem = document.getElementById('email');
    const configNameElem = document.getElementById('configName');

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
    if (!this.configName) {
      configNameElem.scrollIntoView({ behavior: 'smooth' });
      return;
    }
    const microsoftCredential = {
      clientId: this.clientId,
      tenantId: this.tenantID,
      username: this.email,
      secret: this.secretValue,
      configName: this.configName,
    };
    // this.apiConfigurationService.configureMicrosoftApi(microsoftCredential).subscribe((res) => {
    //   this.globalMessageService.customNotificationPopupGenerator(
    //     NotificationStatusEnum.Success,
    //     'Configuration successfully saved!',
    //     'Success',
    //   );
    //   this.closeWindow();
    // });
    this.apiConfigurationService.saveMicrosoftCredentials(microsoftCredential).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Configuration successfully saved!',
        'Success',
      );
      this.closeWindow();
    });
  }

  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }
}
