import { Component, OnInit, Input } from '@angular/core';
import { DrawdownSubType } from '../../models/drawdown-sub-type';
import { isNil } from 'lodash';
import { Window } from 'window-lib';
import { NoticesService } from '../../services/notices.service';
import { InvestorCashflowType } from 'src/app/capital-calls-distributions/models/investor-cashflow-type';
import { SearchService } from 'src/app/utils/services/search.service';
import { noop } from 'rxjs';
import { ALLOCATION_TYPES } from '../../notices-config';
import { SelectItem } from 'primeng/api';
import { AllocationTypeEnum } from '../../models/allocation-type-enum';

@Component({
  selector: 'app-add-drawdown-sub-type',
  templateUrl: './add-drawdown-sub-type.component.html',
  styleUrls: ['./add-drawdown-sub-type.component.css'],
})
export class AddDrawdownSubTypeComponent extends Window implements OnInit {
  emptyAmount: any;
  submitted: boolean = false;
  drawdownSubType: DrawdownSubType = new DrawdownSubType();
  investorCashflowTypes: InvestorCashflowType[] = [];
  type: string;
  allocationTypes: SelectItem[] = ALLOCATION_TYPES;
  constructor(private noticeService: NoticesService, public searchService: SearchService) {
    super();
  }

  ngOnInit() {
    console.log(this.data);
    this.type = this.data.type;
    !isNil(this.data.entity)
      ? (this.drawdownSubType = this.data.entity)
      : (this.drawdownSubType.allocationType = this.allocationTypes[0]);
    if (!isNil(this.data.entity) && !isNil(this.data.entity.allocationType)) {
      this.drawdownSubType.allocationType = this.allocationTypes.filter(
        (type) => type.value == this.data.entity.allocationType,
      )[0];
    }
    this.getParameters(this.type);
  }

  getParameters(type) {
    this.noticeService.getInvestorCashflowTypes().subscribe((res) => (this.investorCashflowTypes = res));
  }
  isValidSave() {
    return (
      !isNil(this.drawdownSubType.label) &&
      this.drawdownSubType.label.length > 0 &&
      !isNil(this.drawdownSubType.amount) &&
      !isNil(this.drawdownSubType.investorCashflowType)
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    if (!this.isValidSave()) {
      return;
    }
    !isNil(this.drawdownSubType.allocationType)
      ? (this.drawdownSubType.allocationType = this.drawdownSubType.allocationType.value)
      : noop();
    this.dataChangeEvent.emit(this.drawdownSubType);
    this.closeEvent.emit();
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  changeLabel(type: string) {
    this.drawdownSubType.label =
      type == 'type' && isNil(this.drawdownSubType.company)
        ? this.drawdownSubType.investorCashflowType.code
        : this.drawdownSubType.company.name;
  }
  clearCompany() {
    this.drawdownSubType.company = null;
    this.drawdownSubType.label = !isNil(this.drawdownSubType.investorCashflowType)
      ? this.drawdownSubType.investorCashflowType.code
      : '';
  }
  clearType() {
    this.drawdownSubType.investorCashflowType = null;
    isNil(this.drawdownSubType.company) ? (this.drawdownSubType.label = '') : noop();
  }

  handleAllocationTypeSelect(event) {
    event.value == AllocationTypeEnum.MANUALLY ? (this.drawdownSubType.amount = 0) : noop();
  }

  isManualAllocationType(): boolean {
    return (
      !isNil(this.drawdownSubType.allocationType) &&
      this.drawdownSubType.allocationType.value == AllocationTypeEnum.MANUALLY
    );
  }
}
