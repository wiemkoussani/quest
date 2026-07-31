import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { INTRO_CONFIG_FUNDRAISING, WindowConfigService, WindowService } from 'window-lib';
import { PasswordPolicySettings } from '../../models/password-policy-settings';
import { PasswordPolicySettingsService } from '../../services/password-policy-settings.service';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { ParametersService } from '../../services/parameters.service';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-password-policy',
  templateUrl: './password-policy.component.html',
  styleUrls: ['./password-policy.component.css'],
})
export class PasswordPolicyComponent extends AuditComponent implements OnInit {
  passwordPolicySettings: PasswordPolicySettings = new PasswordPolicySettings();
  translationData: any;
  @Input() data: any;

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private passwordPolicySettingsService: PasswordPolicySettingsService,
    private globalMessageService: GlobalMessageService,
    private parametersService: ParametersService,
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.translateService.get('PASSWORD_POLICY').subscribe((res) => {
      this.translationData = res;
    });
  }

  ngOnInit(): void {
    if (this.isAuditMode()) {
      this.passwordPolicySettings = this.data.entity;
    } else {
      this.getCurrentPasswordPolicySettings();
    }
  }

  isAuditMode() {
    return this.data != null && this.data.readOnly;
  }

  getCurrentPasswordPolicySettings() {
    this.passwordPolicySettingsService.getPasswordPolicySettings().subscribe((res) => {
      if (res != null) this.passwordPolicySettings = res;
    });
  }

  savePasswordPolicySettings() {
    this.passwordPolicySettingsService.savePasswordPolicySettings(this.passwordPolicySettings).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        this.translationData.SETTINGS_SAVED_SUCCESSFULLY,
        'Success',
      );
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  viewHistory(passwordPolicySettings?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: passwordPolicySettings, entityName: EntityAuditEnum.PASSWORD_POLICY_SETTINGS };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
}
