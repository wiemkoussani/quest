import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { InvestVehicleVotingRight } from 'src/app/instruments/models/invest-vehicule-voting-right';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-invest-vehicule-voting-rights',
  templateUrl: './invest-vehicule-voting-rights.component.html',
  styleUrls: ['./invest-vehicule-voting-rights.component.css'],
})
export class InvestVehiculeVotingRightsComponent extends AuditComponent implements OnInit {
  constructor(
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  investVehicleVotingRight: InvestVehicleVotingRight;
  instrumentType: InstrumentTypeEnum;
  submitted = false;

  ngOnInit(): void {
    this.investVehicleVotingRight = this.data.investVehicleVotingRight
      ? this.data.investVehicleVotingRight
      : new InvestVehicleVotingRight();
    this.instrumentType = this.data.instrumentType ? this.data.instrumentType : null;
  }

  save() {
    this.dataChangeEvent.emit(this.investVehicleVotingRight);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
