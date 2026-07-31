import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { InstrumentTerm } from 'src/app/instruments/models/instrument-term';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-instrument-terms',
  templateUrl: './instrument-terms.component.html',
  styleUrls: ['./instrument-terms.component.css'],
})
export class InstrumentTermsComponent extends AuditComponent implements OnInit {
  @Output() instrumentTermChange = new EventEmitter<InstrumentTerm>();
  @Input() instrumentTerm: InstrumentTerm;
  submitted = false;
  rankings = ['SENIOR', 'JUNIOR', 'OTHER'];

  constructor(private sharedAuditService: SharedAuditService, public featureToggleService: FeatureToggleService) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    if (this.instrumentTerm === null) {
      this.instrumentTerm = new InstrumentTerm();
    }
  }

  updateInstrumentTerm() {
    this.instrumentTermChange.emit(this.instrumentTerm);
  }
}
