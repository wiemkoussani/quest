import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { LoanPortion } from '../../models/loan-portion';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-loan-portion-select',
  templateUrl: './loan-portion-select.component.html',
  styleUrls: ['./loan-portion-select.component.css'],
})
export class LoanPortionSelectComponent extends Window implements OnInit {
  selectedLoanPortion: LoanPortion;
  constructor(private globalMessageService: GlobalMessageService) {
    super();
  }

  ngOnInit() {
    console.log(this.data);
    this.data.loan.portions.forEach((element) => {
      element.selected = false;
    });
    if (!isNil(this.data.selectedPortion)) {
      this.data.loan.portions
        .filter((elt) => elt.id == this.data.selectedPortion.id)
        .map((portion) => (portion.selected = true));
    }
  }

  onPortionSelect(event, index) {
    console.log(event);
    if (event) {
      this.selectedLoanPortion = this.data.loan.portions[index];
      this.data.loan.portions
        .filter((elt, ind) => index != ind)
        .map((elt) => {
          elt.selected = false;
        });
    }
  }

  save() {
    console.log(this.selectedLoanPortion);
    if (isNil(this.selectedLoanPortion)) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'you must select one portion',
        'No selection found',
      );
    }
    this.dataChangeEvent.emit(this.selectedLoanPortion);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
