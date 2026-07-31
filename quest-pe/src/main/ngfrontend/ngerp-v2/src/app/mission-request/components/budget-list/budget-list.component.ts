import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TableUtil } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent, SMALL, TableDirective } from 'utils-lib';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { Budget, CurrencyConversionRates } from '../../models/Budget';
import { MissionRequest } from '../../models/MissionRequest';
import { AddNewBudgetComponent } from '../add-new-budget/add-new-budget.component';
import { DomSanitizer } from '@angular/platform-browser';
import { MissionRequestBudgetsService } from '../../services/mission-request-budgets.service';
import { BudgetConfig } from '../../table-config/budget.config';
import { TranslateService } from '@ngx-translate/core';
import { isNil } from 'lodash';
import { MissionBudgetFilter } from '../../models/MissionBudgetFilter';

@Component({
  selector: 'app-budget-list',
  templateUrl: './budget-list.component.html',
  styleUrls: ['./budget-list.component.css'],
})
export class BudgetListComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  budgetListTableUtil: TableUtil;
  budgetListTableDirective: TableDirective;
  isMission = false;
  budget: any;
  totalBudget: number = 0;
  budgetDataTranslate: any;
  budgetList: Budget[] = [];
  missionReq: MissionRequest = new MissionRequest();
  missionBudgetFilter: MissionBudgetFilter = new MissionBudgetFilter();

  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private sanitizer: DomSanitizer,
    private missionRequestBudgetService: MissionRequestBudgetsService,
    private translateService: TranslateService,
  ) {
    super(sharedService);
    this.translateService.get('MISSION.BUDGET').subscribe((res) => {
      this.budgetDataTranslate = res;
    });
  }

  ngOnInit(): void {
    this.setFields();
    this.initializeTableUtil();
    this.initializeData();
  }

  setFields() {
    if (!isNil(this.data.id)) {
      if (this.isMission) this.missionBudgetFilter.missionIds.push(this.data.id);
      else this.missionBudgetFilter.missionRequestIds.push(this.data.id);
    }

    this.missionRequestBudgetService.filter.next(this.missionBudgetFilter);
  }
  initializeData() {
    this.missionReq = this.data;
    this.budgetList = this.missionReq.budget;
    this.totalBudget = this.calculateSumInEuro(this.budgetList);
  }

  initializeTableUtil() {
    this.budgetListTableUtil = new TableUtil(
      this.missionRequestBudgetService.loadBudgetListPage,
      this.missionRequestBudgetService.getBudgetListTableColumns,
      null,
      BudgetConfig.getBudgetListFieldMapping(),
    );
  }

  addBudget() {
    let window: any;
    const data = {
      budgets: this.budgetList,
      missionRequestId: this.missionReq.id,
    };
    this.windowService
      .openWindowDeprecated(
        AddNewBudgetComponent,
        data,
        this.windowConfigService.createConfig(SMALL, this.budgetDataTranslate.NEW_BUDGET),
      )
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.budgetListTableDirective.reloadTable();
          window.close();
        });
      });
  }

  cancel() {
    this.closeEvent.emit();
  }

  remove(budget) {
    this.confirmationDialogService.displayConfirmModal(this.budgetDataTranslate.DELETE_CONFIRMATION).subscribe(() => {
      this.missionRequestBudgetService.deleteBudget(budget.id).subscribe(() => {
        this.budgetListTableDirective.reloadTable();
      });
    });
  }

  edit(budget) {
    let window: any;
    const data = {
      budget,
      missionRequestId: this.missionReq.id,
    };
    this.windowService
      .openWindow(AddNewBudgetComponent, data, this.windowConfigService.createConfig(SMALL, budget.label))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.budgetListTableDirective.reloadTable();
          window.close();
        });
      });
  }


  calculateSumInEuro(budgets) {
    let sumInEuro = 0;

    for (const budget of budgets) {
      const currency = budget.currency.name;
      const conversionRate = CurrencyConversionRates[currency];

      if (conversionRate) {
        sumInEuro += budget.value * conversionRate;
      } else {
        console.warn(`Conversion rate for currency ${currency} not found.`);
      }
    }

    return parseFloat(sumInEuro.toFixed(3));
  }
}
