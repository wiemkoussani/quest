import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { SpecialRightsAndTerms } from 'src/app/instruments/models/special-rights-and-terms';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-special-rights-and-terms',
  templateUrl: './special-rights-and-terms.component.html',
  styleUrls: ['./special-rights-and-terms.component.css'],
})
export class SpecialRightsAndTermsComponent extends AuditComponent implements OnInit {
  constructor(
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }
  @Input() data: {
    specialRightsAndTerms: SpecialRightsAndTerms;
    instrumentType: InstrumentTypeEnum;
  };

  specialRightsAndTerms: SpecialRightsAndTerms;
  instrumentType: InstrumentTypeEnum;
  submitted = false;

  ngOnInit(): void {
    this.specialRightsAndTerms = this.data.specialRightsAndTerms
      ? this.data.specialRightsAndTerms
      : new SpecialRightsAndTerms();
    this.instrumentType = this.data.instrumentType ? this.data.instrumentType : null;
  }

  save() {
    this.dataChangeEvent.emit(this.specialRightsAndTerms);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
