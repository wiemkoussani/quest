import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { ProfilesService } from 'src/app/profile/services/profiles.service';
import { MetricConfiguration } from '../../models/metric-configuration';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { tap, switchMap } from 'rxjs/operators';
import { Observable, noop } from 'rxjs';
import { isNil } from 'lodash';
import { ScenarioPeriod } from '../../models/scenario-period';
import { SelectItem } from 'primeng/api';
import { DeliverableTasksParameters } from '../../models/deliverable-tasks-params';

@Component({
  selector: 'app-metric-config-add',
  templateUrl: './metric-config-add.component.html',
  styleUrls: ['./metric-config-add.component.css'],
})
export class MetricConfigAddComponent extends Window implements OnInit {
  parameters: DeliverableTasksParameters;
  configuration: MetricConfiguration;
  multipleScenarioPeriod: ScenarioPeriod[] = [];
  multipleScenarioPeriodList: ScenarioPeriod[] = [];
  existedScenarioPeriodList: ScenarioPeriod[] = [];
  chosenScenarioPeriods: ScenarioPeriod[] = [];
  existedPeriods: SelectItem[] = [];
  hiddenPeriodsForCompanyPortal: SelectItem[] = [];
  hiddenPeriodsForInvestor: SelectItem[] = [];
  selectedPeriods: string[] = [];
  selectedPeriodsForCompanyPortal: string[] = [];
  selectedPeriodsForInvestor: string[] = [];
  constructor(private profileService: ProfilesService, private metricInstanceService: MetricInstanceService) {
    super();
    this.parameters = new DeliverableTasksParameters();
    this.configuration = new MetricConfiguration();
  }

  ngOnInit() {
    console.log(this.data);
    var rootObs: Observable<any> = this.data.isGlobal
      ? this.metricInstanceService.getCompanyMetricConfiguration(this.data.companyId, this.data.category)
      : this.metricInstanceService.getCompanyEntryMetricConfiguration(this.data.companyId);
    rootObs
      .pipe(
        tap((res) => {
          !isNil(res.id)
            ? Object.assign(this.configuration, res)
            : (this.configuration.templates = [...res.templates]);
          this.configuration.sort = this.configuration.sort ? 'true' : 'false';
          this.configuration.adaptable = this.configuration.adaptable ? 'true' : 'false';
        }),
        switchMap((_) => this.getConfigurationsParameter()),
      )
      .subscribe();
    this.getAllHiddenIdentifiers(this.data.companyId, this.data.category);
  }

  getConfigurationsParameter(): Observable<any> {
    return this.profileService.getParameterConfiguration(this.data.category, this.data.companyId).pipe(
      tap((res) => {
        this.parameters = res;
      }),
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.configuration.sort = this.configuration.sort == 'true';
    this.configuration.adaptable = this.configuration.adaptable == 'true';
    this.configuration.category = isNil(this.data.category) ? 'null' : this.data.category;
    let dataToBeEmitted: { config: MetricConfiguration; periods: ScenarioPeriod[] } = {
      config: new MetricConfiguration(),
      periods: [],
    };
    dataToBeEmitted.config = this.configuration;
    this.selectedPeriods.map((period) => {
      let senario = new ScenarioPeriod();
      senario.identifier = period;
      senario.identifier = period;
      dataToBeEmitted.periods.push(senario);
      dataToBeEmitted.config.identifiers.push(period);
    });
    this.selectedPeriodsForInvestor.map((period) => {
      dataToBeEmitted.config.hiddenIdentifiersForInvestorPortal.push(period);
    });
    this.selectedPeriodsForCompanyPortal.map((period) => {
      dataToBeEmitted.config.hiddenIdentifiersForCompanyPortal.push(period);
    });
    dataToBeEmitted.periods = dataToBeEmitted.periods.filter(
      (period, index) => dataToBeEmitted.periods.indexOf(period) === index,
    );
    dataToBeEmitted.config.identifiers = dataToBeEmitted.periods.map((value) => value.identifier);
    this.dataChangeEvent.emit(dataToBeEmitted);
    this.closeEvent.emit();
  }

  getAllHiddenIdentifiers(companyId: number, category: string) {
    this.metricInstanceService.getAllHiddenIdentifiers(companyId, category).subscribe((res) => {
      if (res != null) {
        this.exrtactPeriods(res.hiddenIdentifiers, this.existedPeriods);
        this.exrtactPeriods(res.hiddenIdentifiersForCompanyPortal, this.hiddenPeriodsForCompanyPortal);
        this.exrtactPeriods(res.hiddenIdentifiersForInvestorPortal, this.hiddenPeriodsForInvestor);
      }
    });
  }

  exrtactPeriods(list: string[], res: SelectItem[]) {
    if (list != null && list.length != 0) {
      list.map((period) => {
        let item: SelectItem = { value: {} };
        item.label = period;
        item.value = period;
        res.push(item);
      });
    }
  }

  addToList() {
    /* this.selectedPeriods.map(period => {
      if (this.multipleScenarioPeriodList.indexOf(period) < 0) {
        this.multipleScenarioPeriodList.push(period)
        this.chosenScenarioPeriods.push(period);
      }
    })
    this.existedPeriods.map(item => {
      if (this.selectedPeriods.indexOf(item.value) < 0) {
        this.multipleScenarioPeriodList = this.multipleScenarioPeriodList.filter(period => item.value !== period)
        this.chosenScenarioPeriods = this.chosenScenarioPeriods.filter(period => item.value !== period)
      }
    }) */
  }

  protected readonly top = top;
}
