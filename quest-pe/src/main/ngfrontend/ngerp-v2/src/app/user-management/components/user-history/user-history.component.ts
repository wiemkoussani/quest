import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Window } from 'window-lib';
import { SideNavHistoryEnum } from '../../models/side-nave-history-enum';
import { UserLogComponent } from '../user-log/user-log.component';
import { TranslateService } from '@ngx-translate/core';
import { ReceiverMailTypeEnum } from '../../models/receiver-mail-type.enum';
import { MailReporterComponent } from '../../../mailing';

@Component({
  selector: 'app-user-history',
  templateUrl: './user-history.component.html',
  styleUrls: ['./user-history.component.css'],
})
export class UserHistoryComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map<number, any>();
  items: MenuItem[];
  componentName: any;
  constructor(private componentFactoryResolver: ComponentFactoryResolver, private translateService: TranslateService) {
    super();
  }

  ngOnInit(): void {
    this.translateService.get('COMPONENT_NAME').subscribe((name) => {
      this.componentName = name;
    });
    this.items = this.initializeSideNaveMenu();
    this.createGeneralUserLogComponent();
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
    this.tabConfigMap.set(SideNavHistoryEnum.Log_History, { injectionHandler: this.createGeneralUserLogComponent });
    this.tabConfigMap.set(SideNavHistoryEnum.Mail_History, { injectionHandler: this.createUserMailsComponent });
  }

  createGeneralUserLogComponent = () => {
    const userLogComponentFactory = this.componentFactoryResolver.resolveComponentFactory(UserLogComponent);
    const userLogComponentRef = this.container.createComponent(userLogComponentFactory);
    userLogComponentRef.instance.data = this.data;
  };

  createUserMailsComponent = () => {
    const UserMailsComponentFactory = this.componentFactoryResolver.resolveComponentFactory(MailReporterComponent);
    const UserMailsComponentRef = this.container.createComponent(UserMailsComponentFactory);
    UserMailsComponentRef.instance.data = this.data;
    UserMailsComponentRef.instance.receiverMailTypeEnum = ReceiverMailTypeEnum.AIUSER;
  };
  initializeSideNaveMenu(): MenuItem[] {
    return [
      {
        label: this.componentName.USER_LOG,
        icon: 'rectangle-history',
        command: (event) => {
          this.onTabChange(SideNavHistoryEnum.Log_History);
        },
      },
      {
        label: this.componentName.MAIL_HISTORY,
        icon: 'rectangle-history',

        command: (event) => {
          this.onTabChange(SideNavHistoryEnum.Mail_History);
        },
      },
    ];
  }
}
