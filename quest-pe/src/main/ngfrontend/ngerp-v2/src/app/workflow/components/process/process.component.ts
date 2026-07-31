import { Component, ElementRef, EventEmitter, Input, OnDestroy, OnInit, Output, Renderer2 } from '@angular/core';
import { WindowService, WindowConfigService } from 'window-lib';
import { WorkflowService } from '../../services/workflow.service';
import { Observable, Subscription } from 'rxjs';
import { TransitionItem } from '../../models/transition-item';
import { TransitionSnapshot } from '../../models/transitionSnapshot';
import { MatrixTransition } from '../../models/matrix-transition';
import { ProcessCatalogComponent } from '../../../pipeline/components/deal-details/deal-process/process-catalog/process-catalog.component';
import { isNil } from 'lodash';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-process',
  templateUrl: './process.component.html',
  styleUrls: ['./process.component.css'],
})
export class ProcessComponent extends AuditComponent implements OnInit, OnDestroy {
  @Input() data;
  isWorkflowOverwriteMode: boolean = false;
  transitionSnapshot: TransitionSnapshot = new TransitionSnapshot();
  adjacencyMatrix: MatrixTransition[][];
  customWorkflowId: number;
  workflowDefinitionId: number;
  @Output() closeEvent = new EventEmitter();
  componentName: any;
  private subscription = new Subscription();

  constructor(
    private windowService: WindowService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    private workflowService: WorkflowService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.initialize();
    this.subscription.add(
      this.workflowService.$dealStatusChange.subscribe(() => {
        this.initialize();
      }),
    );
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  viewHistory() {
    let title = 'Revisions';
    var data = { entity: this.transitionSnapshot, entityName: EntityAuditEnum.PLANNED_PROCESS };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  initialize() {
    const next = (res) => {
      if (res != null) {
        this.transitionSnapshot = res;
        if (this.transitionSnapshot.statusGroup != null) {
          const statuses = this.transitionSnapshot.statusGroup.status.sort((a, b) => (a.rank > b.rank ? 1 : -1));
          this.adjacencyMatrix = [];
          for (let i: number = 0; i < statuses.length; i++) {
            this.adjacencyMatrix[i] = [];
            for (var j: number = 0; j < statuses.length; j++) {
              this.adjacencyMatrix[i][j] = new MatrixTransition();
            }
          }
          const transitions: Array<TransitionItem> = JSON.parse(
            JSON.stringify(this.transitionSnapshot.transitionItemList),
          );
          while (transitions.length > 0) {
            const transitionItem = transitions.pop();
            this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['id'] =
              transitionItem.id;
            this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['active'] = true;
            this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1][
              'processDefinitionName'
            ] =
              transitionItem.processDefinition != null
                ? transitionItem.processDefinition.name
                : this.componentName.ADD_PROCESS;
          }
        }
      }
    };
    this.isWorkflowOverwriteMode
      ? this.getTransitionSnapshotByWorkflowDefinition().subscribe(next)
      : this.workflowService.getLastTransitionSnapshotByCustomWorkflow(this.customWorkflowId).subscribe(next);
  }

  getTransitionSnapshotByWorkflowDefinition(): Observable<any> {
    if (this.data.readOnly) {
      return this.workflowService.getTransitionSnapshotByWorkflowDefinitionAtSpecificRevision(
        this.data.entity.id,
        this.data.revisionId,
      );
    }
    return this.workflowService.getTransitionSnapshotByWorkflowDefinition(this.workflowDefinitionId);
  }

  setProcessAudit() {
    this.transitionSnapshot = this.data.plannedProcess;

    if (this.transitionSnapshot.statusGroup != null) {
      const statuses = this.transitionSnapshot.statusGroup.status.sort((a, b) => (a.rank > b.rank ? 1 : -1));
      this.adjacencyMatrix = [];
      for (let i: number = 0; i < statuses.length; i++) {
        this.adjacencyMatrix[i] = [];
        for (var j: number = 0; j < statuses.length; j++) {
          this.adjacencyMatrix[i][j] = new MatrixTransition();
        }
      }
      const transitions: Array<TransitionItem> = JSON.parse(JSON.stringify(this.transitionSnapshot.transitionItemList));
      while (transitions.length > 0) {
        const transitionItem = transitions.pop();
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['id'] =
          transitionItem.id;
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['active'] = true;
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1][
          'processDefinitionName'
        ] = transitionItem.processDefinition != null ? transitionItem.processDefinition.name : 'Add a process';
      }
    }
  }

  openProcessCatalogWindow(r, c) {
    const transitionItem = this.transitionSnapshot.transitionItemList.find(
      (t) => t.id == this.adjacencyMatrix[r][c]['id'],
    );
    if (transitionItem.processDefinition == undefined) transitionItem.processDefinition = null;
    const data = {
      transitionItem,
      isWorkflowDefinitionMode: true,
      workflowId: this.customWorkflowId,
      readOnly: !isNil(this.data) ? this.data.readOnly : false,
    };
    this.windowService
      .openWindowDeprecated(
        ProcessCatalogComponent,
        data,
        this.windowConfigService.createConfig({ width: 550 }, this.componentName.PLANNED_PROCESS),
      )
      .then((window) =>
        window.onDataChange.subscribe((processDefinitionId) => {
          if (!isNil(processDefinitionId))
            transitionItem.processDefinition = {
              id: processDefinitionId,
              processStepList: [],
              description: '',
              name: '',
              workflow: null,
            };
          if (processDefinitionId == null) transitionItem.processDefinition = null;
        }),
      );
  }

  cancel() {
    this.closeEvent.emit();
    this.ngOnDestroy();
  }

  save() {
    const next = (res) => {
      this.initialize();
      this.workflowService.emitWorkflowVersionChange();
      this.workflowService.refreshNewSnapshot();
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Planned process has been updated',
        'Success',
      );
    };
    if (!this.isWorkflowOverwriteMode) {
      this.transitionSnapshot.transitionItemList.map((transitionItem) => (transitionItem.id = null));
      this.workflowService
        .saveTransitionSnapshotProcess(this.customWorkflowId, this.transitionSnapshot.transitionItemList)
        .subscribe(next);
    } else {
      const transitionPlannedProcess = [];
      this.transitionSnapshot.transitionItemList.map((transition) =>
        transitionPlannedProcess.push({
          id: transition.id,
          processDefinition: transition.processDefinition,
        }),
      );
      this.workflowService.updatePlannedProcess(this.workflowDefinitionId, transitionPlannedProcess).subscribe(next);
    }
  }

  generateIcon(adjacencyMatrix: MatrixTransition) {
    const transitionItem = this.transitionSnapshot.transitionItemList.find((t) => t.id == adjacencyMatrix['id']);
    if (transitionItem != undefined)
      return transitionItem.processDefinition != null ? 'fas fa-play-circle' : 'fas fa-plus';
  }
}
