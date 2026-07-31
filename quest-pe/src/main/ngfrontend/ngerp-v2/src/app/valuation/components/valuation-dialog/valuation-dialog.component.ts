import { Component, OnInit, Input, Output, EventEmitter, Renderer2, ElementRef } from '@angular/core';
import { Valuation } from 'src/app/valuation/models/valuation';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ValuationDTO } from 'src/app/valuation/models/valuation-dto';
import { ValuationService } from 'src/app/valuation/services/valuation.service';
import { isNil } from 'lodash';
import { FundPerformance } from 'src/app/fund/models/fund-performance';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
@Component({
  selector: 'app-valuation-dialog',
  templateUrl: './valuation-dialog.component.html',
  styleUrls: ['./valuation-dialog.component.css'],
})
export class ValuationDialogComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  fund: any;
  valuation: Valuation = new Valuation();
  valuationParameter: any;
  evaluationPerformed: boolean = false;
  fundId: number;
  emptyAssets: boolean = false;
  emptyLiabilities: boolean = false;
  submitted: boolean = false;

  constructor(
    public renderer: Renderer2,
    public elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    private valuationService: ValuationService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    console.log(this.data);
    this.valuationParameter = {
      calculationDate: new Date(),
      netIrrAfterCarried: 0,
      otherAssets: 0,
      otherLiabilities: 0,
    };
    if (this.data.isAddMode) {
      this.fund = this.data.fund;
      this.fundId = this.data.fundId;
    }
    if (this.data.isEditMode || this.data.readOnly) {
      this.editValuation(this.data.valuation);
    }
  }

  evaluateFund() {
    let id: number;
    if (this.fund != null) id = this.fund.id;
    else id = this.fundId;
    this.valuationService.evaluateFund(id, this.valuationParameter).subscribe((res) => {
      this.valuation.fundPerformance.convertToFundPerformance(res);
      //this.evaluationPerformed = true;
    });
  }

  setAuditValuation() {
    this.valuation.fundPerformance = this.data.valuation;
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  validSave(): boolean {
    return (
      !isNil(this.valuationParameter.calculationDate) &&
      this.valuationParameter.otherAssets != null &&
      this.valuationParameter.otherLiabilities != null
    );
  }

  saveValuation() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.valuation.valuationParameter = this.valuationParameter;
    let id: number;
    if (this.fund != null) id = this.fund.id;
    else id = this.fundId;
    this.valuationService.saveValuation(id, this.valuation).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  editValuation(valuation: ValuationDTO) {
    this.valuationParameter.calculationDate = valuation.calculationDate;
    //this.valuationParameter.otherAssets = valuation.otherAssets;
    //this.valuationParameter.otherLiabilities = valuation.otherLiabilities;
    this.valuationParameter.netIrrAfterCarried =
      valuation.netIrrAfterCarried != null ? valuation.netIrrAfterCarried : 0;
    this.valuation.id = valuation.id;
    this.fundId = valuation.fund.id;
    let fundPerformance = new FundPerformance();
    fundPerformance.convertToFundPerformance(valuation);
    this.valuation.fundPerformance = fundPerformance;
  }

  cancel() {
    this.closeEvent.emit();
  }
}
