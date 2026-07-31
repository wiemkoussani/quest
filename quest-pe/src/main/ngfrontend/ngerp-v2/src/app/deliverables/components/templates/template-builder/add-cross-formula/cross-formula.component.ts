import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { DeliverableTaskService } from '../../../../services/deliverable-task.service';
import { CrossFormula } from '../../../../models/cross-formula';
import { SelectItem } from 'primeng/api';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { TemplateService } from '../../../../services/template.service';

@Component({
  selector: 'app-add-cross-formula',
  templateUrl: './cross-formula.component.html',
  styleUrls: ['./cross-formula.component.css'],
})
export class CrossFormulaComponent extends Window implements OnInit {
  parameters: { operations: SelectItem[]; templates: any; metrics: any; scenarios: any; periodicityList: any } = {
    operations: [
      { label: 'Sum', value: 'SUM' },
      { label: 'Avg', value: 'AVG' },
      { label: 'Min', value: 'MIN' },
      { label: 'Max', value: 'MAX' },
      { label: 'First', value: 'FIRST' },
      { label: 'Last', value: 'LAST' },
      { label: 'Count', value: 'COUNT' },
    ],
    templates: [],
    metrics: [],
    scenarios: [],
    periodicityList: ['Monthly', 'Quarterly', 'Semi-annually', 'Annually'],
  };
  crossFormula: CrossFormula = new CrossFormula();
  isNewCrossFormula: boolean = true;
  submitted: boolean = false;
  isAlphanumeric = true;

  constructor(
    private templateService: TemplateService,
    private deliverableTaskService: DeliverableTaskService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super();
  }

  ngOnInit() {
    if (this.data.crossFormula != null) {
      this.isNewCrossFormula = false;

      this.crossFormula = this.data.crossFormula;
      if (this.crossFormula.template != null) this.loadFirstMetricParameters(this.crossFormula.template);

      if (this.crossFormula.operation != null) {
        this.setStyle(
          this.parameters.operations.indexOf(
            this.parameters.operations.find(
              (op) => op.value.toUpperCase() == this.crossFormula.operation.toUpperCase(),
            ),
          ),
        );
      }
    }
    this.templateService.getAllTemplates().subscribe((res) => {
      res.map((template) => {
        this.parameters.templates.push(template);
      });
    });
    this.parameters.scenarios = this.parameterStorageService.periodsParameters.scenarios;
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    const isValidSave =
      this.isIdentifierValid() &&
      this.crossFormula.operation != null &&
      this.crossFormula.template != null &&
      this.crossFormula.metric != null &&
      this.crossFormula.yearStart != null &&
      this.crossFormula.yearEnd != null;
    if (isValidSave) {
      this.dataChangeEvent.emit(this.crossFormula);
      this.closeEvent.emit();
    }
  }

  isIdentifierValid() {
    if (this.crossFormula.identifier == null) {
      this.isAlphanumeric = false;
    } else if (this.crossFormula.identifier.length >= 2) {
      this.isAlphanumeric = /^[a-zA-Z0-9][-a-zA-Z_0-9 ]*[-a-zA-Z0-9_]$/.test(this.crossFormula.identifier);
    } else {
      this.isAlphanumeric = /^[a-zA-Z0-9]+$/.test(this.crossFormula.identifier);
    }
    return this.isAlphanumeric;
  }
  loadFirstMetricParameters(template: any) {
    this.parameters.metrics = [];
    this.templateService.getMetricsByTemplate(template).subscribe((res) => {
      res.map((metric) => {
        this.parameters.metrics.push(metric);
      });
    });
  }

  loadMetricParameters(template: any) {
    this.parameters.metrics = [];
    this.crossFormula.metric = null;
    this.templateService.getMetricsByTemplate(template).subscribe((res) => {
      res.map((metric) => {
        this.parameters.metrics.push(metric);
      });
    });
  }

  setStyle(index) {
    this.parameters.operations.map((item) => {
      if (this.parameters.operations.indexOf(item) == index) {
        item.styleClass = 'selected';
      } else {
        item.styleClass = '';
      }
    });
  }

  getPeriodUnit(periodicity: 'Monthly' | 'Quarterly' | 'Semi-annually' | 'Annually'): string {
    switch (periodicity) {
      case 'Annually':
        return 'year';
      case 'Monthly':
        return 'month';
      case 'Quarterly':
        return 'quarter';
      case 'Semi-annually':
        return 'half-year';
    }
  }
}
