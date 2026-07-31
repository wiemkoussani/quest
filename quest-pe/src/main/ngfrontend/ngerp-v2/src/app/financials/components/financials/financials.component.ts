import { Component, ElementRef, Input, OnDestroy, OnInit, Renderer2, ViewChild, ViewContainerRef } from '@angular/core';
import { Subscription } from 'rxjs';
import { Financial } from '../../models/financial';
import { ConfirmationDialogService, DynamicWindowComponent, WindowConfigService, WindowService } from 'window-lib';
import { Parameter } from '../../models/parameter';
import { isNil } from 'lodash';
import { Table } from 'primeng/table';
import { FinancialService } from 'src/app/financials/services/financial.service';
import { AddFinancialComponent } from 'src/app/financials/components/financials/add-financial/add-financial.component';
import { FINANCIALS_DETAILS_CONFIG } from '../../financials.config';
import { AuditComponent, FilterService, MEDIUM } from 'utils-lib';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { CompanyDetails } from 'models-lib';
import { CompanyService } from 'src/app/company/services/company.service';
import { MetricTemplateInstanceListComponent } from 'src/app/deliverables/components/metric-template-instance-list/metric-template-instance-list.component';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { MetricTemplateInstance } from 'src/app/deliverables/models/MetricTemplateInstance';
import { AddMetricTemplateInstanceComponent } from 'src/app/deliverables/components/add-metric-template-instance/add-metric-template-instance.component';
import { MetricInstanceService } from 'src/app/deliverables/services/metric-instance.service';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-financials',
  templateUrl: './financials.component.html',
  styleUrls: ['./financials.component.css'],
})
export class FinancialsComponent extends AuditComponent implements OnInit, OnDestroy {
  @ViewChild('MetricsContainer', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  @ViewChild('financialsTable', { static: true }) table: Table;
  @Input() addedFinancial: Financial;
  @Input() close: boolean;
  @Input() deal: any;
  @Input() company: CompanyDetails = new CompanyDetails();
  hasUpdateAccess: boolean = true;
  subscription: Subscription;
  cols: any[];
  financialList: Financial[];
  financial: Financial;
  uploadOn: boolean = false;
  filterWord: string;
  filterFields: any[] = [
    'financialSector.value',
    'financialStatus.value',
    'financialType.value',
    'year',
    'currency.name',
  ];

  metricsListComponent: MetricTemplateInstanceListComponent;

  constructor(
    private translateService: TranslateService,
    private financialService: FinancialService,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    private pipelineService: PipelineService,
    private companyService: CompanyService,
    private moduleLoadService: ModuleLoadService,
    private metricInstanceService: MetricInstanceService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    console.log(this.data);
    this.insertFinancialsListComponent();
    this.getMetricRules();
    // if(!isNil(this.deal)){
    //   this.pipelineService.getDealById(this.deal.id).subscribe(
    //     res=>{
    //       this.deal={...res};
    //     }
    //   )
    // }else{
    //   this.companyService.getCompany(this.company.id).subscribe(
    //     res => {
    //       this.company={...res};
    //       this.company.sector=this.company.financialESGSector;
    //     }
    // );
    // }
    // this.subscription = this.financialService.getMessage().subscribe(fin => {
    //   this.addedFinancial = fin;
    //   let index = this.financialList.findIndex((financialDel: Financial) => this.addedFinancial.id == financialDel.id);
    //   if (index > -1) {
    //     this.financialList[index]=this.addedFinancial;
    //   }else{
    //     this.financialList.push(this.addedFinancial)
    //   }
    //   if(!isUndefined(this.table)){this.table.totalRecords=this.financialList.length;}
    // });
    // this.cols = [
    //   { field: 'financialSector.value', header: 'financial Sector', width: '100px' },
    //   { field: 'financialStatus.value', header: 'Status', width: '100px' },
    //   { field: 'consolidated', header: 'Consolidated', width: '95px' },
    //   { field: 'financialType.value', header: 'Type', width: '100px' },
    //   { field: 'year', header: 'Year', width: '53px' },
    //   { field: 'currency.name', header: 'Currency', width: '100px' }
    // ];
    // this.getFinancials();
  }

  /* new Component implementation */

  insertFinancialsListComponent() {
    this.moduleLoadService.loadModule(MetricTemplateInstanceListComponent).then(() => {
      const metricListFactory = this.moduleLoadService.cfr.resolveComponentFactory(MetricTemplateInstanceListComponent);
      const metricTemplateInstanceListComponent = metricListFactory.create(this.container.parentInjector);
      let data = { ...this.data, company: this.data.company, isGlobal: false };
      metricTemplateInstanceListComponent.instance.selectedCategory = 'Financial';
      metricTemplateInstanceListComponent.instance.data = data;
      metricTemplateInstanceListComponent.instance.entryField = false;
      metricTemplateInstanceListComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.metricsListComponent = metricTemplateInstanceListComponent.instance;
      this.container.insert(metricTemplateInstanceListComponent.hostView);
    });
  }

  addMetric() {
    let metric: MetricTemplateInstance = new MetricTemplateInstance();
    metric.company = this.company;
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = translation.ADD_NEW_METRIC;
    });

    let data = {
      metric,
      company: null,
      context: 'EDIT',
      relatedRule: this.data.relatedRule,
      isFinancialMetrics: true,
      forcedVisibility: this.data.forcedVisibility,
    };
    this.windowService
      .openWindowDeprecated(
        AddMetricTemplateInstanceComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, title),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe((res) => {
          this.metricsListComponent.ngOnInit();
        });
      });
  }

  getMetricRules() {
    this.metricInstanceService.getMetricRulesByCompany(this.data.company.id, null).subscribe((res) => {
      if (res != null) this.data.relatedRule = res.templatePeriods;
      this.data.forcedVisibility = res.forcedVisibilityRule;
    });
  }

  /* ##################### */
  getFinancials() {
    if (!isNil(this.deal)) {
      this.financialService.getAllgetFinancials(this.deal.id).subscribe((data) => {
        this.financialList = data;
      });
    } else {
      this.financialService.getCompanyFinancials(this.company.id).subscribe((data) => {
        this.financialList = data;
      });
    }
  }
  public addFinancial() {
    let financialTemp: Financial = new Financial();
    let par: Parameter;
    let company: any;
    company = !isNil(this.deal) ? this.deal.company : this.company;
    par = !isNil(company.sector) ? new Parameter(null, company.sector, true) : null;
    if (isNil(par)) {
      this.confirmationDialogService.displayAlertModal(
        'Financial sector is not defined yet. You cannot add a new financial.',
      );
    } else {
      financialTemp.financialSector = par;
      financialTemp.dealId = !isNil(this.deal) ? this.deal.id : null;
      financialTemp.companyId = !isNil(this.company) ? this.company.id : null;
      this.windowService
        .openWindowDeprecated(AddFinancialComponent, financialTemp, FINANCIALS_DETAILS_CONFIG)
        .then((addWindow) => {
          addWindow.onDataChange.subscribe(() => {
            this.getFinancials();
          });
        });
    }
  }


  deleteFinancial(financial: Financial) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Financial ?')
      .subscribe(() => {
        this.financialService.removeFinancial(financial.id).subscribe(() => {
          let index = this.financialList.findIndex((financialDel: Financial) => financial.id == financialDel.id);
          this.financialList.splice(index, 1);
          this.table.totalRecords = this.financialList.length;
        });
      });
  }
  windowParameters(): any {
    let options: any = {};
    options.width = 1400;
    options.height = 700;
    return options;
  }
  ngOnDestroy() {
    // this.subscription.unsubscribe();
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateFinancials: Financial[] = this.table.first != 0 ? this.financialList.slice(0, this.table.first) : [];
      let page: Financial[] = this.financialList.slice(this.table.first, this.table.first + 10);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateFinancials.push(entry);
      });
      this.table.value = duplicateFinancials;
      this.table.totalRecords = this.financialList.length;
    } else {
      this.table.value = this.financialList;
      this.table.totalRecords = this.financialList.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.financialList;
      this.table.totalRecords = this.financialList.length;
    }
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
}
