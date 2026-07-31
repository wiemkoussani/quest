import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { MenuItemConfig } from '../../../utils/models/menu-item-config';
import { ProfileFundComponent } from '../profile-fund/profile-fund.component';
import { FundMainTermsComponent } from '../fund-main-terms/fund-main-terms.component';
import { FundDatesComponent } from '../fund-dates/fund-dates.component';
import { FundFeesComponent } from '../fund-fees/fund-fees.component';
import { OverlapOtherFundsComponent } from '../overlap-other-funds/overlap-other-funds.component';
import { FundOverviewComponent } from '../fund-overview/fund-overview.component';
import { CustomSectionDetails, CustomTabView } from 'models-lib';
import { isNil } from 'lodash';
import { CustomDynamicTabViewComponent } from 'form-builder-lib';
import { Util } from 'window-lib';
import { Observable } from 'rxjs';
import { FundProfileService } from '../../services/fund-profile.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';
import { FundFiscalDataComponent } from '../fund-fiscal-data/fund-fiscal-data.component';

@Component({
  selector: 'app-fund-dashboard-container',
  templateUrl: './fund-dashboard-container.component.html',
  styleUrls: ['./fund-dashboard-container.component.css'],
})
export class FundDashboardContainerComponent implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  @Input() data: any;

  @Output() dataChangeEvent = new EventEmitter();
  @Output() spinnerLoading = new EventEmitter<any>();
  customSection: CustomSectionDetails;

  itemsMenu: MenuItem[] = [];
  loading: boolean = true;

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private renderer: Renderer2,
    private fundProfileService: FundProfileService,
    private featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
  ) {
    let fiscalDataLabel = '';
    this.translateService.get('FUND.FISCAL_DATA_TAB').subscribe((res) => {
      fiscalDataLabel = res;
    });
    this.itemsMenu = [
      // new MenuItemConfig('ProfileTab',translateData.FUND.OVERVIEW, false, this.featureToggleService.isVisible('FUND.OVERVIEW'), false, '', () =>this.createFundProfile()),
      new MenuItemConfig('OverviewTab', '', false, true, false, 'pi pi-home', () => this.insertFundOverviewComponent()),
      new MenuItemConfig('FundProfile', 'Fund Profile', false, true, false, '', () =>
        this.injectFundProfileComponent(),
      ),
      new MenuItemConfig('mainTermsTab', 'Main Terms', false, true, false, '', () => this.injectMainTerms()),
      new MenuItemConfig('FeesTab', 'Fees', false, true, false, '', () => this.injectFees()),
      new MenuItemConfig('DatesTAb', 'Dates', false, true, false, '', () => this.injectDates()),
      new MenuItemConfig('OtherlapOtherFundsTAb', 'Overlap other funds', false, true, false, '', () =>
        this.injectOverlapOtherFunds(),
      ),
      new MenuItemConfig(
        'FiscaldataTAb',
        fiscalDataLabel,
        false,
        this.featureToggleService.isVisible('FUND.FISCAL_DATA_TAB'),
        false,
        '',
        () => this.injectFiscalData(),
      ),
    ];
  }

  ngOnInit(): void {
    this.loading = true;
    try {
      this.addDynamicCustomTabViews();
      this.insertFundOverviewComponent();
    } catch (error) {
    } finally {
      this.loading = false;
      this.spinnerLoading.emit(false);
    }
  }

  private addDynamicCustomTabViews() {
    for (let tabView of this.customSection.customTabViews) {
      if (tabView.isDynamicTabView)
        this.itemsMenu.push(
          new MenuItemConfig('', tabView.tabViewName, false, true, false, '', () =>
            this.createCustomDynamicTabView(tabView),
          ),
        );
    }
  }
  async createCustomDynamicTabView(tabView: CustomTabView) {
    this.container.clear();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    let fund = await this.getFundFromSource(this.data.fund.id, this.data.revisionId).toPromise();
    const dynamicTabViewFactory = this.componentFactoryResolver.resolveComponentFactory(CustomDynamicTabViewComponent);
    const customDynamicTabViewComponent: ComponentRef<CustomDynamicTabViewComponent> = dynamicTabViewFactory.create(
      this.container.parentInjector,
    );
    customDynamicTabViewComponent.instance.data = {
      ...fund,
      readOnly: this.data.readOnly,
      audit: this.data.audit,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      customSectionName: this.customSection.sectionName,
      field: this.data.field,
      relatedToEntity: this.data?.relatedToEntity,
    };
    customDynamicTabViewComponent.instance.customTabView = tabView;

    this.container.insert(customDynamicTabViewComponent.hostView);
  }
  getFundFromSource(id: number, revisionId: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.fundProfileService.getFund(id);
    }
    return this.fundProfileService.getFundAtSpecificRevision(id, revisionId);
  }
  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }

  insertFundOverviewComponent() {
    this.container.clear();
    const fundOverviewfactory = this.componentFactoryResolver.resolveComponentFactory(FundOverviewComponent);
    const fundOverviewComponent = fundOverviewfactory.create(this.container.parentInjector);
    fundOverviewComponent.instance.data = this.data;
    this.container.insert(fundOverviewComponent.hostView);
  }

  injectFundProfileComponent() {
    this.container.clear();
    const fundProfilefactory = this.componentFactoryResolver.resolveComponentFactory(ProfileFundComponent);
    const fundProfileComponent = fundProfilefactory.create(this.container.parentInjector);
    fundProfileComponent.instance.data = this.data;
    fundProfileComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Fund Profile',
    );
    fundProfileComponent.instance.dataChangeEvent.subscribe((fund) => this.dataChangeEvent.emit(fund));
    this.container.insert(fundProfileComponent.hostView);
  }

  injectMainTerms() {
    this.container.clear();
    const fundMainTermsfactory = this.componentFactoryResolver.resolveComponentFactory(FundMainTermsComponent);
    const fundMainTermsComponent = fundMainTermsfactory.create(this.container.parentInjector);
    fundMainTermsComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Main Terms',
    );
    fundMainTermsComponent.instance.data = this.data;
    this.container.insert(fundMainTermsComponent.hostView);
  }

  injectOverlapOtherFunds() {
    this.container.clear();
    const overlapfactory = this.componentFactoryResolver.resolveComponentFactory(OverlapOtherFundsComponent);
    const overlapOtherFundsComponent = overlapfactory.create(this.container.parentInjector);
    overlapOtherFundsComponent.instance.data = this.data;
    this.container.insert(overlapOtherFundsComponent.hostView);
  }

  injectFees() {
    this.container.clear();
    const Feesfactory = this.componentFactoryResolver.resolveComponentFactory(FundFeesComponent);
    const fundFeesComponent = Feesfactory.create(this.container.parentInjector);
    fundFeesComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Fees',
    );
    fundFeesComponent.instance.data = this.data;
    this.container.insert(fundFeesComponent.hostView);
  }

  injectDates() {
    this.container.clear();
    const Datefactory = this.componentFactoryResolver.resolveComponentFactory(FundDatesComponent);
    const fundDatesComponent = Datefactory.create(this.container.parentInjector);
    fundDatesComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Dates',
    );
    fundDatesComponent.instance.data = this.data;
    fundDatesComponent.instance.dataChangeEvent.subscribe((fund) => this.dataChangeEvent.emit(fund));
    this.container.insert(fundDatesComponent.hostView);
  }
  injectFiscalData() {
    this.container.clear();
    const fiscalDatafactory = this.componentFactoryResolver.resolveComponentFactory(FundFiscalDataComponent);
    const fiscalDataComponent = fiscalDatafactory.create(this.container.parentInjector);
    fiscalDataComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'FUND.FISCAL_DATA_TAB',
    );
    fiscalDataComponent.instance.data = this.data;
    fiscalDataComponent.instance.dataChangeEvent.subscribe((fund) => this.dataChangeEvent.emit(fund));
    this.container.insert(fiscalDataComponent.hostView);
  }
}
