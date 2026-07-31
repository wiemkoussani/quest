import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Window } from 'window-lib';
import { DeletedFundRaisingTabs } from '../../../investors/models/DeletedEntitiesEnum';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';
import { EntityAuditEnum } from 'models-lib';
import { handleSidebarItemsFocus } from 'utils-lib';

@Component({
  selector: 'app-deleted-fund-raising',
  templateUrl: './deleted-fund-raising.component.html',
  styleUrls: ['./deleted-fund-raising.component.css'],
})
export class DeletedFundRaisingComponent extends Window implements OnInit {
  @ViewChild('FundRaisingComponent', { read: ViewContainerRef, static: true })
  fundRaisingComponentRef: ViewContainerRef;
  @ViewChild('EventComponent', { read: ViewContainerRef, static: true }) eventsComponentRef: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(DeletedFundRaisingTabs.FUNDRAISING);
    handleSidebarItemsFocus();
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(DeletedFundRaisingTabs.FUNDRAISING, {
      component: RevisionsListComponent,
      container: this.fundRaisingComponentRef,
    });
    this.tabConfigMap.set(DeletedFundRaisingTabs.EVENT, {
      component: RevisionsListComponent,
      container: this.eventsComponentRef,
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
      case DeletedFundRaisingTabs.FUNDRAISING:
        {
          data = { entityName: EntityAuditEnum.FUNDRAISING };
        }
        break;
      case DeletedFundRaisingTabs.EVENT:
        {
          data = { entityName: EntityAuditEnum.EVENT };
        }
        break;
      default:
        {
          data = { entityName: EntityAuditEnum.FUNDRAISING };
        }
        break;
    }
    componentRef.instance.data = data;
  }
}
