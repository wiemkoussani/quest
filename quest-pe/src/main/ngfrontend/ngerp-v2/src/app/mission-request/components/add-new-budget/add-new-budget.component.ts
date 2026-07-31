import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { AuditComponent } from 'utils-lib';
import { WindowDisplayConfiguration } from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { Budget } from '../../models/Budget';
import { MissionRequestService } from '../../services/mission-request.service';
import { MissionParametersService } from '../../services/mission-parameters.service';
import { MissionRequestBudgetsService } from '../../services/mission-request-budgets.service';

@Component({
  selector: 'app-add-new-budget',
  templateUrl: './add-new-budget.component.html',
  styleUrls: ['./add-new-budget.component.css'],
})
export class AddNewBudgetComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  budget: Budget = new Budget();
  windowDisplayConfig: WindowDisplayConfiguration;

  submitted: boolean = false;
  disableCategory: boolean = false;

  Currencies: SelectItem[];
  budgetCategories: SelectItem[];

  constructor(
    private missionRequestService: MissionRequestService,
    private missionParametersService: MissionParametersService,
    private missionRequestBudgetsService: MissionRequestBudgetsService,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit(): void {
    this.getParameters();
    this.initializeBudget();
  }

  initializeBudget() {
    if (this.data.budget == null) {
      this.budget = new Budget();
    } else {
      this.disableCategory = true;
      this.budget = this.data.budget;
    }
  }
  getParameters() {
    this.missionRequestService.getCurrencies().subscribe((res) => {
      this.Currencies = res;
    });
    this.missionParametersService.getBudgetCategories().subscribe((res) => {
      this.budgetCategories = res;
    });
  }
  save(invalidForm: boolean) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    this.missionRequestBudgetsService.saveBudget(this.data.missionRequestId, this.budget).subscribe((res) => {
      this.dataChangeEvent.emit(this.data);
      this.closeWindow();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
  onDelete(event: any) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  existCategory() {
    if (!this.budget.category) {
      return true;
    }

    if (!this.data?.budgets?.length) {
      return false;
    }

    return this.data.budgets.some((budget) => budget.category?.value === this.budget.category.value);
  }
}
