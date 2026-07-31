import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Window } from 'window-lib';
import { CRMDeletedEntitiesTabs } from '../../../investors/models/DeletedEntitiesEnum';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';
import { EntityAuditEnum } from 'models-lib';
import { handleSidebarItemsFocus } from 'utils-lib';

@Component({
  selector: 'app-crm-deleted-entities',
  templateUrl: './crm-deleted-entities.component.html',
  styleUrls: ['./crm-deleted-entities.component.css'],
})
export class CrmDeletedEntitiesComponent extends Window implements OnInit {
  @ViewChild('ContactComponent', { read: ViewContainerRef, static: true }) contactComponentRef: ViewContainerRef;
  @ViewChild('ActivityComponent', { read: ViewContainerRef, static: true }) activityComponentRef: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(CRMDeletedEntitiesTabs.CONTACT);
    handleSidebarItemsFocus();
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(CRMDeletedEntitiesTabs.CONTACT, {
      component: RevisionsListComponent,
      container: this.contactComponentRef,
    });
    this.tabConfigMap.set(CRMDeletedEntitiesTabs.ACTIVITY, {
      component: RevisionsListComponent,
      container: this.activityComponentRef,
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
      case CRMDeletedEntitiesTabs.CONTACT:
        {
          data = { entityName: EntityAuditEnum.CONTACT };
          console.log(data);
        }
        break;
      case CRMDeletedEntitiesTabs.ACTIVITY:
        {
          data = { entityName: EntityAuditEnum.ACTIVITY };
        }
        break;

      case CRMDeletedEntitiesTabs.OTHER_COMPANY:
        {
          data = { entityName: EntityAuditEnum.OTHERCOMPANY };
        }
        break;

      default:
        {
          data = { entityName: EntityAuditEnum.CONTACT };
        }
        break;
    }
    componentRef.instance.data = data;
  }
}
