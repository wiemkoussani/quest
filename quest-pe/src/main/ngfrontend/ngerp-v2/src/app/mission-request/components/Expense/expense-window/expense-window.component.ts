import { Component, ElementRef, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SMALL } from 'utils-lib';
import { Expense } from 'src/app/mission-request/models/Expense';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { AddExpenseComponent } from '../add-expense/add-expense.component';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { MissionRequestService } from 'src/app/mission-request/services/mission-request.service';
import { CurrencyConversionRates } from 'src/app/mission-request/models/Budget';
@Component({
  selector: 'app-expense-window',
  templateUrl: './expense-window.component.html',
  styleUrls: ['./expense-window.component.css'],
})
export class ExpenseWindowComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Input() validation: any;
  @Output() dataChangeEvent = new EventEmitter();
  @ViewChild('content', { static: false }) el!: ElementRef;
  expenses: Expense[] = [];
  expense: Expense = new Expense();
  sortParams: any[] = [];
  idCurrentUser: number;
  totalExpenses: number = 0;
  allowEdit: boolean = false;
  constructor(
    private missionRequestService: MissionRequestService,
    private missionService: MissionService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private notificationService: NotificationService,
  ) {
    this.sortParams = [
      { label: 'All Expenses', value: 'all' },
      { label: 'Expenses Per Category', value: 'perCategory' },
    ];
  }

  ngOnInit(): void {
    this.getExpenses();
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (this.data.validator != null) {
      this.idCurrentUser == this.data.validator?.id ? (this.allowEdit = true) : (this.allowEdit = false);
    }
  }

  getExpenses() {
    this.missionService.getExpenseByMissionId(this.data.id).subscribe((res) => {
      this.expenses = res;
      this.totalExpenses = this.calculateSumInEuro();
    });
  }
  addExpense(expense?) {
    let window: any;
    let makeReadOnly: boolean = false;
    expense != null ? (makeReadOnly = !this.allowEdit) : (makeReadOnly = false);
    const data = {
      expense,
      id: this.data.id,
      readOnly: makeReadOnly,
    };
    let title: string;
    expense != undefined ? (title = expense.label) : (title = 'Add Expense');
    this.windowService
      .openWindowDeprecated(AddExpenseComponent, data, this.windowConfigService.createConfig(SMALL, title))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          if (expense != null) {
            this.refresh(res);
          } else {
            this.expenses.unshift(res);
            this.data.expensesDto = this.expenses;
            this.dataChangeEvent.emit(this.data);
            this.totalExpenses = this.calculateSumInEuro();
          }
          this.data.expensesDto = this.expenses;
          this.dataChangeEvent.emit(this.data);
          window.close();
        });
      });
  }
  remove(expense) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this expense?')
      .subscribe(() => {
        this.missionService.deleteExpense(expense.id).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Expense deleted",',
            'Success',
          );
        });
        this.expenses.splice(this.expenses.indexOf(expense), 1);
        this.data.expensesDto = this.expenses;
        this.dataChangeEvent.emit(this.data);
        this.totalExpenses = this.calculateSumInEuro();
      });
  }
  refresh(other?) {
    let index = this.expenses.findIndex((c) => c.id == other.id);
    this.expenses[index] = other;
    this.totalExpenses = this.calculateSumInEuro();
  }
  accept(expense, i?) {
    if ((expense.status = 'SUBMITTED')) {
      expense.status = 'ACCEPTED';
      this.data.expensesDto = this.expenses;
      this.dataChangeEvent.emit(this.data);
      this.totalExpenses = this.calculateSumInEuro();
      this.missionService.saveExpense(expense, this.data.id).subscribe(() => {});
    }
  }
  reject(expense, i?) {
    if ((expense.status = 'SUBMITTED')) {
      expense.status = 'REJECTED';
      this.totalExpenses = this.calculateSumInEuro();
      this.missionService.saveExpense(expense, this.data.id).subscribe(() => {});
    }
  }
  allowActions(expense) {
    return (
      (expense.status == 'DRAFT' || expense.status == 'SUBMITTED') && this.idCurrentUser == this.data.validator?.id
    );
  }
  calculateSumInEuro() {
    let sumInEuro = 0;
    let acceptedExpenses = this.expenses.filter((exp) => exp.status == 'ACCEPTED');
    for (const expense of acceptedExpenses) {
      const currency = expense.currency.name;
      const conversionRate = CurrencyConversionRates[currency];

      if (conversionRate) {
        sumInEuro += expense.cost * conversionRate;
      } else {
        console.warn(`Conversion rate for currency ${currency} not found.`);
      }
    }
    return parseFloat(sumInEuro.toFixed(3));
  }
  getClassBasedOnValue(value): string {
    if (value == 'SUBMITTED') {
      return 'submitted';
    }
    if (value == 'ACCEPTED') {
      return 'accepted';
    }
    if (value == 'REJECTED') {
      return 'rejected';
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
}
