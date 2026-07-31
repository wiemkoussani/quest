import {
  Component,
  OnInit,
  Input,
  ViewChild,
  ViewContainerRef,
  Renderer2,
  ElementRef,
  AfterViewInit,
} from '@angular/core';
import { ExitOutlookComponent } from '../../../../exit/components/exit-outlook/exit-outlook.component';
import { ExitTermsComponent } from '../../../../exit/components/exit-terms/exit-terms.component';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { CashflowsListComponent } from 'src/app/investment-cashflows/components/cashflows-list/cashflows-list.component';
import { CashflowsService } from 'src/app/fund/services/cashflows.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { CustomSectionDetails } from 'models-lib';

@Component({
  selector: 'app-exit',
  templateUrl: './exit.component.html',
  styleUrls: ['./exit.component.css'],
})
export class ExitComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('OutlookComponent', { read: ViewContainerRef, static: false }) outlookComponentRef: ViewContainerRef;
  @ViewChild('TermsComponent', { read: ViewContainerRef, static: false }) termsComponentRef: ViewContainerRef;
  hasUpdateAccess: boolean = true;
  customSection: CustomSectionDetails;
  componentDisplayFnByIndex: Map<number, any> = new Map();

  constructor(
    private moduleLoadService: ModuleLoadService,
    private featureToggleService: FeatureToggleService,
    private cashflowsService: CashflowsService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.componentDisplayFnByIndex.set(0, this.insertExitOutlookComponent);
    this.componentDisplayFnByIndex.set(1, this.insertExitTermsComponent);
  }

  ngOnInit() {}
  ngAfterViewInit() {
    this.insertExitOutlookComponent();
  }
  activeIndex = 0;

  onTabChange(event: any) {
    this.activeIndex = event.index;

    setTimeout(() => {
      this.componentDisplayFnByIndex.get(event.index)();
    });
  }

  insertExitOutlookComponent = () => {
    this.outlookComponentRef.detach();
    this.moduleLoadService.loadModule(ExitOutlookComponent).then(() => {
      const outlookFactory = this.moduleLoadService.cfr.resolveComponentFactory(ExitOutlookComponent);
      const exitOutlookComponent = outlookFactory.create(this.outlookComponentRef.parentInjector);
      exitOutlookComponent.instance.data = { ...this.data, deal: this.data.deal };
      exitOutlookComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      exitOutlookComponent.instance.customTabView = this.customSection.customTabViews.find(
        (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Exit',
      );
      this.outlookComponentRef.insert(exitOutlookComponent.hostView);
    });
  };

  insertExitTermsComponent = () => {
    this.termsComponentRef.detach();
    if (this.featureToggleService.isApplicable('EXIT_TERMS_MODE.CASHFLOW_LIST')) {
      this.moduleLoadService.loadModule(CashflowsListComponent).then(() => {
        let investmentCashflowTypes = [];
        this.cashflowsService
          .getParameters()
          .toPromise()
          .then((res) => {
            investmentCashflowTypes = res['investmentCashflowType'];
            const investmentCashflowsFactory =
              this.moduleLoadService.cfr.resolveComponentFactory(CashflowsListComponent);
            const investmentCashflowsComponent = investmentCashflowsFactory.create(
              this.termsComponentRef.parentInjector,
            );
            let data: any = {
              fund: this.data.deal.fund,
              company: this.data.deal.company,
              dealRelated: true,
              isGlobal: false,
              exitTermsRelated: true,
              hasUpdateAccess: this.hasUpdateAccess,
              investmentCashflowTypes,
            };
            investmentCashflowsComponent.instance.data = data;
            investmentCashflowsComponent.instance.cashflows = [];
            this.termsComponentRef.insert(investmentCashflowsComponent.hostView);
          });
      });
    } else if (this.featureToggleService.isApplicable('EXIT_TERMS_MODE.EXIT_TERMS')) {
      this.moduleLoadService.loadModule(ExitTermsComponent).then(() => {
        console.log('exit');
        const termFactory = this.moduleLoadService.cfr.resolveComponentFactory(ExitTermsComponent);
        const exitTermsComponent = termFactory.create(this.termsComponentRef.parentInjector);
        exitTermsComponent.instance.deal = this.data.deal;
        exitTermsComponent.instance.overviewFieldsState = this.data.overviewFieldsState;
        exitTermsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
        this.termsComponentRef.insert(exitTermsComponent.hostView);
      });
    }
  };
}
