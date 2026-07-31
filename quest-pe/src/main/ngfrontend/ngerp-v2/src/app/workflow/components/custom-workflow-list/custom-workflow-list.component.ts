import { Component, OnInit, ViewChild } from '@angular/core';
import { WorkflowService } from '../../services/workflow.service';
import { Table } from 'primeng/table';
import {
  ConfirmationDialogService,
  WindowService,
  WindowConfigService,
  INTRO_CONFIG_MEDIA,
  INTRO_CONFIG_ADMINISTRATION,
} from 'window-lib';
import { WorkflowConfigurationComponent } from '../workflow-configuration/workflow-configuration.component';
import { SMALL, LARGE, MEDIUM } from 'utils-lib';
import { WorkflowPreviewComponent } from '../../../config-history/components/workflow-preview/workflow-preview.component';
import { AddCustomWorkflowComponent } from './add-custom-workflow/add-custom-workflow.component';
import { isUndefined } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import {
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  NotificationStatusEnum,
  STableConfig,
} from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TableColumn } from '../../../utils/models/table-column';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnWorkflowListService } from '../../services/table-column-workflow-list.service';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
@Component({
  selector: 'app-workflow-definition-list',
  templateUrl: './custom-workflow-list.component.html',
  styleUrls: ['./custom-workflow-list.component.css'],
})
export class CustomWorkflowListComponent implements OnInit {
  tableColumns: TableColumn[] = TableColumnWorkflowListService.getTableColumns();
  stableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    isExportEnabled: false,
  };
  totalRecords: number;
  itemPerPage: number = 20;
  customWorkflowList: any[] = [];
  componentName: any;
  translationData;
  cols: any[] = [];
  @ViewChild('table', { static: true }) table: Table;
  destroyed$: Subject<{}> = new Subject();
  constructor(
    public workflowService: WorkflowService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private translateService: TranslateService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
    private confirmationDialogService: ConfirmationDialogService,
    public globalDeleteService: GlobalDeleteService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    translateService.get('WORKFLOW').subscribe((res) => {
      this.translationData = res;
    });
    this.cols = [
      { field: 'Workflow Name', header: this.translationData.WORKFLOW_NAME },
      { field: 'Workflow Description', header: this.translationData.WORKFLOW_DESCRIPTION },
    ];
  }
  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.WORKFLOW_LIST_STABLE,
      this.tableColumns,
    );
    this.loadCustomWorkflowPage();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.loadCustomWorkflowPage();
      });
  }
  openAddWorkflowDialog() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addworkflowConfig;
    this.windowService
      .openWindowDeprecated(
        AddCustomWorkflowComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CUSTOM_WORKFLOW),
      )
      .then((window) =>
        window.onDataChange.subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'New custom workflow saved',
          );
          isUndefined(this.table) ? this.loadCustomWorkflowPage() : this.loadCustomWorkflowPage(this.table.first);
        }),
      );
  }
  editCustomWorkflow(customWorkflow) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.editworkflowConfig;
    this.windowService.openWindowDeprecated(
      WorkflowConfigurationComponent,
      customWorkflow.id,
      this.windowConfigService.createConfig(windowConf, `Workflow Configuration: ${customWorkflow.name}`),
    );
  }
  viewHistory(customWorkflow) {
    let title = 'Revisions';
    console.log('id of workflooow', customWorkflow);
    var data = { entity: customWorkflow, entityName: EntityAuditEnum.CUSTOM_WORKFLOW };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  previewCustomWorkflowLatestVersion(customWorkflow) {
    this.workflowService.getLastWorkflowVersionIdByCustomWorkflow(customWorkflow.id).subscribe((res) => {
      this.windowService.openWindowDeprecated(
        WorkflowPreviewComponent,
        res.versionId,
        this.windowConfigService.createConfig(LARGE, `Preview ${customWorkflow.name} last version`),
      );
    });
  }
  loadCustomWorkflowPage(indexFirstItemPage = 0) {
    this.workflowService.getCustomWorkflowPage(indexFirstItemPage / this.itemPerPage + 1, 200).subscribe((res) => {
      if (indexFirstItemPage == 0) {
        this.totalRecords = res['count'];
        this.customWorkflowList = res['results'];
      } else {
        this.setPage(res['results'], indexFirstItemPage / this.itemPerPage + 1);
      }
    });
  }
  setPage(results, page) {
    let index: number = (page - 1) * this.itemPerPage;
    results.map((workflow) => {
      this.customWorkflowList[index] = workflow;
      index++;
    });
  }

  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.WORKFLOW_LIST_STABLE)
      .subscribe();
  }
}
