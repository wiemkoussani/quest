import { Component, Input, OnInit } from '@angular/core';
import { LoanConfiguration } from '../../../models/loan-configuration';
import { REVISIONS_LIST_CONFIG } from '../../../../utils/config/audits.config';
import { INTRO_CONFIG_FUNDRAISING, WindowConfigService, WindowService } from 'window-lib';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../../utils/components/revisions-list/revisions-list.component';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';
import { LoansService } from '../../../services/loans.service';
import { GlobalMessageService } from '../../../../utils/services/global-message.service';
import { LoanCategoryEnum } from '../../../models/LoanCategoryEnum';

@Component({
  selector: 'app-portfolio-loans-configuration',
  templateUrl: './portfolio-loans-configuration.component.html',
  styleUrls: ['./portfolio-loans-configuration.component.css'],
  providers: [LoansService],
})
export class PortfolioLoansConfigurationComponent extends AuditComponent implements OnInit {
  submitted: boolean;
  @Input() config: LoanConfiguration;
  @Input() parameters: any;
  receivableTypes: any;

  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private loansService: LoansService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedAuditService);
  }
  ngOnInit(): void {}

  viewHistory() {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: this.config, entityName: EntityAuditEnum.LOAN_CONFIG };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
  save() {
    this.submitted = true;
    if (
      isNil(this.config.receivableDefaultType) ||
      isNil(this.config.investementCashflowType) ||
      isNil(this.config.valuationCashflowType)
    )
      return;
    this.config.loanCategory = LoanCategoryEnum.PORTFOLIO;
    this.loansService.saveLoanConfiguration(this.config).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Configuration saved successfully',
        'Success',
      );
      this.closeEvent.emit();
    });
  }
}
