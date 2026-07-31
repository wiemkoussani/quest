import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { InstrumentTypeEnum } from 'src/app/instruments/models/instrument-type-enum';
import { Option } from 'src/app/instruments/models/option';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';

@Component({
  selector: 'app-option',
  templateUrl: './option.component.html',
  styleUrls: ['./option.component.css'],
})
export class OptionComponent extends AuditComponent implements OnInit {
  constructor(
    private sharedAuditService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
  }

  submitted = false;
  option: Option;
  instrumentType: InstrumentTypeEnum;
  optionTypes = ['PUT', 'CALL'];
  counterPartySearchEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT, CustomSearchEntityEnum.COMPANY];

  ngOnInit(): void {
    this.option = this.data.option ? this.data.option : new Option();
    this.instrumentType = this.data.instrumentType ? this.data.instrumentType : null;
  }

  save() {
    this.dataChangeEvent.emit(this.option);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
