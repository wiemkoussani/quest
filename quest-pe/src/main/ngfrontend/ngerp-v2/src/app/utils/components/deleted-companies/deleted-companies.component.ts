import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Window } from 'window-lib';
import { DeletedCompanyTabs } from '../../../investors/models/DeletedEntitiesEnum';
import { EntityAuditEnum } from 'models-lib';
import { handleSidebarItemsFocus } from 'utils-lib';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';

@Component({
  selector: 'app-deleted-companies',
  templateUrl: './deleted-companies.component.html',
  styleUrls: ['./deleted-companies.component.css'],
})
export class DeletedCompaniesComponent extends Window implements OnInit {
  @ViewChild('CompanyComponent', { read: ViewContainerRef, static: true }) companyComponentRef: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(DeletedCompanyTabs.COMPANY);
    handleSidebarItemsFocus();
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(DeletedCompanyTabs.COMPANY, {
      component: RevisionsListComponent,
      container: this.companyComponentRef,
    });
  }

  createComponent = (tab) => {
    this.tabConfigMap.get(tab).container.clear();
    const componentRef = this.tabConfigMap
      .get(tab)
      .container.createComponent(
        this.componentFactoryResolver.resolveComponentFactory(this.tabConfigMap.get(tab).component),
      );
    let data: any;
    switch (tab) {
      case DeletedCompanyTabs.COMPANY:
        {
          data = { entityName: EntityAuditEnum.COMPANY };
        }
        break;
      default:
        {
          data = { entityName: EntityAuditEnum.COMPANY };
        }
        break;
    }
    componentRef.instance.data = data;
  };
}
