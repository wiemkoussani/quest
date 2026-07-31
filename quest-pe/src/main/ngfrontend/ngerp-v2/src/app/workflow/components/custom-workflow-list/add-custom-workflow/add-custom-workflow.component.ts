import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { WorkflowService } from '../../../services/workflow.service';
import { WorkflowDefinitionForm } from '../../../models/workflow-definition-form';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-add-custom-workflow',
  templateUrl: './add-custom-workflow.component.html',
  styleUrls: ['./add-custom-workflow.component.css'],
})
export class AddCustomWorkflowComponent extends AuditComponent implements OnInit {
  @ViewChild('workflowForm', { static: true }) workflowForm: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  newWorkflowForm: WorkflowDefinitionForm = new WorkflowDefinitionForm();
  isSaveBtnClicked: boolean = false;
  isDuplicate: boolean = false;
  constructor(
    private workflowService: WorkflowService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }
  ngOnInit() {
    this.workflowForm.control.markAsUntouched();
    this.workflowForm.control.markAsPristine();
  }
  cancel() {
    this.closeEvent.emit();
  }
  async saveCustomWorkflow() {
    this.isSaveBtnClicked = true;
    if (this.workflowForm.form.valid) {
      this.isDuplicate = await this.workflowService.checkWorkflowNameExistence(this.newWorkflowForm.name).toPromise();
      if (this.isDuplicate) {
        return;
      }
      this.workflowService.saveCustomWorkflow(this.newWorkflowForm).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    }
  }
}
