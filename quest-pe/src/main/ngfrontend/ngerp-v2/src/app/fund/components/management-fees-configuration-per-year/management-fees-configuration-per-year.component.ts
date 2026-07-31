import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { ManagementFeesConfiguration } from '../../models/management-fees-configuration';
import { isNil } from 'lodash';
import { ManagementFeesWrapperDto } from '../../models/management-fees-wrapper-dto';
import { ManagementFeesService } from '../../services/management-fees.service';
import { ManagementFeesInputsState } from '../../models/management-fees-inputs-state';
import { ManagementFeesDto } from '../../models/management-fees-dto';
import { SelectItem } from 'primeng/api';

@Component({
  selector: 'app-management-fees-configuration-per-year',
  templateUrl: './management-fees-configuration-per-year.component.html',
  styleUrls: ['./management-fees-configuration-per-year.component.css'],
})
export class ManagementFeesConfigurationPerYearComponent extends Window implements OnInit {
  // config: ManagementFeesConfiguration = new ManagementFeesConfiguration();
  years: SelectItem[] = [];
  submitted: boolean;
  configPerYear: Map<number, ManagementFeesConfiguration> = new Map();
  yearObj: SelectItem;
  configTestInput: Map<number, ManagementFeesConfiguration> = new Map();
  inputState: ManagementFeesInputsState = new ManagementFeesInputsState();
  includedInvestors: any[] = [{ shortName: 'inv1' }, { shortName: 'inv2' }];
  excludedInvestors: any[] = [];
  statsPerYear: ManagementFeesDto[] = [];

  constructor(private managementFeesService: ManagementFeesService) {
    super();
  }

  ngOnInit() {
    for (let i = new Date().getFullYear(); i > 2000; i--) {
      this.years.push({ label: i.toString(), value: i });
      var newConfiguration: ManagementFeesConfiguration = new ManagementFeesConfiguration();
      newConfiguration.includedInvestors = [...this.data.investors];
      this.configPerYear.set(i, newConfiguration);
      this.configTestInput.set(i, new ManagementFeesConfiguration());
    }
    this.managementFeesService.getMangementFeesConfigurationsByFund(this.data.fundId).subscribe((res) => {
      console.log(res);
      res.forEach((config) => {
        this.configPerYear.set(config.year, config);
      });
      this.yearObj = this.years[0];
    });
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onYearClear() {
    this.yearObj = null;
  }

  getConfigurationInputModel() {
    return !isNil(this.yearObj)
      ? this.configPerYear.get(this.yearObj.value)
      : new ManagementFeesConfiguration();
  }

  applyVerificationInput(year) {
    let config: ManagementFeesConfiguration = this.configPerYear.get(year);
    let applyVerificationInput = !(
      isNil(config.yearObj) &&
      isNil(config.costOfInvestment) &&
      isNil(config.beginOfInvestmentDate) &&
      isNil(config.endOfInvestmentDate) &&
      isNil(config.beginOfDivestmentDate) &&
      isNil(config.endOfDivestmentDate) &&
      isNil(config.annualFees)
    );
    if (!applyVerificationInput) this.configTestInput.set(year, new ManagementFeesConfiguration());
    return applyVerificationInput;
  }

  verifyDirtyInput(year, inputName) {
    let config: ManagementFeesConfiguration = this.configTestInput.get(year);
    return !isNil(config[inputName]) && config[inputName];
  }

  setInputAsDirty(year, input) {
    this.configTestInput.get(year)[input] = 1;
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    this.configPerYear.forEach((config, key) => {
      config.year = key;
    });
    let configs: ManagementFeesConfiguration[] = Array.from(this.configPerYear.values()).filter((configPerYear) =>
      this.validConfigPerYear(configPerYear),
    );
    console.log(configs);
    let wrapper: ManagementFeesWrapperDto = new ManagementFeesWrapperDto();
    wrapper.fundId = this.data.fundId;
    wrapper.configurationsDto = [...configs];
    this.managementFeesService.saveMangementFeesConfigurations(wrapper).subscribe(() => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  validConfigPerYear(config: ManagementFeesConfiguration): boolean {
    let requiredFields: string[] = [
      'costOfInvestment',
      'beginOfInvestmentDate',
      'endOfInvestmentDate',
      'beginOfDivestmentDate',
      'endOfDivestmentDate',
      'annualFees',
    ];
    let valid: boolean = true;
    requiredFields.map((field) => {
      valid = valid && !isNil(config[field]);
    });
    return valid;
  }

  calculateStatsPerYear() {
    this.submitted = true;
    if (!this.validConfigPerYear(this.configPerYear.get(this.yearObj.value))) return;
    this.managementFeesService
      .getStatsPerYear(this.data.fundId, this.configPerYear.get(this.yearObj.value))
      .subscribe((res) => {
        console.log(res);
        this.statsPerYear = res['results'];
      });
  }

  initStatsByYear() {
    this.statsPerYear = [];
  }

  getTotalByInvestor(contribution: ManagementFeesDto): number {
    var total: number = contribution.statsByYear.reduce(
      (sum, stat) => sum + stat.firstSemesterAmount + stat.secondSemesterAmount,
      0,
    );
    return total;
  }
}
