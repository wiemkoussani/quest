import { Component, OnInit, ViewChild } from '@angular/core';
import { ScenarioPeriod } from '../../models/scenario-period';
import { Window, WindowConfigService, WindowService } from 'window-lib';
import { ScenarioPeriodComponent } from '../scenario-period/scenario-period.component';
import { noop } from 'rxjs';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { TemplatePeriod } from '../../models/template-period';
import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { SelectItem } from 'primeng/api';
import { Parameter } from 'models-lib';

@Component({
  selector: 'app-metric-period-add',
  templateUrl: './metric-period-add.component.html',
  styleUrls: ['./metric-period-add.component.css'],
})
export class MetricPeriodAddComponent extends Window implements OnInit {
  @ViewChild(ScenarioPeriodComponent, { static: true }) scenarioPeriodComponent: ScenarioPeriodComponent;
  submitted: boolean = false;
  scenarioPeriod: ScenarioPeriod = new ScenarioPeriod();
  atEntryMetrics: boolean = false;
  associatedTemplate: TemplatePeriod[] = [];
  associatedPeriod: string[] = [];
  associatedScenario: Parameter[] = [];
  multipleScenarioPeriod: ScenarioPeriod[] = [];
  multipleScenarioPeriodList: ScenarioPeriod[] = [];
  existedScenarioPeriodList: ScenarioPeriod[] = [];
  chosenScenarioPeriods: ScenarioPeriod[] = [];
  defaultPeriod = false;
  defaultScenario = false;
  identifiers: any[] = [];
  existedPeriods: SelectItem[] = [];
  selectedPeriods: ScenarioPeriod[] = [];
  constructor(
    private metricInstanceService: MetricInstanceService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public searchService: SearchService,
  ) {
    super();
  }

  ngOnInit() {
    if (this.data.isEntry) {
      this.scenarioPeriod.identifier = 'At Entry';
      this.scenarioPeriod.periodOrDate = 'AT_ENTRY';
      this.atEntryMetrics = true;
    } else if (this.data.forcedVisibility != true) {
      this.data.relatedRule.map((choice) => {
        if (choice.period != null) this.associatedPeriod.push(choice.period);
        if (choice.period == null) this.defaultPeriod = true;
        if (choice.scenario != null) this.associatedScenario.push(choice.scenario);
        if (choice.scenario == null) this.defaultScenario = true;
      });
      if (this.defaultPeriod) this.associatedPeriod = ['Month', 'Quarter', 'Half year', 'Annual'];
      else if (this.associatedPeriod.length > 1) {
        this.associatedPeriod.filter((period, index) => this.associatedPeriod.indexOf(period) === index);
      }
      this.associatedPeriod = this.associatedPeriod.filter(
        (period, index) => this.associatedPeriod.indexOf(period) === index,
      );

      if (this.defaultScenario) this.associatedScenario = null;
      else if (this.associatedScenario.length > 1)
        this.associatedScenario = this.associatedScenario.filter(
          (scenario, index) => this.associatedScenario.indexOf(scenario) === index,
        );

      if (!isNil(this.data.isGlobal) && this.data.isGlobal && !isNil(this.data.companyId))
        this.getAllIdentifiers(this.data.companyId, this.data.category);
    }
    if (this.data.oldIdentifier != null) {
      this.scenarioPeriod.identifier = this.data.oldIdentifier;
    }
  }

  getAllIdentifiers(companyId: number, category: string) {
    this.metricInstanceService.getAllIdentifiers(companyId, category).subscribe((res) => {
      if (res.length != 0) {
        res.map((period) => {
          if (!isNil(this.data.usedIdentifiers) && this.data.usedIdentifiers.length != 0) {
            if (this.data.usedIdentifiers.indexOf(period.identifier) < 0) {
              this.existedScenarioPeriodList.push(period);
              let item: SelectItem = { value: {} };
              item.label = period.identifier;
              item.value = period;
              this.existedPeriods.push(item);
            }
          } else {
            this.existedScenarioPeriodList.push(period);
            let item: SelectItem = { label: '', value: {} };
            item.label = period.identifier;
            item.value = period;
            this.existedPeriods.push(item);
          }
        });
      }
      let map = new Map();
      this.existedPeriods.map((item) => {
        map.set(item.label, item);
      });
      this.existedPeriods = [...map.values()];
    });
  }

  /*   addIdentifier() {
    let data: any = {};
    data.companyId = this.data.companyId;
    data.relatedRule = this.data.relatedRule;
    data.category = this.data.category;
    data.isGlobal = false;
    let dto: MetricIdentifiers = new MetricIdentifiers();
    this.windowService.openWindow(MetricPeriodAddComponent, data, this.windowConfigService.extendWithDynamicTitle(MEDIUM, `Add Period Identifier`)).then(
      (window: DynamicWindowComponent) => {
        window.onDataChange.subscribe(period => {
          if (this.chosenScenarioPeriods.indexOf(period) < 0)
            this.chosenScenarioPeriods.push(period);
        })
      })
  }
  emit(event) {
    this.dataChangeEvent.emit(this.chosenScenarioPeriods);
    this.closeEvent.emit();
  } */

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    if (
      this.scenarioPeriodComponent.scenarioPeriod.identifier == '' ||
      isNil(this.scenarioPeriodComponent.scenarioPeriod.identifier)
    )
      return;
    if (this.scenarioPeriodComponent.scenarioPeriod.periodOrDate == 'Date') {
      if (
        isNil(this.scenarioPeriodComponent.scenarioPeriod.scenario) ||
        isNil(this.scenarioPeriodComponent.scenarioPeriod.yearType) ||
        this.scenarioPeriodComponent.scenarioPeriod.yearType == ''
      ) {
        return;
      }
    }
    if (!isNil(this.data.companyId))
      this.scenarioPeriodComponent.periodGroup.valid == true ? this.emitIdentifier() : noop();
    else
      this.scenarioPeriodComponent.periodGroup.valid == true
        ? this.emitIdentifierToPeriodIdentifierInputComponent()
        : noop();
  }

  emitIdentifier() {
    this.metricInstanceService
      .verifyExistIdentifier(
        this.data.companyId,
        this.scenarioPeriodComponent.scenarioPeriod.identifier,
        this.data.category,
      )
      .subscribe((res: Boolean) => {
        if (!res) {
          this.scenarioPeriodComponent.scenarioPeriod.convertTitleCaseToEnum(
            this.scenarioPeriodComponent.scenarioPeriod,
          );
          this.chosenScenarioPeriods.push(this.scenarioPeriodComponent.scenarioPeriod);
          this.dataChangeEvent.emit(this.chosenScenarioPeriods);
          this.closeEvent.emit();
        } else {
          this.scenarioPeriodComponent.duplicatedIdentifier =
            'this identifier is already exist please enter another identifier';
        }
      });
  }

  emitIdentifierToPeriodIdentifierInputComponent() {
    this.scenarioPeriodComponent.scenarioPeriod.convertTitleCaseToEnum(this.scenarioPeriodComponent.scenarioPeriod);
    this.chosenScenarioPeriods.push(this.scenarioPeriodComponent.scenarioPeriod);
    this.dataChangeEvent.emit(this.chosenScenarioPeriods);
    this.closeEvent.emit();
  }
}
