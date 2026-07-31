import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver } from '@angular/core';
import { ActivatedRouteSnapshot, ActivatedRoute } from '@angular/router';
import { DealDetailsComponent } from 'src/app/pipeline/components/deal-details/deal-details.component';
import { INVESTOR_DETAILS_CONFIG } from 'src/app/investors/investors.config';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { HomeComponent } from '../../../core/home/home.component';
import { DealVisibility } from 'models-lib';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-workflow-deal',
  templateUrl: './workflow-deal.component.html',
  styleUrls: ['./workflow-deal.component.css'],
})
export class WorkflowDealComponent implements OnInit {
  @ViewChild('dealDetails', { read: ViewContainerRef, static: true }) component: ViewContainerRef;
  @ViewChild('homeComponent', { read: ViewContainerRef, static: true }) homeComponent: ViewContainerRef;
  dealId: number;
  details: any;

  constructor(
    private translateService: TranslateService,
    private route: ActivatedRoute,
    private pipelineService: PipelineService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private cfr: ComponentFactoryResolver,
    private overviewService: DealCompanyOverviewService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  ngOnInit() {
    this.injectHomeComponent();
    let snapshot: ActivatedRouteSnapshot = this.route.snapshot;
    this.dealId = snapshot.queryParams['id'];
    this.pipelineService.getDealById(this.dealId).subscribe(async (res) => {
      this.windowService.setViewContainer(this.component);
      let deal = { ...res };
      let title = `${deal.company.shortName}_${deal.fund.name}`;
      deal.operation = 'profile';
      await this.overviewService
        .checkDealVisibility(deal.id)
        .toPromise()
        .then((res) => {
          deal.visibility = res.visibility;
        });
      if (deal.visibility == DealVisibility.NONE) {
        this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
        return;
      }
      this.windowService.openWindowDeprecated(
        DealDetailsComponent,
        deal,
        this.windowConfigService.createConfig(INVESTOR_DETAILS_CONFIG, title),
      );
    });
  }

  injectHomeComponent() {
    const homefactory = this.cfr.resolveComponentFactory(HomeComponent);
    const homeComponent = homefactory.create(this.homeComponent.parentInjector);
    this.homeComponent.insert(homeComponent.hostView);
  }
}
