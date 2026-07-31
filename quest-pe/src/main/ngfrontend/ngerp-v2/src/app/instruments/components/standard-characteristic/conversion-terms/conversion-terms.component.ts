import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ConversionTerms } from 'src/app/instruments/models/conversion-terms';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { InterestDueDate } from 'src/app/instruments/models/interest-due-date';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-conversion-terms',
  templateUrl: './conversion-terms.component.html',
  styleUrls: ['./conversion-terms.component.css'],
})
export class ConversionTermsComponent extends AuditComponent implements OnInit {
  @Output() conversionTermsChange = new EventEmitter<ConversionTerms>();
  @Input() conversionTerms: ConversionTerms;
  submitted = false;

  @Input() instrumentType: InstrumentTypeEnum;

  constructor(private sharedAuditService: SharedAuditService, public featureToggleService: FeatureToggleService) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    if (this.conversionTerms === null) {
      this.conversionTerms = new ConversionTerms();
    }
  }

  updateConversionTerms() {
    this.conversionTermsChange.emit(this.conversionTerms);
  }
}
