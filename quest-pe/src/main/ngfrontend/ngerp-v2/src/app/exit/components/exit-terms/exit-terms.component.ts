import {
  Component,
  OnInit,
  Input,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  Renderer2,
  ElementRef,
  ViewChildren,
  AfterViewInit,
} from '@angular/core';
import { SelectItem, MessageService } from 'primeng/api';
import { ExitTerm } from '../../models/exit-term';
import { ExitService } from '../../services/exit.service';
import { isNil } from 'lodash';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { Multiples } from '../../../pipeline/models/overview/multiples';
import { CONFIG } from '../../../../environments/overviewFieldsConfig';
import { OverviewFieldsState } from '../../../pipeline/models/overview-fields-state';
import { FinancialMetricSummaryComponent } from '../../../pipeline/components/deal-details/profile/financial-metric-summary/financial-metric-summary.component';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-exit-terms',
  templateUrl: './exit-terms.component.html',
  styleUrls: ['./exit-terms.component.css'],
})
export class ExitTermsComponent extends AuditComponent implements OnInit, AfterViewInit {
  @Input() deal: any;
  @ViewChild('MetricsAtEntry', { read: ViewContainerRef, static: true }) metricsContainer: ViewContainerRef;
  @ViewChildren('revision', { read: ViewContainerRef }) revisionModuleContainerRef: ViewContainerRef;
  exitTerm: ExitTerm = new ExitTerm();
  exitTypes: any[] = [];
  currencies: any[] = [];
  hasUpdateAccess: boolean = true;
  multiples: Multiples = new Multiples();
  invalidMultiplesSave: boolean = false;
  fieldSetsWithRelatedFields: any = {};
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();

  constructor(
    private exitService: ExitService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    private globalMessageService?: GlobalMessageService,
    private moduleLoadService?: ModuleLoadService,
    sharedService?: SharedAuditService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
    public featureToggleService?: FeatureToggleService,
  ) {
    super(sharedService);
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
  }
  async ngOnInit() {
    console.log(this.data);
    await this.exitService
      .exitTermParameter()
      .toPromise()
      .then((res) => {
        this.exitTypes = [...res.exitTypes];
        this.currencies = [...res.currencies];
      });
    await this.exitService
      .getExitTerm(this.deal.id)
      .toPromise()
      .then((res) => {
        if (res != null) {
          this.exitTerm = res;
          this.updateMultiplesEntity();
        }
      });
    this.injectMetricsComponent();
  }

  updateMultiplesEntity() {
    this.multiples.sales = this.exitTerm.sales;
    this.multiples.priceEarning = this.exitTerm.priceEarning;
    this.multiples.priceToBook = this.exitTerm.priceToBook;
    this.multiples.postmoneyEval = this.exitTerm.postmoneyEval;
    this.multiples.premoneyEval = this.exitTerm.premoneyEval;
    this.multiples.comments = this.exitTerm.multipleComment;
  }
  updateExitTermEntity() {
    this.exitTerm.sales = this.multiples.sales;
    this.exitTerm.priceEarning = this.multiples.priceEarning;
    this.exitTerm.priceToBook = this.multiples.priceToBook;
    this.exitTerm.postmoneyEval = this.multiples.postmoneyEval;
    this.exitTerm.premoneyEval = this.multiples.premoneyEval;
    this.exitTerm.multipleComment = this.multiples.comments;
  }
  updateMultiples(event) {
    this.multiples = event;
  }
  ngAfterViewInit() {
    this.insertRevisionModule();
  }

  saveTeam(invalidForm: boolean) {
    if (invalidForm || this.invalidMultiplesSave) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    let newExitTerm: ExitTerm = new ExitTerm();
    this.updateExitTermEntity();
    if (this.exitTerm.asOfDate != null) {
      newExitTerm.asOfDate = this.exitTerm.asOfDate;
    }
    newExitTerm.multipleSales = this.exitTerm.multipleSales;
    newExitTerm.netDebt = this.exitTerm.netDebt;
    newExitTerm.netEquity = this.exitTerm.netEquity;
    newExitTerm.netIncome = this.exitTerm.netIncome;
    newExitTerm.numberOfEmployees = this.exitTerm.numberOfEmployees;
    newExitTerm.postmoneyEval = this.exitTerm.postmoneyEval;
    newExitTerm.premoneyEval = this.exitTerm.premoneyEval;
    newExitTerm.priceEarning = this.exitTerm.priceEarning;
    newExitTerm.priceToBook = this.exitTerm.priceToBook;
    newExitTerm.salaries = this.exitTerm.salaries;
    newExitTerm.sales = this.exitTerm.sales;
    newExitTerm.totalAssets = this.exitTerm.totalAssets;
    newExitTerm.withholdingTax = this.exitTerm.withholdingTax;
    newExitTerm.id = this.exitTerm.id;
    newExitTerm.currency = this.exitTerm.currency;
    newExitTerm.exitType = this.exitTerm.exitType;
    newExitTerm.documents = this.exitTerm.documents;
    newExitTerm.multipleComment = this.exitTerm.multipleComment;
    newExitTerm.exitCharacteristics = this.exitTerm.exitCharacteristics;
    this.exitService.postExitTerm(this.deal.id, newExitTerm).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Info,
        'Exit Term saved ',
        'Confirmed',
      );
    });
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
  private insertRevisionModule() {
    var data = { entity: this.exitTerm, entityName: EntityAuditEnum.EXIT_TERM };
    this.moduleLoadService.loadModule(RevisionsListComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(RevisionsListComponent);
      const component = factory.create(this.revisionModuleContainerRef.parentInjector);
      component.instance.data = data;
      this.revisionModuleContainerRef.insert(component.hostView);
    });
  }
  injectMetricsComponent = () => {
    this.moduleLoadService.loadModule(FinancialMetricSummaryComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(FinancialMetricSummaryComponent);
      const metricComponent = factory.create(this.metricsContainer.parentInjector);
      metricComponent.instance.showCategories = true;
      metricComponent.instance.showMoreDetails = false;
      metricComponent.instance.fieldsetTitle = 'Financials at exit in (LCY)';
      metricComponent.instance.layout = '12';
      metricComponent.instance.company = { id: this.deal.company.id };
      this.metricsContainer.insert(metricComponent.hostView);
    });
  };
}
