import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Expense } from 'src/app/mission-request/models/Expense';
import { MissionRequestService } from 'src/app/mission-request/services/mission-request.service';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { Window } from 'window-lib';
import { isNil } from 'lodash';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { MissionRequestStatus } from 'src/app/mission-request/models/MissionRequestStatusEnum';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { MissionParametersService } from '../../../services/mission-parameters.service';

@Component({
  selector: 'app-add-expense',
  templateUrl: './add-expense.component.html',
  styleUrls: ['./add-expense.component.css'],
})
export class AddExpenseComponent extends Window implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  expense: Expense = new Expense();
  submitted: boolean = false;
  Currencies: any[] = [];
  expenseCategories: any[] = [];
  displayActionButtons: boolean = false;
  idCurrentUser: number;

  constructor(
    private missionRequestService: MissionRequestService,
    private missionService: MissionService,
    private missionParametersService: MissionParametersService,
    private notificationService: NotificationService,
    private globalMessageService: GlobalMessageService,
    private sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super();
  }
  ngOnInit(): void {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (this.data.readOnly == true) {
      this.sharedService.initializeState('expense');
      this.sharedService.makeReadOnly(this['renderer'], this['elementRef']);
    }
    this.getParameters();

    if (!isNil(this.data.expense)) {
      this.expense = this.data.expense;
      this.displayActionButtons =
        this.idCurrentUser == this.expense.validator?.id && this.expense.status == 'SUBMITTED';
    }
  }
  getParameters() {
    this.missionRequestService.getCurrencies().subscribe((res) => {
      this.Currencies = res;
    });
    this.missionParametersService.getBudgetCategories().subscribe((res) => {
      this.expenseCategories = res;
    });
  }
  save(invalidForm: boolean, submission: boolean) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    submission == true ? (this.expense.status = 'SUBMITTED') : (this.expense.status = 'DRAFT');
    let res: any = this.expense;
    this.missionService.saveExpense(this.expense, this.data.id).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Expense saved",',
        'Success',
      );
      submission == true ? (res.displayValidatorWindow = true) : (res.displayValidatorWindow = false);
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
  submit(invalidForm) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    this.save(invalidForm, true);
  }
  accept() {
    if ((this.expense.status = 'SUBMITTED')) {
      let status: string = 'ACCEPTED';
      this.expense.status = status;
      this.missionService.validExpense(MissionRequestStatus.ACCEPTED, this.expense.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Expense accepted",',
          'Success',
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }
  reject() {
    if ((this.expense.status = 'SUBMITTED')) {
      this.expense.status = 'REJECTED';
      this.missionService.validExpense(MissionRequestStatus.REJECTED, this.expense.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Expense rejected",',
          'Success',
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }
}
