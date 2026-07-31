import { Component, OnInit } from '@angular/core';
import { DeliverableTaskService } from '../../services/deliverable-task.service';
import { InvestorsService } from '../../../investors/services/investors.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';

@Component({
  selector: 'app-investor-portal-config',
  templateUrl: './investor-portal-config.component.html',
  styleUrls: ['./investor-portal-config.component.css'],
})
export class InvestorPortalConfigComponent implements OnInit {
  allScenarios: { label: string; value: { id: number; label: string; rank: number } }[] = [];
  selectedScenarios: any[] = [];
  isWithoutScenarioIncluded: boolean = true;
  constructor(
    private deliverableTaskService: DeliverableTaskService,
    private investorsService: InvestorsService,
    private parameterStorageService: ParameterStorageService,
  ) {}
  ngOnInit() {
    this.allScenarios = this.parameterStorageService.periodsParameters.scenarios.map((scenario) => {
      return { label: scenario.value, value: { id: scenario.id, value: scenario.value, rank: scenario.rank } };
    });
    this.investorsService.getScenariosVisibility().subscribe((res) => {
      this.isWithoutScenarioIncluded = res.withoutScenarioIncluded;
      res.scenarios.map((s) => {
        this.selectedScenarios.push(this.allScenarios.find((scenario) => scenario.value.id == s.id));
      });
    });
    console.log(this.allScenarios);
  }

  save() {
    this.investorsService
      .saveScenariosVisibility({
        scenarios: this.selectedScenarios.map((scenario) => scenario.value),
        withoutScenarioIncluded: this.isWithoutScenarioIncluded,
      })
      .subscribe();
  }
}
