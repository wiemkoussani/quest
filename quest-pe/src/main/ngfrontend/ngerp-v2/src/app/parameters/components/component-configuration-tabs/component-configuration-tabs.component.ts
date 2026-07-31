import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver } from '@angular/core';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { ParametersConfigurationComponent } from './parameters-configuration/parameters-configuration.component';
import { Window } from 'window-lib';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { PositionService } from '../../../investment-cashflows/services/position.service';

@Component({
  selector: 'app-component-configuration-tabs',
  templateUrl: './component-configuration-tabs.component.html',
  styleUrls: ['./component-configuration-tabs.component.css'],
})
export class ComponentConfigurationTabsComponent extends Window implements OnInit {
  @ViewChild('CashflowConfiguration', { read: ViewContainerRef, static: true }) cashflowContainer: ViewContainerRef;
  @ViewChild('OverviewConfiguration', { read: ViewContainerRef, static: true }) overviewContainer: ViewContainerRef;
  @ViewChild('PositionConfiguration', { read: ViewContainerRef, static: true }) positionContainer: ViewContainerRef;
  @ViewChild('AboutTheCompanyConfiguration', { read: ViewContainerRef, static: true })
  aboutTheCompanyContainer: ViewContainerRef;
  @ViewChild('AboutDealConfiguration', { read: ViewContainerRef, static: true }) aboutDealContainer: ViewContainerRef;

  viewDisplayByIndex: Map<number, any> = new Map();

  ConfigurationType = {
    CASHFLOW: 'cashflow',
    POSITION: 'position',
    ABOUT_COMPANY: 'aboutCompany',
    ABOUT_DEAL: 'aboutDeal',
  };

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
    public positionService: PositionService,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
    this.viewDisplayByIndex.set(0, this.injectCashflowConfiguration);
    this.viewDisplayByIndex.set(1, this.injectAboutTheCompanyConfiguration);
    this.viewDisplayByIndex.set(2, this.injectAboutDealConfiguration);
    if (this.positionService.isPositionActive()) {
      this.viewDisplayByIndex.set(3, this.injectPositionConfiguration);
    }
  }

  ngOnInit() {
    this.injectCashflowConfiguration();
  }

  onTabChange(event) {
    this.viewDisplayByIndex.get(event.index)();
  }

  injectCashflowConfiguration = () => {
    this.cashflowContainer.detach();
    const cashflowConfigFactory = this.componentFactoryResolver.resolveComponentFactory(
      ParametersConfigurationComponent,
    );
    const cashflowConfigComponent = cashflowConfigFactory.create(this.cashflowContainer.parentInjector);

    cashflowConfigComponent.instance.overview = { type: this.ConfigurationType.CASHFLOW };
    cashflowConfigComponent.instance.data = { isOverview: false };
    cashflowConfigComponent.instance.closeEvent.subscribe(() => {
      this.closeEvent.emit();
    });

    this.cashflowContainer.insert(cashflowConfigComponent.hostView);
  };

  injectPositionConfiguration = () => {
    this.positionContainer.detach();
    const positionConfigFactory = this.componentFactoryResolver.resolveComponentFactory(
      ParametersConfigurationComponent,
    );
    const positionConfigComponent = positionConfigFactory.create(this.positionContainer.parentInjector);

    positionConfigComponent.instance.overview = { type: this.ConfigurationType.POSITION };
    positionConfigComponent.instance.data = { isOverview: false };
    positionConfigComponent.instance.closeEvent.subscribe(() => {
      this.closeEvent.emit();
    });

    this.positionContainer.insert(positionConfigComponent.hostView);
  };

  injectAboutTheCompanyConfiguration = () => {
    this.aboutTheCompanyContainer.detach();
    const aboutTheCompanyConfigFactory = this.componentFactoryResolver.resolveComponentFactory(
      ParametersConfigurationComponent,
    );
    const aboutTheCompanyConfigComponent = aboutTheCompanyConfigFactory.create(
      this.aboutTheCompanyContainer.parentInjector,
    );
    aboutTheCompanyConfigComponent.instance.overview = { type: this.ConfigurationType.ABOUT_COMPANY };
    aboutTheCompanyConfigComponent.instance.closeEvent.subscribe(() => {
      this.closeEvent.emit();
    });
    this.aboutTheCompanyContainer.insert(aboutTheCompanyConfigComponent.hostView);
  };

  injectAboutDealConfiguration = () => {
    this.aboutDealContainer.detach();
    const aboutDealConfigFactory = this.componentFactoryResolver.resolveComponentFactory(
      ParametersConfigurationComponent,
    );
    const aboutDealConfigComponent = aboutDealConfigFactory.create(this.aboutDealContainer.parentInjector);
    aboutDealConfigComponent.instance.overview = { type: this.ConfigurationType.ABOUT_DEAL };
    aboutDealConfigComponent.instance.closeEvent.subscribe(() => {
      this.closeEvent.emit();
    });
    this.aboutDealContainer.insert(aboutDealConfigComponent.hostView);
  };
}
