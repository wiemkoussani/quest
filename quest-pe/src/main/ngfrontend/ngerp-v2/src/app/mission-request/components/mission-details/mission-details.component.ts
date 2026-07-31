import { Component, Input, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { MenuItem } from 'primeng/api';
import { handleSidebarItemsFocus } from 'utils-lib';
import { DynamicWindowComponent, Window } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { MissionDetailsTabs } from '../../models/MissionEnum';
import { MissionRequest } from '../../models/MissionRequest';
import { MissionProfileComponent } from '../mission-profile/mission-profile.component';
import { BudgetListComponent } from '../budget-list/budget-list.component';
import { RealReservationsComponent } from '../Reservations/real-reservations/real-reservations.component';
import { MissionDocumentComponent } from '../mission-document/mission-document.component';
import { ExpenseWindowComponent } from '../Expense/expense-window/expense-window.component';
import { MissionActivitiesComponent } from '../work/mission-activities/mission-activities.component';
import { WorkEvolutionCalendarComponent } from '../work/work-evolution-calendar/work-evolution-calendar.component';
import { MissionReservationsComponent } from '../mission-reservations/mission-reservations.component';
import { MissionReportingComponent } from '../mission-reporting/mission-reporting.component';
import { MissionService } from '../../services/mission.service';
import { MissionAdvanceListComponent } from '../mission-advance/mission-advance-list/mission-advance-list.component';
@Component({
  selector: 'app-mission-details',
  templateUrl: './mission-details.component.html',
  styleUrls: ['./mission-details.component.css'],
})
export class MissionDetailsComponent extends Window implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true })
  container: ViewContainerRef;
  @Input() reference: DynamicWindowComponent;

  missionRequest: MissionRequest = new MissionRequest();
  items: MenuItem[] = [
    {
      label: 'Profile',
      icon: 'profile-icon',
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.PROFILE);
      },
    },
  ];
  tabConfigMap: Map<number, any> = new Map<number, any>();

  constructor(
    private translateService?: TranslateService,
    private moduleLoadService?: ModuleLoadService,
    private missionService?: MissionService,
  ) {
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
          this.onTabChange(MissionDetailsTabs.PROFILE);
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
      label: 'Requested Reservations',
      icon: 'fa fa-id-card',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.REQUESTED_RESERVATIONS);
      },
    });
    this.items.push({
      label: 'Budget',
      icon: 'fa fa-credit-card',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.BUDGET);
      },
    });
    this.items.push({
      label: 'Documents',
      icon: 'fa fa-folder-open',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.DOCUMENTS);
      },
    });
    this.items.push({
      label: 'Real Reservations',
      icon: 'fa fa-check',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.RESERVATIONS);
      },
    });
    this.items.push({
      label: 'Expenses',
      icon: 'fa fa-money',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.EXPENSES);
      },
    });
    this.items.push({
      label: 'Activities',
      icon: 'fa fa-list',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.ACTIVITIES);
      },
    });
    this.items.push({
      label: 'Tasks Tracking',
      icon: 'fa fa-calendar',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.WORK_EVOLUTION);
      },
    });
    this.items.push({
      label: 'Report',
      icon: 'fa fa-chart-line',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.REPORT);
      },
    });
    this.items.push({
      label: 'Advances',
      icon: 'fa fa-money',
      disabled: this.data == null,
      command: (event) => {
        this.onTabChange(MissionDetailsTabs.ADVANCES);
      },
    });

    this.populateTabConfigMap();
    this.createProfileComponent();
    this.items[0].styleClass = 'selectedMenu';
    handleSidebarItemsFocus();
  }
  populateTabConfigMap() {
    this.tabConfigMap.set(MissionDetailsTabs.PROFILE, {
      injectionHandler: this.createProfileComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.REQUESTED_RESERVATIONS, {
      injectionHandler: this.createRequestedReservationsComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.BUDGET, {
      injectionHandler: this.createBudgetComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.DOCUMENTS, {
      injectionHandler: this.createDocumentsComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.RESERVATIONS, {
      injectionHandler: this.createReservationsComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.EXPENSES, {
      injectionHandler: this.createExpensesComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.ACTIVITIES, {
      injectionHandler: this.createActivitiesComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.WORK_EVOLUTION, {
      injectionHandler: this.createWorkEvolutionComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.REPORT, {
      injectionHandler: this.createReportComponent,
    });
    this.tabConfigMap.set(MissionDetailsTabs.ADVANCES, {
      injectionHandler: this.createAdvancesComponent,
    });
  }
  createProfileComponent = () => {
    this.moduleLoadService.loadModule(MissionProfileComponent).then(() => {
      const profileFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionProfileComponent);

      const profileComponentRef = this.container.createComponent(profileFactory);

      profileComponentRef.instance.data = { ...this.data };

      profileComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });

      profileComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createRequestedReservationsComponent = () => {
    this.moduleLoadService.loadModule(MissionReservationsComponent).then(() => {
      const requestedReservationFactory =
        this.moduleLoadService.cfr.resolveComponentFactory(MissionReservationsComponent);
      const requestedReservationComponentRef = this.container.createComponent(requestedReservationFactory);
      requestedReservationComponentRef.instance.data = { ...this.data };
      requestedReservationComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createBudgetComponent = () => {
    this.moduleLoadService.loadModule(BudgetListComponent).then(() => {
      const budgetFactory = this.moduleLoadService.cfr.resolveComponentFactory(BudgetListComponent);
      const budgetComponentRef = this.container.createComponent(budgetFactory);
      budgetComponentRef.instance.data = { ...this.data };
      budgetComponentRef.instance.isMission = true;
      budgetComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      budgetComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createDocumentsComponent = () => {
    const DocumentFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionDocumentComponent);
    const documentComponentRef = this.container.createComponent(DocumentFactory);
    documentComponentRef.instance.data = { ...this.data };
    documentComponentRef.instance.africinvestEntity = this.data;

    documentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
  createReservationsComponent = () => {
    this.moduleLoadService.loadModule(RealReservationsComponent).then(() => {
      const reservationFactory = this.moduleLoadService.cfr.resolveComponentFactory(RealReservationsComponent);
      const reservationComponentRef = this.container.createComponent(reservationFactory);
      reservationComponentRef.instance.data = { ...this.data };
      reservationComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createExpensesComponent = () => {
    this.moduleLoadService.loadModule(ExpenseWindowComponent).then(() => {
      const expensesFactory = this.moduleLoadService.cfr.resolveComponentFactory(ExpenseWindowComponent);
      const expensesComponentRef = this.container.createComponent(expensesFactory);
      expensesComponentRef.instance.data = { ...this.data };
      expensesComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.data = results;
        this.dataChangeEvent.emit(results);
      });
      expensesComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createActivitiesComponent = () => {
    this.moduleLoadService.loadModule(MissionActivitiesComponent).then(() => {
      const activitiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionActivitiesComponent);
      const activitiesComponentRef = this.container.createComponent(activitiesFactory);
      activitiesComponentRef.instance.data = { ...this.data };

      activitiesComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createWorkEvolutionComponent = () => {
    this.moduleLoadService.loadModule(WorkEvolutionCalendarComponent).then(() => {
      const activitiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(WorkEvolutionCalendarComponent);
      const activitiesComponentRef = this.container.createComponent(activitiesFactory);
      activitiesComponentRef.instance.data = { ...this.data };
      activitiesComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createReportComponent = () => {
    this.missionService.getMissionById(this.data.id).subscribe((mission) => {
      this.moduleLoadService.loadModule(MissionReportingComponent).then(() => {
        const reportingFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionReportingComponent);
        const reportingComponentRef = this.container.createComponent(reportingFactory);
        reportingComponentRef.instance.data = { ...mission };

        reportingComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
      });
    });
  };
  createAdvancesComponent = () => {
    this.moduleLoadService.loadModule(MissionAdvanceListComponent).then(() => {
      const missionAdvanceFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionAdvanceListComponent);
      const missionAdvanceComponentRef = this.container.createComponent(missionAdvanceFactory);
      missionAdvanceComponentRef.instance.data = { ...this.data };
      missionAdvanceComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.data = results;
        this.dataChangeEvent.emit(results);
      });
      missionAdvanceComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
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
