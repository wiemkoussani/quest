import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { NominalValue } from 'src/app/instruments/models/nominal-value';
import { VotingRight } from 'src/app/instruments/models/voting-right';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-voting-right',
  templateUrl: './voting-right.component.html',
  styleUrls: ['./voting-right.component.css'],
})
export class VotingRightComponent extends AuditComponent implements OnInit {
  constructor(
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  votingRight: VotingRight;
  instrumentType: InstrumentTypeEnum;
  submitted = false;

  ngOnInit(): void {
    this.votingRight = this.data.votingRight ? this.data.votingRight : new VotingRight();
    this.instrumentType = this.data.instrumentType ? this.data.instrumentType : null;
  }

  save() {
    this.dataChangeEvent.emit(this.votingRight);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
