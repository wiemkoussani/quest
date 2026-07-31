import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { DeletedDocumentTabs, DeletedInvestorTabs, DeletedUMTabs } from '../../../investors/models/DeletedEntitiesEnum';
import { handleSidebarItemsFocus } from 'utils-lib';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';
import { EntityAuditEnum } from 'models-lib';

@Component({
  selector: 'app-deleted-user-management',
  templateUrl: './deleted-user-management.component.html',
  styleUrls: ['./deleted-user-management.component.css'],
})
export class DeletedUserManagementComponent implements OnInit {
  @ViewChild('User', { read: ViewContainerRef, static: true }) userComponentRef: ViewContainerRef;
  @ViewChild('Role', { read: ViewContainerRef, static: true }) roleComponentRef: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {}
  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(DeletedUMTabs.User);
    handleSidebarItemsFocus();
  }
  populateTabConfigMap() {
    this.tabConfigMap.set(DeletedUMTabs.User, { component: RevisionsListComponent, container: this.userComponentRef });
    this.tabConfigMap.set(DeletedUMTabs.Role, { component: RevisionsListComponent, container: this.roleComponentRef });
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
      case DeletedUMTabs.User:
        {
          data = { entityName: EntityAuditEnum.User };
        }
        break;
      case DeletedUMTabs.Role:
        {
          data = { entityName: EntityAuditEnum.ROLES };
        }
        break;
      default:
        {
          data = { entityName: EntityAuditEnum.User };
        }
        break;
    }
    componentRef.instance.data = data;
  }
}
