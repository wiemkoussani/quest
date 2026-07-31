import { Component, Inject, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { MenuItem } from 'primeng/api';
import { DOCUMENT } from '@angular/common';
import { WindowService as WindowServiceLocal } from '../../shared/components/window/service/window.service';
import { INTRO_CONFIG_MEDIA, WindowConfigService, WindowService } from 'window-lib';
import { ProfileComponent } from '../profile/profile.component';
import { ConversationComponent } from 'chat-lib';
import { UserService } from '../../shared/services/user.service';
import { PortfolioCompanyWindowComponent } from '../../portfolio/portfolio/portfolio-company-window/portfolio-company-window.component';

import { CompanyListComponent } from '../../portfolio/portfolio/company-list/company-list.component';

import { FundWindowComponent } from '../../fund/components/fund-window/fund-window.component';
import { FundListComponent } from '../../fund/components/fund-list/fund-list.component';
import { DashboardWindowComponent } from 'reporting-lib';
import { DocumentWindowComponent } from '../../documents/components/document-window/document-window.component';

import { FinancialComparatorComponent } from '../../financial-comparator/components/financial-comparator/financial-comparator.component';
import { ImpactDataComparatorComponent } from '../../impact-data-comparator/components/impact-data-comparator/impact-data-comparator.component';

import { HomeService } from '../services/home.service';
import { DynamicWindowComponent } from '../../shared/components/window/component/dynamic-window/dynamic-window.component';
import { ConfigurationListComponent } from '../../comparator/comparator/components/configuration-list/configuration-list.component';
import { isNil } from 'lodash';
import { FeatureToggleService } from 'src/app/shared/services/feature-toggle.service';
import { AppConstants } from 'src/app/shared/config/AppConstants';
import { FundService } from 'src/app/shared/services/fund.service';
import { noop } from 'jquery';
import { ActiveInvestorSelectionComponent } from '../active-investor-selection/active-investor-selection.component';
import { NotificationService } from 'src/app/shared/services/notification.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/shared/services/global-message.service';
import { PushNotificationService } from 'src/app/shared/services/push-notification.service';
import { LARGE } from 'utils-lib';
import { CssService } from '../../shared/services/css.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css'],
})
export class HomeComponent implements OnInit {
  @ViewChild('component', { read: ViewContainerRef, static: true })
  component: ViewContainerRef;
  login = 'login.html';
  filteredCompanies: string[] = [''];
  filteredFunds: string[] = [''];
  text: string;
  items: MenuItem[];
  lightMode = false;
  selectedDesktop: any = {};
  user = '';
  userItems: MenuItem[];
  unavailablePortal: boolean;
  hasUniqueInvestor: any;
  countUnreadConversations: number;
  private cssData: any[];
  logoUrl = '';

  constructor(
    private windowService: WindowService,
    protected cssService: CssService,
    @Inject(DOCUMENT) private document: Document,
    private windowServiceLocal: WindowServiceLocal,
    private userService: UserService,
    private homeService: HomeService,
    public featureToggleService: FeatureToggleService,
    public fundService: FundService,
    private notificationService: NotificationService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private pushNotificationService: PushNotificationService,
  ) {}

  async ngOnInit() {
    this.cssData = Object.values(this.cssService.getcssLoginConfig());
    this.logoUrl = this.featureToggleService.getCssClass('img-logo');
    this.getCountUnreadMsgs();
    this.initPushNotification();
    this.windowService.setViewContainer(this.component);
    this.checkInvestorUnicity();
    if (this.featureToggleService.isApplicable('INVESTOR_PORTALS_MODE.LIMITED_DATA')) {
      await this.fundService
        .getCutOffDate()
        .toPromise()
        .then((res) => {
          if (isNil(res)) {
            this.unavailablePortal = true;
          }
        });
    }
    this.windowServiceLocal.setViewContainer(this.component);
    this.userService.getUser().subscribe((res) => {
      this.user = `${res.firstName} ${res.lastName}`;
    });
    this.items = [
      {
        label: 'Documents',
        icon: 'pi pi-folder',
        command: (event) => {
          this.show('documents');
        },
      },
      {
        label: 'Investor',
        visible: !this.hasUniqueInvestor,
        command: (event) => {
          this.show('activeInvestor');
        },
      },
      {
        label: 'Financials Comparator',
        visible: this.featureToggleService.isVisible('INVESTOR_PORTAL.COMPARATOR'),
        command: (event) => {
          this.show('financialsComparator');
        },
        items: [
          {
            label: 'Saved configurations list',
            command: (event) => {
              this.show('Financials list');
            },
          },
        ],
      },
      {
        label: 'Impact Data Comparator',
        visible: this.featureToggleService.isVisible('INVESTOR_PORTAL.COMPARATOR'),
        command: (event) => {
          this.show('impactDataComparator');
        },
        items: [
          {
            label: 'Saved configurations list',
            command: (event) => {
              this.show('Impact data list');
            },
          },
        ],
      },
    ];

    this.userItems = [
      {
        label: 'Profile',
        command: (event) => {
          this.show('Profile');
        },
      },
    ];
  }

  markMessagesAsSeen() {
    this.notificationService.markChatMessagesAsSeen().subscribe((result) => {
      this.countUnreadConversations = 0;
      if (document.title.indexOf(')') > 0) {
        document.title = document.title.substring(document.title.indexOf(')') + 2);
      }
    });
  }

  getCountUnreadMsgs() {
    this.notificationService.getUnseenChatMessageCount().subscribe((size: number) => {
      if (size > 0) {
        this.countUnreadConversations = size;
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.countUnreadConversations}) ${document.title}`;
      }
    });
  }

  checkInvestorUnicity() {
    this.userService.checkUniqueInvestor().subscribe((res) => {
      this.hasUniqueInvestor = res['hasUniqueInvestor'];
    });
  }

  switchDarkLightMode() {
    if (this.lightMode) {
      //ColorUtil.lightMode = true;
      this.document.body.classList.remove('qt-dark');
      this.document.body.classList.add('qt-light');
    } else {
      //ColorUtil.lightMode = false;
      this.document.body.classList.remove('qt-light');
      this.document.body.classList.add('qt-dark');
    }
  }
  private initPushNotification() {
    const serverEventHandler = (message) => {
      switch (message.type) {
        case 'NewMessage': {
          this.newChatMessageNotificationHandler(message);
          break;
        }
        case 'newMessageReaction': {
          this.newMessageReactionNotification(message);
          break;
        }
        case 'NewMessageDeleted': {
          this.newChatMessageDeletedNotificationHandler(message);
          break;
        }

        default: {
          break;
        }
      }
    };
    this.pushNotificationService.listen(serverEventHandler);
  }

  private newChatMessageNotificationHandler(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      'New message Received',
      'New Message',
    );
    this.notificationService.getUnseenChatMessageCount().subscribe((size: number) => {
      if (size > 0) {
        this.countUnreadConversations = size;
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.countUnreadConversations}) ${document.title}`;
      }
    });
  }
  private newChatMessageDeletedNotificationHandler(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'New Message Deleted',
    );
    this.notificationService.getUnseenChatMessageCount().subscribe((size: number) => {
      if (size > 0) {
        this.countUnreadConversations = size;
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.countUnreadConversations}) ${document.title}`;
      }
    });
  }
  private newMessageReactionNotification(message) {
    console.log(message.data);
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Info,
      message.data,
      'New Reaction',
    );
    this.notificationService.getUnseenChatMessageCount().subscribe((size: number) => {
      if (size > 0) {
        this.countUnreadConversations = size;
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${this.countUnreadConversations}) ${document.title}`;
      }
    });
  }

  show(component) {
    this.windowServiceLocal.setViewContainer(this.component);
    switch (component) {
      case 'dashboard': {
        this.unavailablePortal
          ? noop()
          : this.windowServiceLocal.openWindow(DashboardWindowComponent, null, 'Dashboard');
        break;
      }
      case 'portfolio': {
        this.unavailablePortal ? noop() : this.windowServiceLocal.openWindow(CompanyListComponent, null, 'Portfolio');
        break;
      }
      case 'fund': {
        this.unavailablePortal ? noop() : this.windowServiceLocal.openWindow(FundListComponent, null, 'Fund');
        break;
      }
      case 'documents': {
        this.unavailablePortal ? noop() : this.windowServiceLocal.openWindow(DocumentWindowComponent, null, 'Document');
        break;
      }
      case 'activeInvestor': {
        this.windowServiceLocal
          .openWindow(ActiveInvestorSelectionComponent, true, 'Investor')
          .then((addContactWindow) => {
            addContactWindow.onDataChange.subscribe(async (res) => {
              console.log('data change event ', res);
              if (this.featureToggleService.isApplicable('INVESTOR_PORTALS_MODE.LIMITED_DATA')) {
                await this.fundService
                  .getCutOffDate()
                  .toPromise()
                  .then((res) => {
                    if (isNil(res)) {
                      this.unavailablePortal = true;
                    } else {
                      this.unavailablePortal = false;
                    }
                  });
              }
            });
          });
        break;
      }
      case 'financialsComparator': {
        this.unavailablePortal
          ? noop()
          : this.windowServiceLocal.openWindow(FinancialComparatorComponent, null, 'Financials comparator');
        break;
      }
      case 'impactDataComparator': {
        this.unavailablePortal
          ? noop()
          : this.windowServiceLocal.openWindow(ImpactDataComparatorComponent, null, 'Impact data comparator');
        break;
      }
      case 'Financials list': {
        this.unavailablePortal
          ? noop()
          : this.windowServiceLocal.openWindow(
              ConfigurationListComponent,
              'Financial',
              ' Financial configurations list',
            );
        break;
      }
      case 'Impact data list': {
        this.unavailablePortal
          ? noop()
          : this.windowServiceLocal.openWindow(
              ConfigurationListComponent,
              'ImpactData',
              ' Impact data configurations list',
            );
        break;
      }
      case 'Profile': {
        this.windowServiceLocal.openWindow(ProfileComponent, null, 'Profile').then((window) => {
          window.onDataChange.subscribe((user) => {
            this.user = user;
            window.close(true);
          });
        });
        break;
      }
      default: {
        break;
      }
    }
  }

  test(): void {
    this.userService.getNotifCount().subscribe((d) => console.log(d));
  }

  search(event) {
    this.homeService.getGlobalSearchResults(event.query).subscribe((res) => {
      this.filteredCompanies = [];
      this.filteredFunds = [];
      if (!isNil(res.COMPANY)) {
        res.COMPANY.map((company) => {
          company.type = 'portfolio';
          this.filteredCompanies.push(company);
        });
      }
      if (!isNil(res.FUND)) {
        res.FUND.map((fund) => {
          fund.type = 'fund';
          this.filteredFunds.push(fund);
        });
      }
    });
  }

  showSearchItem(selectedItem) {
    this.text = '';
    if (this.featureToggleService.isApplicable('INVESTOR_PORTALS_MODE.DEFAULT')) {
      this.windowServiceLocal.setViewContainer(this.component);
      switch (selectedItem.type) {
        case 'portfolio': {
          this.windowServiceLocal.openWindow(PortfolioCompanyWindowComponent, selectedItem, selectedItem.companyName);
          break;
        }
        case 'fund': {
          this.windowServiceLocal.openWindow(FundWindowComponent, selectedItem, selectedItem.name);
          break;
        }

        default: {
          break;
        }
      }
    }
  }

  getDesktops(): any[] {
    return this.windowServiceLocal.desktops;
  }

  changeDesktop(): void {
    this.windowServiceLocal.changeDesktop(this.selectedDesktop);
  }

  drop(event): void {
    console.log(event);
    this.windowServiceLocal.drop(event);
  }

  displayMinimizedWindowsList(): boolean {
    return this.windowServiceLocal.minimizedWindows[this.windowServiceLocal.actualDesktop].length > 0;
  }

  getMinimizedWindows(): DynamicWindowComponent[] {
    return this.windowServiceLocal.minimizedWindows[this.windowServiceLocal.actualDesktop];
  }

  displayMinimizedWindow(window: DynamicWindowComponent) {
    this.windowServiceLocal.displayMinimizedWindow(window);
  }

  openChat() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.Chat;
    this.windowService.openWindow(
      ConversationComponent,
      null,
      this.windowConfigService.createConfig(windowConf, 'Conversations'),
    );
  }

  allowDrop(ev) {
    ev.preventDefault();
  }

  logout() {
    // window.location.href = "/africinvest-erp/portals/auth-investor/logout-ws";
    let form = document.createElement('form');
    form.setAttribute('method', 'post');
    form.setAttribute('action', `${AppConstants.AUTH_BASE_URL}/logout-ws`);
    document.body.appendChild(form);
    form.submit();
  }
}
