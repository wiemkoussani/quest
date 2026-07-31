import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { NominalValue } from 'src/app/instruments/models/nominal-value';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-nominal-value',
  templateUrl: './nominal-value.component.html',
  styleUrls: ['./nominal-value.component.css'],
})
export class NominalValueComponent extends AuditComponent implements OnInit {
  constructor(
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  submitted = false;
  nominalValue: NominalValue;
  instrumentType: InstrumentTypeEnum;

  ngOnInit(): void {
    this.nominalValue = this.data.nominalValue ? this.data.nominalValue : new NominalValue();
    this.instrumentType = this.data.instrumentType ? this.data.instrumentType : null;
  }

  save() {
    this.dataChangeEvent.emit(this.nominalValue);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
