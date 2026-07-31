import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Window } from 'window-lib';
import { DeletedInvestorTabs } from '../../../investors/models/DeletedEntitiesEnum';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';
import { EntityAuditEnum } from 'models-lib';
import { handleSidebarItemsFocus } from 'utils-lib';

@Component({
  selector: 'app-deleted-investors',
  templateUrl: './deleted-investors.component.html',
  styleUrls: ['./deleted-investors.component.css'],
})
export class DeletedInvestorsComponent extends Window implements OnInit {
  @ViewChild('InvestorComponent', { read: ViewContainerRef, static: true }) investorComponentRef: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(DeletedInvestorTabs.INVESTOR);
    handleSidebarItemsFocus();
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(DeletedInvestorTabs.INVESTOR, {
      component: RevisionsListComponent,
      container: this.investorComponentRef,
    });
  }
  createComponent(tab) {
    this.tabConfigMap.get(tab).container.clear();
    const componentRef = this.tabConfigMap
      .get(tab)
      .container.createComponent(
        this.componentFactoryResolver.resolveComponentFactory(this.tabConfigMap.get(tab).component),
      );
    let data: any;
    switch (tab) {
      case DeletedInvestorTabs.INVESTOR:
        {
          data = { entityName: EntityAuditEnum.INVESTOR };
        }
        break;
      default:
        {
          data = { entityName: EntityAuditEnum.INVESTOR };
        }
        break;
    }
    componentRef.instance.data = data;
  }
}
