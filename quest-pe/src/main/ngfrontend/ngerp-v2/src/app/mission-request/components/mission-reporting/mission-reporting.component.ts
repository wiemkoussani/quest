import { Component, Input, OnInit, Output, EventEmitter, ViewContainerRef, ViewChild } from '@angular/core';

import { handleSidebarItemsFocus } from 'utils-lib';
import { MenuItem } from 'primeng/api';
import { MissionExpenseReportComponent } from '../PDF-generating/mission-expense-report/mission-expense-report.component';
import { MISSION_PDF_DIALOG_CONFIG, missionReportPDF } from '../../missionRequest.config';
import { WindowConfigService, WindowService } from 'window-lib';
import { MissionReportingEnum } from '../../models/MissionReportingEnum';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { ExpensesRepartitionChartComponent } from '../mission-reports-components/expenses-repartition-chart/expenses-repartition-chart.component';
import { TableBudgetsExpensesComponent } from '../mission-reports-components/table-budgets-expenses/table-budgets-expenses.component';
import { ExpensesBudgetsBarchartComponent } from '../mission-reports-components/expenses-budgets-barchart/expenses-budgets-barchart.component';
import { MissionReportFeedbackComponent } from '../mission-reports-components/mission-report-feedback/mission-report-feedback.component';
@Component({
  selector: 'app-mission-reporting',
  templateUrl: './mission-reporting.component.html',
  styleUrls: ['./mission-reporting.component.css'],
})
export class MissionReportingComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @ViewChild('container', { read: ViewContainerRef, static: true })
  container: ViewContainerRef;
  updateFromInput = false;
  items: MenuItem[];
  tabConfigMap: Map<number, any> = new Map<number, any>();
  constructor(
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private moduleLoadService?: ModuleLoadService,
  ) {}
  ngOnInit() {
    this.populateItems();
    this.populateTabConfigMap();
    this.createExpensesChartComponent();
    this.items[0].styleClass = 'selectedMenu';
    handleSidebarItemsFocus();
  }
  populateItems() {
    this.items = [
      {
        label: 'Expenses Repartition',
        icon: 'fa fa-pie-chart',
        command: (event) => {
          this.onTabChange(MissionReportingEnum.PIECHART);
        },
      },
    ];
    this.items.push({
      label: 'Statistics Table',
      icon: 'fa fa-table',
      command: (event) => {
        this.onTabChange(MissionReportingEnum.TABLE_BUDGET_EXPENSES);
      },
    });
    this.items.push({
      label: 'Expenses Report',
      icon: 'fa fa-file-pdf-o',
      command: (event) => {
        this.downloadMissionExpenseReport();
      },
    });
    this.items.push({
      label: 'Mission Report',
      icon: 'fa fa-file-text-o',
      command: (event) => {
        this.onTabChange(MissionReportingEnum.MISSION_REPORT);
      },
    });
  }

  downloadMissionExpenseReport() {
    var data: any = this.data;
    this.windowService
      .openWindowDeprecated(
        MissionExpenseReportComponent,
        data,
        this.windowConfigService.createConfig(missionReportPDF, 'Mission Expense Report'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.invokeExpensesReportPDFComponent(data);
        });
      });
  }

  invokeExpensesReportPDFComponent(mission) {
    var data: any = mission;
    this.windowService
      .openWindowDeprecated(
        MissionExpenseReportComponent,
        data,
        this.windowConfigService.createConfig(MISSION_PDF_DIALOG_CONFIG, 'Expenses report'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {});
      });
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(MissionReportingEnum.PIECHART, {
      injectionHandler: this.createExpensesChartComponent,
    });
    this.tabConfigMap.set(MissionReportingEnum.BARCHART, {
      injectionHandler: this.createBarChartComponent,
    });
    this.tabConfigMap.set(MissionReportingEnum.TABLE_BUDGET_EXPENSES, {
      injectionHandler: this.createTableExpensesBudgetComponent,
    });
    this.tabConfigMap.set(MissionReportingEnum.MISSION_REPORT, {
      injectionHandler: this.createMissionReportFeedbackComponent,
    });
  }

  createExpensesChartComponent = () => {
    this.moduleLoadService.loadModule(ExpensesRepartitionChartComponent).then(() => {
      const expenseChartFactory = this.moduleLoadService.cfr.resolveComponentFactory(ExpensesRepartitionChartComponent);
      const expenseChartComponentRef = this.container.createComponent(expenseChartFactory);
      expenseChartComponentRef.instance.data = { ...this.data };
      expenseChartComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      expenseChartComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createTableExpensesBudgetComponent = () => {
    this.moduleLoadService.loadModule(TableBudgetsExpensesComponent).then(() => {
      const tableBudgetExpensesFactory =
        this.moduleLoadService.cfr.resolveComponentFactory(TableBudgetsExpensesComponent);
      const tableBudgetExpensesComponentRef = this.container.createComponent(tableBudgetExpensesFactory);
      tableBudgetExpensesComponentRef.instance.data = { ...this.data };
      tableBudgetExpensesComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      tableBudgetExpensesComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createBarChartComponent = () => {
    this.moduleLoadService.loadModule(ExpensesBudgetsBarchartComponent).then(() => {
      const expensesBudgetsBarchartFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        ExpensesBudgetsBarchartComponent,
      );
      const expensesBudgetsBarchartComponentRef = this.container.createComponent(expensesBudgetsBarchartFactory);
      expensesBudgetsBarchartComponentRef.instance.data = { ...this.data };
      expensesBudgetsBarchartComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      expensesBudgetsBarchartComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createMissionReportFeedbackComponent = () => {
    this.moduleLoadService.loadModule(MissionReportFeedbackComponent).then(() => {
      const missionFeedbackFactory = this.moduleLoadService.cfr.resolveComponentFactory(MissionReportFeedbackComponent);
      const expensesBudgetsBarchartComponentRef = this.container.createComponent(missionFeedbackFactory);
      expensesBudgetsBarchartComponentRef.instance.data = { ...this.data };
      expensesBudgetsBarchartComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      expensesBudgetsBarchartComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  closeWindow() {
    this.closeEvent.emit('close');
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
}
