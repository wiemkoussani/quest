import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { WorkflowDefinition } from '../../models/workflow-definition';
import { INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { LARGE } from 'utils-lib';

import { WorkflowSnapshotGraphComponent } from './workflow-snapshot-graph/workflow-snapshot-graph.component';
import { MatrixTransition } from '../../../workflow/models/matrix-transition';
import { TransitionItem } from '../../../workflow/models/transition-item';
import { OverlayPanel } from 'primeng/overlaypanel';
import {
  CompanyDynamicStatusEnum,
  ComponentIdentifierForVisibilityEnum,
  STableConfig,
  TableColumn,
  TeamMember,
} from 'models-lib';
import { ChecklistInstance } from '../../../custom-checklist-builder/models/ChecklistInstance';
import { ChecklistComponent } from '../../../custom-checklist-builder/components/renderer/checklist/checklist.component';
import { WorkflowService } from '../../../workflow/services/workflow.service';
import { DealLifeCycleStepsComponent } from '../../../pipeline/components/deal-life-cycle-steps/deal-life-cycle-steps.component';
import { TranslateService } from '@ngx-translate/core';
import { TABLERecord } from 'igniteui-angular-excel';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnsWorkflowStatusService } from '../../services/table-columns-workflow-status.service';

@Component({
  selector: 'app-workflow-preview',
  templateUrl: './workflow-preview.component.html',
  styleUrls: ['./workflow-preview.component.css'],
})
export class WorkflowPreviewComponent implements OnInit {
  @ViewChild('lifeCycleStepContainerRef', { read: ViewContainerRef, static: true }) lifeCycleStepContainerRef;
  @ViewChild('teamsContainerRef', { read: ViewContainerRef, static: true }) teamsContainerRef;
  data: number;
  adjacencyMatrix: MatrixTransition[][];
  selectedTransition: TransitionItem = null;
  workflowDetails: any = { workflowDefinition: new WorkflowDefinition() };
  companyStatusColumn = [];
  tableColumns: TableColumn[] = [];
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    includeSort: true,
  };
  private numberOfTeams: number = 0;

  constructor(
    private windowService: WindowService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    private workflowService: WorkflowService,
    private cfr: ComponentFactoryResolver,
  ) {
    let translateData;
    translateService.get('WORKFLOW').subscribe((res) => {
      translateData = res;
    });

    this.companyStatusColumn = [
      { field: translateData.COMPANY_STATUS, header: 'Company Status', width: '30%' },
      { field: translateData.DEAL_STATUS_INTERVAL, header: 'Deal Status Interval', width: '45%' },
      { field: translateData.DEAL_CARDINALITY, header: 'Deal Cardinality', width: '25%' },
    ];
  }

  ngOnInit() {
    this.tableColumns = TableColumnsWorkflowStatusService.getColumnsWorkflowStatus();
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.WORKFLOW_STATUS_STABLE,
      this.tableColumns,
    );

    this.workflowService.getWorkflowDefinitionById(this.data).subscribe((res) => {
      const workflowDefinition = res;
      this.workflowDetails.workflowDefinition = workflowDefinition;
      if (workflowDefinition.statusGroup != null) {
        const statuses = workflowDefinition.transitionSnapshot.statusGroup.status.sort((a, b) =>
          a.rank > b.rank ? 1 : -1,
        );
        this.adjacencyMatrix = [];
        for (let i: number = 0; i < statuses.length; i++) {
          this.adjacencyMatrix[i] = [];
          for (let j: number = 0; j < statuses.length; j++) {
            this.adjacencyMatrix[i][j] = new MatrixTransition();
          }
        }
        const transitions: Array<TransitionItem> = JSON.parse(
          JSON.stringify(workflowDefinition.transitionSnapshot.transitionItemList),
        );
        transitions.map((transitionItem) => {
          this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['id'] =
            transitionItem.id;
          this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['active'] = true;
        });
        const statusStepsComponent = this.cfr
          .resolveComponentFactory(DealLifeCycleStepsComponent)
          .create(this.lifeCycleStepContainerRef.parentInjector);
        statusStepsComponent.instance.isPreviewMode = true;
        statusStepsComponent.instance.workflowDetails = {
          requestedStatus: null,
          dynamicLifeCycle: {
            workflowDefinition,
            workflowInstance: { currentStatus: { label: null } },
          },
        };
        this.lifeCycleStepContainerRef.insert(statusStepsComponent.hostView);
      }
      if (this.workflowDetails.workflowDefinition.customWorkflow.teamDefinition != null) {
        this.numberOfTeams = this.workflowDetails.workflowDefinition.customWorkflow.teamDefinition.teamGroupList.length;
      }
      console.log('this.workflowDetails');
      console.log(this.workflowDetails);
    });
  }

  unselectTransition() {
    this.selectedTransition = null;
  }
  showPanel(event, r, c: number, overlaypanel: OverlayPanel) {
    this.selectedTransition = this.workflowDetails.workflowDefinition.transitionSnapshot.transitionItemList.find(
      (t) => t.id == this.adjacencyMatrix[r][c]['id'],
    );
    overlaypanel.toggle(event);
  }

  generateUserIcon(validatorType: string) {
    if (validatorType == 'Simple') return "<i class='fas fa-user' style='color: #62696b'></i> ";
    return "<i class='fas fa-users' style='color: #62696b'></i> ";
  }
  extractValidatorLabelList(validators: TeamMember[]) {
    if (validators != null) {
      const labelValidators = validators.map(
        (validator) => `${this.generateUserIcon(validator.type)} ${validator.label}`,
      );
      return labelValidators.join('<br>');
    }
  }
  extractMandatoryLabelList(mandatoryFields: string[]) {
    const icon = "<i class='fas fa-star-of-life' style='color: #62696b'></i> ";
    if (mandatoryFields != null) {
      return icon + mandatoryFields.join(`<br>${icon}`);
    }
  }
  viewChecklist(checklistInstance: ChecklistInstance) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.viewChecklist;
    this.windowService.openWindowDeprecated(
      ChecklistComponent,
      { checklistInstance },
      this.windowConfigService.createConfig(
        windowConf,
        `Preview Checklist: ${checklistInstance.checklistMetaData.name}`,
      ),
    );
  }
  displayStagedStatusList(stagedStatuses: any[]) {
    return stagedStatuses.map((status) => status.label).join(', ');
  }
  companyStatusEnumToLabel(companyStatus: string): string {
    return (companyStatus[0].toUpperCase() + companyStatus.slice(1).toLowerCase()).replace('_', ' ');
  }

  getCompanyStatusIconClass(companyStatus: any) {
    switch (companyStatus) {
      case CompanyDynamicStatusEnum[CompanyDynamicStatusEnum.IDENTIFIED]: {
        return 'far fa-building';
      }
      case CompanyDynamicStatusEnum[CompanyDynamicStatusEnum.PIPELINE]: {
        return 'far fa-handshake';
      }
      case CompanyDynamicStatusEnum[CompanyDynamicStatusEnum.IN_PORTFOLIO]: {
        return 'fas fa-briefcase';
      }
      case CompanyDynamicStatusEnum[CompanyDynamicStatusEnum.EXITED]: {
        return 'fas fa-door-open';
      }
    }
  }

  isTeamsDefined() {
    return (
      this.workflowDetails.workflowDefinition.customWorkflow.teamDefinition != null &&
      this.workflowDetails.workflowDefinition.customWorkflow.teamDefinition.teamGroupList.length > 0
    );
  }

  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.WORKFLOW_STATUS_STABLE)
      .subscribe();
  }
}
