import { Component, OnInit, ViewChild, ViewContainerRef, ComponentFactoryResolver } from '@angular/core';
import { CapitalcallsComponent } from '../capitalcalls_and_destribution/capitalcalls.component';
import { CashflowsComponent } from '../cashflows/cashflows.component';
import { FundOverviewComponent } from '../overview/overview.component';
import { FundPortfolioComponent } from '../portfolio/portfolio.component';
import { FundProfileComponent } from '../profile/profile.component';
import { ShareholdingComponent } from '../shareholding/shareholding.component';
import { FundService } from '../../../shared/services/fund.service';
import { FundName } from '../../../shared/models/fund-name';
import { ProfileService } from '../../services/profile.service';
import { noop } from 'rxjs';
import { Window } from '../../../shared/components/window/component/window';

@Component({
  selector: 'app-fund-window',
  templateUrl: './fund-window.component.html',
  styleUrls: ['./fund-window.component.css'],
  styles: [
    `
      input {
        border: 1px solid #ccc;
      }
    `,
  ],
})
export class FundWindowComponent extends Window implements OnInit {
  @ViewChild('capitalcallsComponent', { read: ViewContainerRef, static: true })
  capitalcallsContainerRef: ViewContainerRef;
  @ViewChild('cashflowsComponent', { read: ViewContainerRef, static: true })
  cashflowsContainerRef: ViewContainerRef;
  @ViewChild('fundoverviewComponent', { read: ViewContainerRef, static: true })
  fundoverviewContainerRef: ViewContainerRef;
  @ViewChild('fundportfolioComponent', { read: ViewContainerRef, static: true })
  fundportfolioContainerRef: ViewContainerRef;
  @ViewChild('fundprofileComponent', { read: ViewContainerRef, static: true })
  fundprofileContainerRef: ViewContainerRef;
  @ViewChild('shareholdingComponent', { read: ViewContainerRef, static: true })
  shareholdingContainerRef: ViewContainerRef;
  fundProfileComponent: FundProfileComponent;
  shareholdingComponent: ShareholdingComponent;
  cashflowComponent: CashflowsComponent;
  fundPortfolioComponent: FundPortfolioComponent;
  overviewComponent: FundOverviewComponent;
  capitacallComponent: CapitalcallsComponent;
  selectedTabIndex: number = 0;
  text: any;
  rootViewContainer: any;
  filteredFunds: any[] = [];
  funds: FundName[] = [];
  fundProfile: any = {};
  injectionByViewMap: Map<number, any> = new Map();

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private fundService: FundService,
    private profileService: ProfileService,
  ) {
    super();
  }

  ngOnInit() {
    this.initializeMap();
    this.getFundPerformance();
    this.profileService.getFundsByInvestor().subscribe((res) => {
      this.funds = res['results'];
      this.setAutoCompleteField(res['results']);
    });
    this.insertComponent(this.fundoverviewContainerRef, FundOverviewComponent, this.overviewComponent);
  }

  setAutoCompleteField(funds) {
    funds
      .filter((fund) => fund.id == this.data.id)
      .map((selectedFund) => {
        this.text = selectedFund;
      });
  }

  initializeMap() {
    this.injectionByViewMap.set(0, {
      container: this.fundoverviewContainerRef,
      component: FundOverviewComponent,
      property: this.overviewComponent,
    });
    this.injectionByViewMap.set(1, {
      container: this.fundprofileContainerRef,
      component: FundProfileComponent,
      property: this.fundProfileComponent,
    });
    this.injectionByViewMap.set(2, {
      container: this.shareholdingContainerRef,
      component: ShareholdingComponent,
      property: this.shareholdingComponent,
    });
    this.injectionByViewMap.set(3, {
      container: this.capitalcallsContainerRef,
      component: CapitalcallsComponent,
      property: this.capitacallComponent,
    });
    this.injectionByViewMap.set(4, {
      container: this.fundportfolioContainerRef,
      component: FundPortfolioComponent,
      property: this.fundPortfolioComponent,
    });
    this.injectionByViewMap.set(5, {
      container: this.cashflowsContainerRef,
      component: CashflowsComponent,
      property: this.cashflowComponent,
    });
  }

  getFundPerformance() {
    this.fundService.getFundPerformance(this.data.id).subscribe((res) => {
      this.fundProfile = res;
    });
  }

  setRootViewContainerRef(viewContainerRef) {
    this.rootViewContainer = viewContainerRef;
  }

  search(event) {
    this.filteredFunds = [];
    this.funds
      .filter((fund) => fund.name.toLowerCase().includes(event.query.toLowerCase()))
      .map((filtredFund) => {
        this.filteredFunds.push(filtredFund);
      });
  }

  getFundDetails(event) {
    this.funds
      .filter((fund) => fund == event)
      .map((filteredFund) => {
        this.data.id = filteredFund.id;
      });
    this.getFundPerformance();
    this.clearAllViews();
    this.insertComponent(
      this.injectionByViewMap.get(this.selectedTabIndex).container,
      this.injectionByViewMap.get(this.selectedTabIndex).component,
      this.injectionByViewMap.get(this.selectedTabIndex).property,
    );
  }

  onTabChange(event) {
    this.selectedTabIndex = event.index;
    this.isEmptyContainer(this.injectionByViewMap.get(event.index).container)
      ? this.insertComponent(
          this.injectionByViewMap.get(event.index).container,
          this.injectionByViewMap.get(event.index).component,
          this.injectionByViewMap.get(event.index).property,
        )
      : noop();
  }

  isEmptyContainer(viewContainerRef: ViewContainerRef): boolean {
    return viewContainerRef.length == 0;
  }

  insertComponent(container: ViewContainerRef, injectedComponent, internalComponent) {
    this.setRootViewContainerRef(container);
    const componentfactory = this.componentFactoryResolver.resolveComponentFactory(injectedComponent);
    const component = componentfactory.create(this.rootViewContainer.parentInjector);
    internalComponent = component.instance;
    internalComponent.data = { fundId: this.data.id };
    this.rootViewContainer.insert(component.hostView);
  }

  clearAllViews() {
    this.fundoverviewContainerRef.clear();
    this.fundprofileContainerRef.clear();
    this.shareholdingContainerRef.clear();
    this.capitalcallsContainerRef.clear();
    this.fundportfolioContainerRef.clear();
    this.cashflowsContainerRef.clear();
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1150;
    options.height = 700;
    return options;
  }
}
