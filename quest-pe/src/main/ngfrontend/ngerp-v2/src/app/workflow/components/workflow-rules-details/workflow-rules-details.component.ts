import { Component, OnInit } from '@angular/core';
import { RuleParameters } from '../../../deliverables/models/rule-parameter';
import { SearchService } from '../../../utils/services/search.service';
import { isNil } from 'lodash';
import { Window } from 'window-lib';
import { WorkflowRule } from '../../models/workflow-rule';
import { MetricInstanceService } from '../../../deliverables/services/metric-instance.service';
import { CustomWorkflow } from 'models-lib';
import { DealService } from '../../../deal/services/deal.service';
import { WorkflowService } from '../../services/workflow.service';

@Component({
  selector: 'app-workflow-rules-details',
  templateUrl: './workflow-rules-details.component.html',
  styleUrls: ['./workflow-rules-details.component.css'],
})
export class WorkflowRulesDetailsComponent extends Window implements OnInit {
  rule: WorkflowRule;
  parameters: RuleParameters;
  submitted: boolean = false;
  allCustomWorkflow: CustomWorkflow[] = [];
  ranks: string[] = [];

  constructor(
    public searchService: SearchService,
    private metricInstanceService: MetricInstanceService,
    private dealService: DealService,
    private workflowService: WorkflowService,
  ) {
    super();
  }
  ngOnInit() {
    console.log(this.data.rule);
    if (this.data.rule == undefined) this.rule = new WorkflowRule();
    else this.rule = this.data.rule;
    for (let i = 1; i <= this.data.totalRecords + 1; i++) {
      this.ranks.push(`${i}`);
    }
    this.getConfigurationsParameter();
    if (this.rule.rank == null) {
      this.rule.rank = this.ranks[this.ranks.length - 1];
    }
    this.dealService.getSnapshotFilterParameters().subscribe((res) => {
      this.allCustomWorkflow = res.customWorkflows;
      if (this.rule.workflow != null)
        this.rule.workflow = this.allCustomWorkflow.find((workflow) => workflow.id == this.rule.workflow.id);
    });
  }
  save(invalid: any) {
    this.submitted = true;
    if (isNil(this.rule.name) || invalid) return;
    if (this.rule.id == null) {
      this.workflowService.saveWorkflowRule(this.rule).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    } else {
      this.workflowService.editWorkflowRule(this.rule).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }
  reset() {
    this.submitted = false;
    this.rule = new WorkflowRule();
  }
  getConfigurationsParameter() {
    this.metricInstanceService.getRuleParameters().subscribe((res) => {
      this.parameters = res;
    });
  }
}
