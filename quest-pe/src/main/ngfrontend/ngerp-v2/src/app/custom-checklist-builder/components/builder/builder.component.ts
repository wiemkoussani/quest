import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { MenuItem, MessageService } from 'primeng/api';
import { CustomChecklistService } from '../../services/custom-checklist.service';
import { ChecklistInstance } from '../../models/ChecklistInstance';
import { CustomChecklist } from '../../models/CustomChecklist';
import { WorkflowService } from '../../../workflow/services/workflow.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { PanelComponent } from './panel/panel.component';
import { ItemService } from '../../services/item.service';
import { ContainerService } from '../../services/container.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-builder',
  templateUrl: './builder.component.html',
  styleUrls: ['./builder.component.css'],
})
export class BuilderComponent extends AuditComponent implements OnInit {
  @Input() form: any = {};
  @Input() data: any = { lastChecklistInstance: {}, customWorkflowId: undefined };
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  displayAddContainer = false;
  editDescription = false;
  selectedMode = 'Editor';
  definitionObj: any = { components: [] };
  customChecklist: CustomChecklist = new CustomChecklist();
  disabled = true;
  panelComponent: PanelComponent;
  constructor(
    private customChecklistService: CustomChecklistService,
    private workflowService: WorkflowService,
    private itemService: ItemService,
    private ContainerService: ContainerService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.panelComponent = new PanelComponent(ContainerService, itemService);
  }

  ngOnInit() {
    console.log('BUILDER COMPONENT');
    console.log(this.data);
    if (!this.data.readOnly) this.form = this.data.lastChecklistInstance;
    else {
      this.form =
        this.data.checklistInstance.checklistInstances[this.data.checklistInstance.checklistInstances.length - 1];
      this.form.components = JSON.parse(this.form.definition).components;
    }
  }

  saveChecklistInstance() {
    if (this.form.checklistMetaData.name !== '') {
      const checklistInstance: ChecklistInstance = this.form;
      this.definitionObj.components = this.form.components;
      checklistInstance.definition = JSON.stringify(this.definitionObj);
      this.customChecklistService
        .saveChecklistInstance(this.data.customWorkflowId, checklistInstance)
        .subscribe((res) => {
          this.closeEvent.emit();
          this.dataChangeEvent.emit();
          this.workflowService.refreshNewSnapshot();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Checklist has been updated',
            'Success',
          );
        });
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  addSection() {
    this.ContainerService.selectContainer(this.ContainerService.containers[0]);
  }
  editMode() {
    this.selectedMode = 'Editor';
  }
}
