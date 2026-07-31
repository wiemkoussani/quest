import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { InterestDueDate } from 'src/app/instruments/models/interest-due-date';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';

@Component({
  selector: 'app-interest-due-date',
  templateUrl: './interest-due-date.component.html',
  styleUrls: ['./interest-due-date.component.css'],
})
export class InterestDueDateComponent extends AuditComponent implements OnInit {
  constructor(
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  submitted = false;
  interestDueDate: InterestDueDate;
  instrumentType: InstrumentTypeEnum;
  periodicityList = ['MONTHLY', 'QUARTERLY', 'SEMI_ANNUAL', 'ANNUAL', 'OTHER'];

  ngOnInit(): void {
    this.interestDueDate = this.data.interestDueDate ? this.data.interestDueDate : new InterestDueDate();
    this.instrumentType = this.data.instrumentType ? this.data.instrumentType : null;
  }
  save() {
    this.dataChangeEvent.emit(this.interestDueDate);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
