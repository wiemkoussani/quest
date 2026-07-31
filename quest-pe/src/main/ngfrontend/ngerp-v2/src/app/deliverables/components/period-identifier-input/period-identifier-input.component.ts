import { Component, EventEmitter, Input, NgModule, OnInit, Output, ViewChild } from '@angular/core';
import { MetricPeriodAddComponent } from '../metric-period-add/metric-period-add.component';
import { DynamicWindowComponent, INTRO_CONFIG_PIPELINE, Window, WindowConfigService, WindowService } from 'window-lib';
import { MEDIUM, SearchDirectiveModule } from 'utils-lib';
import { ScenarioPeriod } from '../../models/scenario-period';
import { isNil } from 'lodash';
import { ScenarioPeriodModule } from '../scenario-period/scenario-period.component';
import { AutoCompleteModule, AutoComplete } from 'primeng/autocomplete';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { SearchService } from 'src/app/utils/services/search.service';
import { TranslateModule } from '@ngx-translate/core';
import { TextInputAutocompleteModule } from 'form-builder-lib';

@Component({
  selector: 'q-period-identifier-input',
  templateUrl: './period-identifier-input.component.html',
  exportAs: 'q-period-identifier-input',
  styleUrls: ['./period-identifier-input.component.css'],
})
export class PeriodIdentifierInputComponent extends Window implements OnInit {
  @Input() submitted: boolean = false;
  @Input() identifiers: ScenarioPeriod[] = [];
  @Output() identifiersChange: EventEmitter<ScenarioPeriod[]> = new EventEmitter<ScenarioPeriod[]>();
  @ViewChild('autoComplete') private autoComplete: AutoComplete;
  identifiersList: ScenarioPeriod[] = [];
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  constructor(
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    public searchSevice: SearchService,
  ) {
    super();
  }
  ngOnInit() {}
  addIdentifier() {
    const data: any = { companyId: null, relatedRule: [], isGlobal: true };
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.managePeriodIdentifier;
    this.windowService
      .openWindowDeprecated(
        MetricPeriodAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Add Period Identifier`),
      )
      .then((window: DynamicWindowComponent) => {
        window.onDataChange.subscribe((period) => {
          period.map((period) => {
            this.identifiers.push(period);
            this.identifiersList.push(period);
            this.autoComplete.inputEL.nativeElement.focus();
          });
        });
      });
  }
  catchAddedPeriodAsInput(event: ScenarioPeriod) {
    console.log({ event });
    if (event.identifier == '') {
      return;
    }
    const period: ScenarioPeriod = new ScenarioPeriod();
    Object.assign(period, event);
    this.scenarioPeriod = new ScenarioPeriod();
    if (isNil(this.identifiers.find((id) => id.identifier == period.identifier))) {
      this.identifiers.push(period);
      if (isNil(this.identifiersList.find((id) => id.identifier == period.identifier)))
        this.identifiersList.push(period);
      this.identifiersChange.emit(this.identifiers);
      this.autoComplete.inputEL.nativeElement.focus();
    }
  }

  handleIdentifiersChange($event: any) {
    this.identifiers = $event;
    this.identifiersChange.emit(this.identifiers);
  }
}
@NgModule({
  declarations: [PeriodIdentifierInputComponent],
  imports: [
    ScenarioPeriodModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    TextInputAutocompleteModule,
    FormsModule,
    CommonModule,
    TranslateModule,
  ],
  exports: [PeriodIdentifierInputComponent],
})
export class PeriodIdentifierInputModule {}
