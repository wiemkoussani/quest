import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild, ViewContainerRef } from '@angular/core';
import { INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { ChecklistsService } from 'src/app/checklists/services/checklists.service';
import { CustomChecklistService } from '../../../custom-checklist-builder/services/custom-checklist.service';
import { PipelineService } from '../../../pipeline/services/pipeline.service';
import { ChecklistComponent } from '../../../custom-checklist-builder/components/renderer/checklist/checklist.component';
import { LARGE, AuditComponent } from 'utils-lib';
import { ChecklistDataContext } from '../../../tasks/models/checklist-data-context.enum';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-checklists-window',
  templateUrl: './checklists-window.component.html',
  styleUrls: ['./checklists-window.component.css'],
})
export class ChecklistsWindowComponent extends AuditComponent implements OnInit {
  @Input() deal: any;
  @Input() workflowInstanceId: number;
  @Input() dealId: number;
  @Input() requestedStatusId: number;
  @Input() transitionItemId: number;
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  checklists: any[];
  checklistInstanceList: any[];

  constructor(
    private windowService: WindowService,
    private checklistsService: ChecklistsService,
    private windowConfigService: WindowConfigService,
    private pipelineService: PipelineService,
    private customChecklistService: CustomChecklistService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.checklistsService.getDealCheckLists(this.deal.id).subscribe((res) => {
      this.checklists = res;
    });
    if (this.deal.dynamicLifeCycle != null) {
      //   this.pipelineService.getDealById(this.deal.id).subscribe(
      //       res => {
      //         this.deal = { ...res };
      //         const workflowInstance = this.deal.dynamicLifeCycle.workflowInstance;
      //         this.briefChecklistDataList = workflowInstance.checklists.map(checklistInstance => checklistInstance.checklistInstanceDto);
      //   console.log(this.briefChecklistDataList);
      //   console.log(this.workflowInstanceId);
      // });
      this.customChecklistService
        .getChecklistInstanceListByWorkflowInstance(this.workflowInstanceId)
        .subscribe((res) => (this.checklistInstanceList = res));
    }
  }

  editCustomChecklist(checklistInstance: any) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.editCustomChecklist;
    this.customChecklistService
      .getChecklistDataByWorkflowInstanceAndChecklistInstance(this.workflowInstanceId, checklistInstance.id)
      .subscribe((checkListData) => {
        const data = {
          checkListData,
          mode: ChecklistDataContext.Edition_Mode,
          dealId: this.deal.id,
          deal: this.deal,
          isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
          documentSource: this.data?.documentSource,
          relatedToEntity: this.data?.relatedToEntity,
        };
        this.windowService.openWindowDeprecated(
          ChecklistComponent,
          data,
          this.windowConfigService.createConfig(windowConf, `Checklist ${checklistInstance.checklistMetaData.name}`),
        );
      });
  }
}
