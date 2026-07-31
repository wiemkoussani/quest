import { Component, OnInit, Output, EventEmitter, Input } from '@angular/core';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { ProcessDefinition } from 'src/app/process-builder/models/process-definition';
import { ConfirmationDialogService, Window } from 'window-lib';
import { isUndefined } from 'lodash';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-process-catalog',
  templateUrl: './process-catalog.component.html',
  styleUrls: ['./process-catalog.component.css'],
})
export class ProcessCatalogComponent extends Window implements OnInit {
  cols = [];

  processList: ProcessDefinition[] = [];
  itemPerPage: number = 10;
  totalRecords: number;
  selectedProcess: ProcessDefinition = new ProcessDefinition();
  processPreview: ProcessDefinition = new ProcessDefinition();
  headers: any;
  submitted: boolean = false;
  @Input() isWorkflowDefinitionMode: boolean = false;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  constructor(
    private processService: ProcessInstanceService,
    private confirmationDialogService: ConfirmationDialogService,
    private featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
  ) {
    super();
    this.translateService.get('WORKFLOW').subscribe((res) => {
      this.headers = res;
    });
    this.cols = [
      { field: 'processName', header: this.headers.PROCESS_NAME, width: '60%' },
      { field: 'workflow', header: 'Workflow', width: '20%' },
      { field: 'description', header: 'Description', width: '10%' },
    ];
  }
  ngOnInit() {
    this.isWorkflowDefinitionMode = this.data.isWorkflowDefinitionMode;
    if (this.data.dealId != undefined) {
      this.processService.getProcessDefinitionListByDealId(this.data.dealId).subscribe((res) => {
        this.processList = res;
      });
    } else {
      this.processService.getProcessDefinitionListByWorkflowId(this.data.workflowId).subscribe((res) => {
        this.processList = res;
        if (
          !isUndefined(this.data.transitionItem) &&
          this.data.transitionItem.processDefinition != null &&
          !isUndefined(this.processList.find((p) => p.id == this.data.transitionItem.processDefinition.id))
        ) {
          this.selectedProcess = this.processList.find((p) => p.id == this.data.transitionItem.processDefinition.id);
        } else {
          this.selectedProcess = null;
        }
      });
    }
    this.cols[0].header = this.headers.PROCESS_NAME;
  }
  getPage(event) {
    const getProcess =
      this.data.dealId != undefined
        ? this.processService.getProcessDefinitionListByDealId(this.data.dealId)
        : this.processService.getProcessDefinitionListByWorkflowId(this.data.workflowId);
    if (event.first == 0) {
    } else {
      getProcess.subscribe((res) => {
        this.setPage(res['results'], event.first / this.itemPerPage + 1);
      });
    }
  }
  setPage(data, page) {
    let index: number = (page - 1) * this.itemPerPage;
    if (this.processList[index] == undefined) {
      data.map((checklist) => {
        this.processList[index] = checklist;
        index++;
      });
    }
  }
  launch() {
    this.submitted = true;
    if (this.selectedProcess?.id || this.isWorkflowDefinitionMode) {
      this.dataChangeEvent.emit(this.selectedProcess ? this.selectedProcess.id : null);
      this.closeEvent.emit();
    } else {
      this.confirmationDialogService.displayAlertModal('You should select a process');
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  previewProcess(process: ProcessDefinition) {
    console.log(process);
    this.processPreview = process;
  }

  rankToLetter(number: number) {
    return String.fromCharCode(96 + number);
  }
}
