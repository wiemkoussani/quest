import { Component, OnInit, ViewChild } from '@angular/core';
import { InvestorsLoansConfigurationComponent } from './investors-loans-configuration/investors-loans-configuration.component';
import { PortfolioLoansConfigurationComponent } from './portfolio-loans-configuration/portfolio-loans-configuration.component';
import { LoanConfiguration } from '../../models/loan-configuration';
import { LoanParameters } from '../../models/loan-parameters';
import { LoansService } from '../../services/loans.service';
import { isNil } from 'lodash';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-loans-configuration',
  templateUrl: './loans-configuration.component.html',
  styleUrls: ['./loans-configuration.component.css'],
  providers: [LoansService],
})
export class LoansConfigurationComponent extends AuditComponent implements OnInit {
  @ViewChild(InvestorsLoansConfigurationComponent)
  investorLoansConfigurationComponent: InvestorsLoansConfigurationComponent;
  @ViewChild(PortfolioLoansConfigurationComponent)
  portfolioLoansConfigurationComponent: PortfolioLoansConfigurationComponent;

  isPortfolioSelectedTab = false;
  readonly portfolioLoansConfiguration: string = 'LOANS.PORTFOLIO_LOANS_CONFIGURATION';
  readonly portfolio: string = 'PORTFOLIO';
  readonly portfolioComponent: string = 'PortfolioLoansConfigurationComponent';
  readonly investorLoansConfiguration: string = 'LOANS.INVESTOR_LOANS_CONFIGURATION';
  readonly investors: string = 'INVESTORS';
  readonly investorsComponent: string = 'InvestorsLoansConfigurationComponent';

  submitted: boolean;
  config: LoanConfiguration[] = [];
  portfolioLoanConfig = new LoanConfiguration();
  investorsLoanConfig = new LoanConfiguration();
  parameters: LoanParameters = new LoanParameters();
  loansTranslateItems: any;
  constructor(
    private loansService: LoansService,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
  ) {
    super(sharedAuditService);
    this.translateService.get('LOANS').subscribe((res) => {
      this.loansTranslateItems = res;
    });
  }

  async ngOnInit() {
    this.parameters = await this.getParameters();
    this.initSelectedTab();
    await this.getLoansConfigurations();
  }
  async getLoansConfigurations() {
    let configuration = await this.getLoanConfiguration();
    for (const config of configuration) {
      this.config.push(Object.assign(new LoanConfiguration(), config));
    }
    this.portfolioLoanConfig =
      !isNil(this.config) && this.config.length > 0
        ? this.config.find((configuration: any) => configuration.loanCategory === this.portfolio)
        : new LoanConfiguration();
    this.investorsLoanConfig =
      !isNil(this.config) && this.config.length > 0
        ? this.config.find((configuration: any) => configuration.loanCategory === this.investors)
        : new LoanConfiguration();
  }

  async getLoanConfiguration() {
    if (isNil(this.data)) {
      let config = this.loansService.getLoanConfiguration().toPromise();
      return config.then();
    }
    return new LoanConfiguration();
  }

  async getParameters() {
    let parameters = this.loansService.getLoanParameters().toPromise();
    return parameters.then();
  }

  onTabChange(event) {
    switch (event.index) {
      case 0: {
        this.isPortfolioSelectedTab = true;
        break;
      }
      case 1: {
        this.isPortfolioSelectedTab = false;
        break;
      }
      default: {
        break;
      }
    }
  }

  save() {
    if (!this.isPortfolioSelectedTab) this.investorLoansConfigurationComponent.save();
    else this.portfolioLoansConfigurationComponent.save();
  }

  cancel() {
    this.closeEvent.emit();
  }

  private initSelectedTab() {
    this.isPortfolioSelectedTab = this.featureToggleService.isVisible(this.portfolioLoansConfiguration);
  }
}
