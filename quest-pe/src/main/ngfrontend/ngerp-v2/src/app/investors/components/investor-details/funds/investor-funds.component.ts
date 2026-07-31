import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { FundsSummaryComponent } from './summary/funds-summary.component';
import { FundsVehiclesComponent } from './vehicules/funds-vehicles.component';
import { BankAccountsComponent } from './bank-accounts/bank-accounts.component';
import { InvestorFundsTabs } from '../../../models/InvestorEnum';

@Component({
  selector: 'investor-funds',
  templateUrl: './investor-funds.component.html',
  styleUrls: ['./investor-funds.component.css'],
})
export class InvestorFundsComponent implements OnInit {
  id: number;
  @ViewChild('summaryComponent', { read: ViewContainerRef, static: true }) summaryComponentContainer: ViewContainerRef;
  @ViewChild('vehiclesComponent', { read: ViewContainerRef, static: true })
  vehiclesComponentContainer: ViewContainerRef;
  @ViewChild('bankAccountsComponent', { read: ViewContainerRef, static: true })
  bankAccountsComponentContainer: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();
  hasUpdateAccess: boolean;
  data: any;
  constructor(private componentFactoryResolver: ComponentFactoryResolver) {}

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(InvestorFundsTabs.SUMMARY);
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(InvestorFundsTabs.SUMMARY, {
      component: FundsSummaryComponent,
      container: this.summaryComponentContainer,
    });
    this.tabConfigMap.set(InvestorFundsTabs.BANK_ACCOUNTS, {
      component: BankAccountsComponent,
      container: this.bankAccountsComponentContainer,
    });
  }

  createComponent(tab) {
    this.tabConfigMap.get(tab).container.clear();
    const componentRef = this.tabConfigMap
      .get(tab)
      .container.createComponent(
        this.componentFactoryResolver.resolveComponentFactory(this.tabConfigMap.get(tab).component),
      );
    componentRef.instance.id = this.id;
    componentRef.instance.data = { ...this.data };
    componentRef.instance.hasUpdateAccess = this.hasUpdateAccess;
  }
}
