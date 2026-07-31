import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { ContatcSideNavHistoryEnum } from 'src/app/crm-contact/models/ContatcSideNavHistory-enum';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { Window } from 'window-lib';
import { MailReporterComponent } from '../../../mailing/components/mail-reporter/mail-reporter.component';
import { EntityAuditEnum } from 'models-lib';

@Component({
  selector: 'app-user-portal-history',
  templateUrl: './user-portal-history.component.html',
  styleUrls: ['./user-portal-history.component.css'],
})
export class UserPortalHistoryComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map<number, any>();
  items: MenuItem[];
  componentName: any;
  constructor(private componentFactoryResolver: ComponentFactoryResolver) {
    super();
  }
  ngOnInit(): void {
    this.items = this.initializeSideNaveMenu();
    this.createContactMailsComponent();
    this.populateTabConfigMap();
  }

  onTabChange(tab: number) {
    this.setSelectedStyleClass(tab);
    this.container.clear();
    this.tabConfigMap.get(tab).injectionHandler();
  }
  setSelectedStyleClass(rank: number) {
    this.items.map((item) => {
      if (this.items.indexOf(item) == rank) {
        item.styleClass = 'selectedMenu';
      } else {
        item.styleClass = '';
      }
    });
  }
  populateTabConfigMap() {
    this.tabConfigMap.set(ContatcSideNavHistoryEnum.Revisions, { injectionHandler: this.createRevisionComponent });
    this.tabConfigMap.set(ContatcSideNavHistoryEnum.Mail_History, {
      injectionHandler: this.createContactMailsComponent,
    });
  }

  createRevisionComponent = () => {
    let investorEntity = { entity: this.data.user, entityName: EntityAuditEnum.INVESTOR_PORTAL_USER };
    const UserMailsComponentFactory = this.componentFactoryResolver.resolveComponentFactory(RevisionsListComponent);
    const UserMailsComponentRef = this.container.createComponent(UserMailsComponentFactory);
    UserMailsComponentRef.instance.data = investorEntity;
  };

  createContactMailsComponent = () => {
    const UserMailsComponentFactory = this.componentFactoryResolver.resolveComponentFactory(MailReporterComponent);
    const UserMailsComponentRef = this.container.createComponent(UserMailsComponentFactory);
    UserMailsComponentRef.instance.data = this.data;
    UserMailsComponentRef.instance.receiverMailTypeEnum = this.data.userStatus;
  };
  initializeSideNaveMenu(): MenuItem[] {
    return [
      {
        label: 'Revisions',
        icon: 'rectangle-history',
        command: (event) => {
          this.onTabChange(ContatcSideNavHistoryEnum.Revisions);
        },
      },
      {
        label: 'MailHistory',
        icon: 'rectangle-history',
        command: (event) => {
          this.onTabChange(ContatcSideNavHistoryEnum.Mail_History);
        },
      },
    ];
  }
}
