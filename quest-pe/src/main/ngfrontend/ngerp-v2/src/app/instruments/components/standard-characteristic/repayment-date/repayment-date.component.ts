import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { InterestDueDate } from 'src/app/instruments/models/interest-due-date';
import { RepaymentDate } from 'src/app/instruments/models/repayment-date';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';
import { AmortizationType } from '../../../models/amortization-type.enum';
import { isNil } from 'lodash';

@Component({
  selector: 'app-repayment-date',
  templateUrl: './repayment-date.component.html',
  styleUrls: ['./repayment-date.component.css'],
})
export class RepaymentDateComponent extends AuditComponent implements OnInit {
  constructor(
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  submitted = false;
  repaymentDate: RepaymentDate;
  instrumentType: InstrumentTypeEnum;
  periodicityList = ['MONTHLY', 'QUARTERLY', 'HALF_YEARLY', 'YEARLY', 'OTHER'];
  amortizationTypes = [
    'LINEAR',
    'DEGRESSIVE',
    'BULLET',
    'CONSTANT_ANNUITIES',
    'AMORTIZATION_ON_SPECIFIC_DATES',
    'OTHER',
  ];

  ngOnInit(): void {
    this.repaymentDate = this.data.repaymentDate ? this.data.repaymentDate : new RepaymentDate();
    this.instrumentType = this.data.instrumentType ? this.data.instrumentType : null;
  }
  save() {
    this.dataChangeEvent.emit(this.repaymentDate);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }

  isOtherAmortizationType(): boolean {
    return (
      !isNil(this.repaymentDate.amortizationType) &&
      this.repaymentDate.amortizationType.toString() === 'OTHER'
    );
  }
  public readonly AmortizationType = AmortizationType;
}
