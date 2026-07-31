import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { MenuItem } from 'primeng/api';
import { Window } from 'window-lib';
import { ContatcSideNavHistoryEnum } from '../../models/ContatcSideNavHistory-enum';
import { MailReporterComponent } from '../../../mailing/components/mail-reporter/mail-reporter.component';
import { ReceiverMailTypeEnum } from '../../../user-management/models/receiver-mail-type.enum';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { EntityAuditEnum } from 'models-lib';

@Component({
  selector: 'app-contact-history',
  templateUrl: './contact-history.component.html',
  styleUrls: ['./contact-history.component.css'],
})
export class ContactHistoryComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map<number, any>();
  items: MenuItem[];
  componentName: any;

  constructor(private componentFactoryResolver: ComponentFactoryResolver, private translateService: TranslateService) {
    super();
  }

  ngOnInit(): void {
    this.items = this.initializeSideNaveMenu();
    this.createRevisionComponent();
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
    const data = { entity: this.data.user, entityName: EntityAuditEnum.CONTACT };
    const UserMailsComponentFactory = this.componentFactoryResolver.resolveComponentFactory(RevisionsListComponent);
    const UserMailsComponentRef = this.container.createComponent(UserMailsComponentFactory);
    UserMailsComponentRef.instance.data = data;
  };

  createContactMailsComponent = () => {
    const UserMailsComponentFactory = this.componentFactoryResolver.resolveComponentFactory(MailReporterComponent);
    const UserMailsComponentRef = this.container.createComponent(UserMailsComponentFactory);
    UserMailsComponentRef.instance.data = this.data;
    UserMailsComponentRef.instance.receiverMailTypeEnum = ReceiverMailTypeEnum.CONTACT;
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
