import { Component, OnInit, ViewContainerRef, ViewChild, ComponentFactoryResolver } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Window } from 'window-lib';
import { MetricRulesComponent } from '../metric-rules/metric-rules.component';
import { TemplateMatchingListComponent } from '../template-matcher/template-matching-list/template-matching-list.component';
import { DeliverableComparatorComponent } from '../comparator/deliverable-comparator.component';
import { CompanyProfileMetricConfigComponent } from 'src/app/profile/components/company-profile-metric-config/company-profile-metric-config.component';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { MetricRulesListComponent } from '../metric-rules-list/metric-rules-list.component';
import { CrossFormulaListComponent } from '../templates/cross-formula-list/cross-formula-list.component';
import { InvestorPortalConfigComponent } from '../investor-portal-config/investor-portal-config.component';
import { TemplateGroupsComponent } from '../template-groups/template-groups.component';
import { TemplateAffectationRulesComponent } from '../template-affectation-rules/template-affectation-rules.component';
import { DefaultTemplateAffectationComponent } from '../../default-template-affectation/default-template-affectation.component';
import { TemplateAffectationComponent } from '../template-affectation/template-affectation.component';

@Component({
  selector: 'app-metric-global-config',
  templateUrl: './metric-global-config.component.html',
  styleUrls: ['./metric-global-config.component.css'],
})
export class MetricGlobalConfigComponent extends Window implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  LoadViewByIndexMap: Map<number, any> = new Map();

  items: MenuItem[] = [
    {
      label: 'Cross Formula',
      icon: '',
      command: (event) => {
        this.onTabChange(4);
      },
    },
    {
      label: 'Investor Portal',
      icon: '',
      command: (event) => {
        this.onTabChange(5);
      },
    },
    {
      label: 'Template Groups',
      icon: '',
      command: (event) => {
        this.onTabChange(6);
      },
    },
    {
      label: 'Template Affectation Rules',
      icon: '',
      command: (event) => {
        this.onTabChange(7);
      },
    },
  ];

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
  ) {
    super();
    this.LoadViewByIndexMap.set(0, this.insertCompanyProfileMetricConfigComponent);
    this.LoadViewByIndexMap.set(1, this.insertMetricRulesComponent);
    this.LoadViewByIndexMap.set(2, this.insertTemplateMatchingListComponent);
    this.LoadViewByIndexMap.set(3, this.insertDeliverableComparatorComponent);
    this.LoadViewByIndexMap.set(4, this.insertCrossFormulaListComponent);
    this.LoadViewByIndexMap.set(5, this.insertInvestorPortalComponent);
    this.LoadViewByIndexMap.set(6, this.insertTemplateGroupsComponent);
    this.LoadViewByIndexMap.set(7, this.insertTemplateAffectationRulesComponent);
  }

  ngOnInit() {
    this.items[0].styleClass = 'selectedMenu';
    this.insertCrossFormulaListComponent();
  }

  onTabChange(event) {
    this.setSelectedStyleClass(event);
    this.container.clear();
    this.LoadViewByIndexMap.get(event)();
  }

  setSelectedStyleClass(rank: number) {
    this.items.map((item) => {
      this.items.indexOf(item) == rank ? (item.styleClass = 'selectedMenu') : (item.styleClass = '');
    });
  }

  insertCompanyProfileMetricConfigComponent = () => {
    this.moduleLoadService.loadModule(CompanyProfileMetricConfigComponent).then(() => {
      const companyProfileMetricConfigFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        CompanyProfileMetricConfigComponent,
      );
      const companyProfileMetricConfigComponent = companyProfileMetricConfigFactory.create(
        this.container.parentInjector,
      );
      this.container.insert(companyProfileMetricConfigComponent.hostView);
    });
  };
  insertMetricRulesComponent = () => {
    this.moduleLoadService.loadModule(MetricRulesListComponent).then(() => {
      const metricRulesFactory = this.moduleLoadService.cfr.resolveComponentFactory(MetricRulesListComponent);
      const metricRulesFactoryComponent = metricRulesFactory.create(this.container.parentInjector);
      this.container.insert(metricRulesFactoryComponent.hostView);
    });
  };

  insertTemplateMatchingListComponent = () => {
    const factory = this.componentFactoryResolver.resolveComponentFactory(TemplateMatchingListComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = {};
    this.container.insert(component.hostView);
  };

  insertDeliverableComparatorComponent = () => {
    const factory = this.componentFactoryResolver.resolveComponentFactory(DeliverableComparatorComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = {};
    this.container.insert(component.hostView);
  };

  insertCrossFormulaListComponent = () => {
    const factory = this.componentFactoryResolver.resolveComponentFactory(CrossFormulaListComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = {};
    this.container.insert(component.hostView);
  };
  insertInvestorPortalComponent = () => {
    const factory = this.componentFactoryResolver.resolveComponentFactory(InvestorPortalConfigComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = {};
    this.container.insert(component.hostView);
  };

  insertTemplateGroupsComponent = () => {
    const factory = this.componentFactoryResolver.resolveComponentFactory(TemplateGroupsComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = {};
    this.container.insert(component.hostView);
  };

  insertTemplateAffectationRulesComponent = () => {
    const factory = this.componentFactoryResolver.resolveComponentFactory(TemplateAffectationComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = {};
    this.container.insert(component.hostView);
  };
}
