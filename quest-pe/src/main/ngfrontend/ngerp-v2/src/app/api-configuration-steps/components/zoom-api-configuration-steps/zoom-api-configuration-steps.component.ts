import { Component, OnInit } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Window } from 'window-lib';
import { ApiConfigurationStepsService } from '../../services/api-configuration-steps.service';
import { NotificationStatusEnum } from 'src/app/utils/models/NotificationStatusEnum';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-zoom-api-configuration-steps',
  templateUrl: './zoom-api-configuration-steps.component.html',
  styleUrls: ['./zoom-api-configuration-steps.component.css'],
})
export class ZoomApiConfigurationStepsComponent extends Window {
  activeIndex: number = 0;
  accountId: string;
  clientId: string;
  clientSecret: string;
  configName: string;
  submittedCredentialsStep: boolean = false;

  steps: MenuItem[] = [
    {
      label: 'App creation',
    },
    {
      label: 'App credentials',
    },
    {
      label: 'App information',
    },
    {
      label: 'Scopes',
    },
    {
      label: 'Activation',
    },
    {
      label: 'Done',
    },
  ];

  constructor(
    private apiConfigurationService: ApiConfigurationStepsService,
    private globalMessageService: GlobalMessageService,
  ) {
    super();
  }

  nextStep() {
    if (this.activeIndex === 1) {
      this.submittedCredentialsStep = true;
      const accountIdElem = document.getElementById('accountId');
      const clientIdElem = document.getElementById('clientId');
      const clientSecretElem = document.getElementById('clientSecret');

      if (!this.accountId) {
        accountIdElem.scrollIntoView({ behavior: 'smooth' });
        return;
      }
      if (!this.clientId) {
        clientIdElem.scrollIntoView({ behavior: 'smooth' });
        return;
      }
      if (!this.clientSecret) {
        clientSecretElem.scrollIntoView({ behavior: 'smooth' });
        return;
      }
    }
    if (this.activeIndex === 4) {
      const configNameElem = document.getElementById('configName');
      if (!this.configName) {
        configNameElem.scrollIntoView({ behavior: 'smooth' });
        return;
      }
    }
    if (this.activeIndex < this.steps.length - 1) {
      this.activeIndex++;
    }
  }

  previousStep() {
    if (this.activeIndex > 0) {
      this.activeIndex--;
    }
  }

  save() {
    const zoomCredentials = {
      accountId: this.accountId,
      clientId: this.clientId,
      clientSecret: this.clientSecret,
      configName: this.configName,
    };
    this.apiConfigurationService.saveZoomCredentials(zoomCredentials).subscribe((res) => {
      if (res.status && res.status == 'success') {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Successfully saved!',
          'Success',
        );
        this.closeWindow();
      } else {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Error while saving!',
          'Error',
        );
      }
    });
  }

  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }
}
