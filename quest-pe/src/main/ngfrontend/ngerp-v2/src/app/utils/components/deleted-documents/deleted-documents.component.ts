import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Window } from 'window-lib';
import { DeletedDocumentTabs, DeletedInvestorTabs } from '../../../investors/models/DeletedEntitiesEnum';
import { handleSidebarItemsFocus } from 'utils-lib';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';
import { EntityAuditEnum } from 'models-lib';

@Component({
  selector: 'app-deleted-documents',
  templateUrl: './deleted-documents.component.html',
  styleUrls: ['./deleted-documents.component.css'],
})
export class DeletedDocumentsComponent extends Window implements OnInit {
  @ViewChild('DocumentComponent', { read: ViewContainerRef, static: true }) documentComponentRef: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map();

  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.createComponent(DeletedDocumentTabs.DOCUMENT);
    handleSidebarItemsFocus();
  }
  populateTabConfigMap() {
    this.tabConfigMap.set(DeletedDocumentTabs.DOCUMENT, {
      component: RevisionsListComponent,
      container: this.documentComponentRef,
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
      case DeletedDocumentTabs.DOCUMENT:
        {
          data = { entityName: EntityAuditEnum.DOCUMENT };
        }
        break;
      default:
        {
          data = { entityName: EntityAuditEnum.DOCUMENT };
        }
        break;
    }
    componentRef.instance.data = data;
  }
}
