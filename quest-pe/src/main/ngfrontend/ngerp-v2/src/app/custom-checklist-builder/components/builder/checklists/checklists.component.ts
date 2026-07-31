import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { LARGE } from 'utils-lib';

import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { BuilderComponent } from '../builder.component';
import { CustomChecklistService } from '../../../services/custom-checklist.service';
import { ChecklistInstance } from '../../../models/ChecklistInstance';
import {
  ComponentIdentifierForVisibilityEnum,
  NotificationStatusEnum,
  STableConfig,
  TableColumn,
  EntityAuditEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { WorkflowService } from '../../../../workflow/services/workflow.service';
import { CustomChecklist } from '../../../models/CustomChecklist';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { TableColumnCheckListBuilder } from '../../../services/table-column-check-list-builder';
import { TableColumnEditorBackendService } from '../../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-checklists',
  templateUrl: './checklists.component.html',
  styleUrls: ['./checklists.component.css'],
})
export class ChecklistsComponent implements OnInit {
  @Input() checklists = [];
  @ViewChild('fr', { static: true }) fr: any;
  @Input() customWorkflowId: number;
  //checklist = {name: '', description: '', components: [], customChecklist_id: -1};
  checklist: any = new CustomChecklist();
  nextClicked: boolean = false;
  addChecklistClicked: boolean = false;
  totalRecords: number;
  itemPerPage: number = 180;
  componentName: any;

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    includeSort: true,
    isSearchEnabled: false,
  };

  tableColumns: TableColumn[] = TableColumnCheckListBuilder.getCheckListBuilderTableColumns();

  constructor(
    private windowService: WindowService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowConfigService: WindowConfigService,
    private customChecklistService: CustomChecklistService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    private confirmationDialogService: ConfirmationDialogService,
    private workflowService: WorkflowService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.CHECK_LIST_BUILDER_STABLE,
      this.tableColumns,
    );
    this.getChecklistsList();
  }

  getChecklistsList() {
    this.customChecklistService.getCustomChecklists(1, this.itemPerPage).subscribe((res) => {
      this.totalRecords = res['count'];
      this.checklists = res['results'];
    });
  }

  addChecklist() {
    this.checklist = new CustomChecklist();
    this.addChecklistClicked = true;
    this.nextClicked = false;
    this.fr.control.markAsUntouched();
    this.fr.control.markAsPristine();
  }

  toEditor() {
    this.nextClicked = true;
    if (this.fr.form.valid) {
      this.customChecklistService.saveCustomChecklist(this.checklist).subscribe((res) => {
        this.checklist.checklistMetaData = res;
        if (this.checklist.checklistMetaData.name != '') {
          this.addChecklistClicked = false;
          const checklistInstance: ChecklistInstance = this.checklist;
          checklistInstance.definition = JSON.stringify({ components: [] });
          this.customChecklistService
            .saveChecklistInstance(this.customWorkflowId, checklistInstance)
            .subscribe((checklistInstance: any) => {
              this.customChecklistService.getCustomChecklists(1, this.itemPerPage).subscribe((res) => {
                this.totalRecords = res['count'];
                this.checklists = res['results'];
                /*----*/
                this.editChecklist(checklistInstance.checklistMetaData);
                this.workflowService.refreshNewSnapshot();
              });
            });
        }
      });
    }
  }

  editChecklist(checklist) {
    this.customChecklistService
      .getChecklistInstanceByChecklistMetaDataId(checklist.id)
      .subscribe((res: ChecklistInstance) => {
        console.log(res);
        this.windowService
          .openWindowDeprecated(
            BuilderComponent,
            {
              lastChecklistInstance: res,
              customWorkflowId: this.customWorkflowId,
            },
            this.windowConfigService.createConfig(LARGE, `${this.componentName.EDIT} ${res.checklistMetaData.name}`),
          )
          .then((window) => {
            window.onDataChange.subscribe(() => {
              this.getChecklistsList();
            });
          });
      });
  }

  viewHistory(checklist) {
    const title = 'Revisions';
    const data = {
      entity: checklist,
      entityName: EntityAuditEnum.CHECKLIST,
      customWorkflowId: this.customWorkflowId,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }
  clone(checklist) {
    console.log(checklist);
    this.customChecklistService.cloneChecklistInstance(checklist.id).subscribe((res: ChecklistInstance) => {
      console.log(res);
      this.getChecklistsList();
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Cloned successfully!',
        'Success',
      );
    });
  }
  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.CHECK_LIST_BUILDER_STABLE)
      .subscribe();
  }
}
