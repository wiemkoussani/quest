import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { NotificationStatusEnum, DealVisibility } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AddNewDealComponent } from 'company-deal-lib';
import { INVESTOR_DETAILS_CONFIG } from 'src/app/investors/investors.config';
import { RelatedDeals } from 'src/app/pipeline/models/related-deals';
import { COMPANY_DEAL_DIALOG_CONFIG } from 'src/app/pipeline/pipeline.config';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { ConfirmationDialogService, WindowConfigService, WindowService, INTRO_CONFIG_PORTFOLIO } from 'window-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { isNil } from 'lodash';
import { DealDetailsComponent } from '../../deal-details.component';
import { CompanyDealComponent } from '../company-deal/company-deal.component';
import { DEAL_DETAILS_CONFIG } from '../../../../../portfolio-company/portfolio-company.config';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { PermissionService } from '../../../../../utils/services/permission.service';

@Component({
  selector: 'app-related-deals',
  templateUrl: './related-deals.component.html',
  styleUrls: ['./related-deals.component.css'],
})
export class RelatedDealsComponent extends AuditComponent implements OnInit {
  relatedDeals: RelatedDeals = new RelatedDeals();
  deal: any;
  componentName: any;
  details: any;
  readOnly: boolean = false;

  constructor(
    public pipelineService: PipelineService,
    public featureToggleService: FeatureToggleService,
    public windowConfigService: WindowConfigService,
    public windowService: WindowService,
    public globalMessageService: GlobalMessageService,
    public overviewService: DealCompanyOverviewService,
    public confirmationDialogService: ConfirmationDialogService,
    public translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private permissionService: PermissionService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.getRelatedDeals();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  getRelatedDeals() {
    this.pipelineService.getRelatedDeals(this.deal.id).subscribe((res) => {
      this.relatedDeals = { ...res };
    });
  }

  addDeal() {
    let windowConf = { ...COMPANY_DEAL_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.addcrossdeal;
    let data: any = {
      dealId: this.deal.id,
      companySummary: this.deal.company,
      isRelatedDeal: true,
      isCompanyDeal: false,
      fromTaskOpportunity: false,
    };
    this.windowService
      .openWindow(
        AddNewDealComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_COMPANY_DEAL),
      )
      .then((companyDealWindow) => {
        companyDealWindow.onDataChange.subscribe((res) => {
          this.relatedDeals.deals.push(res);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Saved Deal",',
            'Success',
          );
        });
      });
  }
  addFollowOnDeal() {
    let data: any = {
      companyId: this.deal.company.id,
      company: this.deal.company,
      companySummary: this.deal.company,
      companyShortName: this.deal.company.shortName,
      isFollowOn: true,
      firstInvestmentEntity: this.deal.fund,
    };
    this.windowService
      .openWindowDeprecated(
        CompanyDealComponent,
        data,
        this.windowConfigService.createConfig(COMPANY_DEAL_DIALOG_CONFIG, this.componentName.ADD_FOLLOW_ON_DEAL),
      )
      .then((companyDealWindow) => {
        companyDealWindow.onDataChange.subscribe((res) => {
          /*  res.office = this.dealOverview.mainInformations.office;
          res.country = this.dealOverview.country;  */
          res.dealStatus = res.status;
          this.relatedDeals.followOnDeals.push(res);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Follow-On deal saved',
            'Success',
          );
        });
      });
  }
  async editDeal(deal) {
    let title = this.deal?.company.shortName;
    if (deal.investmentEntities.firstInvestment != null) {
      if (deal.investmentEntities.firstInvestment.investmentEntity != null) {
        title += `_${deal.investmentEntities.firstInvestment.investmentEntity.name}`;
      }
    }
    deal.operation = 'profile';
    deal.operationOrigin = 'pipeline';
    await this.overviewService
      .checkDealVisibility(deal.id)
      .toPromise()
      .then((res) => {
        deal.visibility = res.visibility;
      });
    if (deal.visibility == DealVisibility.NONE) {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to view details');
      return;
    }
    this.windowService
      .openWindowDeprecated(
        DealDetailsComponent,
        deal,
        this.windowConfigService.createConfig(INVESTOR_DETAILS_CONFIG, title),
      )
      .then((dealWindow) => {
        dealWindow.onClose.subscribe((res) => {
          this.getRelatedDeals();
        });
      });
  }
  hasUpdateOperationAccess(): boolean {
    return true;
  }

  getDealFund(deal: any) {
    let title = '';
    let investmentEntity = deal.investmentEntities;
    if (investmentEntity.firstInvestment?.investmentEntity?.name) {
      title = investmentEntity.firstInvestment?.investmentEntity?.name
        ? investmentEntity.firstInvestment?.investmentEntity?.name
        : '';
    }
    if (investmentEntity.coInvestments) {
      investmentEntity.coInvestments.forEach((investment) => {
        title += ` . ${investment?.investmentEntity?.name}`;
      });
    }
    if (title != '') {
      return title;
    }
    return this.details.FUND_NOT_SPECIFIED;
  }
  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }
}
