import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { MenuItem } from 'primeng/api';
import { handleSidebarItemsFocus } from 'utils-lib';
import { Window, DynamicWindowComponent } from 'window-lib';
import { ContactDetailsTabs } from 'src/app/crm-contact/models/contact-enum';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';

import { MissionRequest } from '../../models/MissionRequest';
import { MissionRequestDetailsTabs } from '../../models/MissionRequestEnum';
import { AddMissionRequestComponent } from '../add-mission-request/add-mission-request.component';
import { BudgetListComponent } from '../budget-list/budget-list.component';
import { MissionRequestDocumentComponent } from '../mission-request-document/mission-request-document.component';
import { MissionRequestReservationsComponent } from '../mission-request-reservations/mission-request-reservations.component';

@Component({
  selector: 'app-mission-request-details',
  templateUrl: './mission-request-details.component.html',
  styleUrls: ['./mission-request-details.component.css'],
})
export class MissionRequestDetailsComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true })
  container: ViewContainerRef;
  @Input() reference: DynamicWindowComponent;
  @Output() close: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  missionRequest: MissionRequest = new MissionRequest();
  items: MenuItem[] = [
    {
      label: 'Profile',
      icon: 'profile-icon',
      command: (event) => {
        this.onTabChange(MissionRequestDetailsTabs.PROFILE);
      },
    },
  ];
  tabConfigMap: Map<number, any> = new Map<number, any>();
  constructor(private translateService?: TranslateService, private moduleLoadService?: ModuleLoadService) {
    super();
    let translateData;
    this.translateService.get('CONTACTS').subscribe((res) => {
      translateData = res;
    });
    this.items = [
      {
        label: translateData.PROFILE,
        icon: 'fa fa-info-circle',
        command: (event) => {
          this.onTabChange(MissionRequestDetailsTabs.PROFILE);
        },
      },
    ];
  }

  async ngOnInit() {
    let translateData;
    this.translateService.get('MISSION_REQUEST').subscribe((res) => {
      translateData = res;
    });
    this.items.push({
      label: 'Reservations',
      icon: 'fa fa-id-card',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionRequestDetailsTabs.RESERVATIONS);
      },
    });
    this.items.push({
      label: 'Budget',
      icon: 'fa fa-credit-card',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionRequestDetailsTabs.BUDGET);
      },
    });
    this.items.push({
      label: 'Documents',
      icon: 'fa fa-folder-open',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(ContactDetailsTabs.ALERTS);
      },
    });
    this.populateTabConfigMap();
    this.createProfileComponent();
    this.items[0].styleClass = 'selectedMenu';
    handleSidebarItemsFocus();
  }
  populateTabConfigMap() {
    this.tabConfigMap.set(MissionRequestDetailsTabs.PROFILE, {
      injectionHandler: this.createProfileComponent,
    });
    this.tabConfigMap.set(MissionRequestDetailsTabs.RESERVATIONS, {
      injectionHandler: this.createReservationsComponent,
    });
    this.tabConfigMap.set(MissionRequestDetailsTabs.BUDGET, {
      injectionHandler: this.createBudgetComponent,
    });
    this.tabConfigMap.set(MissionRequestDetailsTabs.DOCUMENTS, {
      injectionHandler: this.createDocumentsComponent,
    });
  }
  createProfileComponent = () => {
    this.moduleLoadService.loadModule(AddMissionRequestComponent).then(() => {
      const profileFactory = this.moduleLoadService.cfr.resolveComponentFactory(AddMissionRequestComponent);
      const profileComponentRef = this.container.createComponent(profileFactory);
      profileComponentRef.instance.data = { ...this.data };
      profileComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      profileComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createReservationsComponent = () => {
    this.moduleLoadService.loadModule(MissionRequestReservationsComponent).then(() => {
      const reservationsFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        MissionRequestReservationsComponent,
      );
      const reservationsComponentRef = this.container.createComponent(reservationsFactory);
      reservationsComponentRef.instance.data = { ...this.data };
      reservationsComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      reservationsComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createBudgetComponent = () => {
    this.moduleLoadService.loadModule(BudgetListComponent).then(() => {
      const budgetFactory = this.moduleLoadService.cfr.resolveComponentFactory(BudgetListComponent);
      const budgetComponentRef = this.container.createComponent(budgetFactory);
      budgetComponentRef.instance.data = { ...this.data };
      budgetComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      budgetComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createDocumentsComponent = () => {
    const DocumentFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionRequestDocumentComponent);
    const documentComponentRef = this.container.createComponent(DocumentFactory);
    documentComponentRef.instance.data = { ...this.data };
    documentComponentRef.instance.africinvestEntity = this.data;
    documentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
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
  closeWindow() {
    this.closeEvent.emit('close');
  }
}
