import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { DeletedCommitteeTabs } from '../../../../investors/models/DeletedEntitiesEnum';
import { handleSidebarItemsFocus } from 'utils-lib';
import { RevisionsListComponent } from '../../revisions-list/revisions-list.component';
import { EntityAuditEnum } from 'models-lib';
import { Window } from 'window-lib';

@Component({
  selector: 'app-deleted-committees',
  templateUrl: './deleted-committees.component.html',
  styleUrls: ['./deleted-committees.component.css'],
})
export class DeletedCommitteesComponent extends Window implements OnInit {
  @ViewChild('CommitteeComponent', { read: ViewContainerRef, static: true }) CommitteeComponentRef: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(DeletedCommitteeTabs.COMMITTEE);
    handleSidebarItemsFocus();
  }
  populateTabConfigMap() {
    this.tabConfigMap.set(DeletedCommitteeTabs.COMMITTEE, {
      component: RevisionsListComponent,
      container: this.CommitteeComponentRef,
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
      case DeletedCommitteeTabs.COMMITTEE:
        {
          data = { entityName: EntityAuditEnum.COMMITTEE_OVERVIEW };
        }
        break;
      default:
        {
          data = { entityName: EntityAuditEnum.COMMITTEE_OVERVIEW };
        }
        break;
    }
    componentRef.instance.data = data;
  }
}
