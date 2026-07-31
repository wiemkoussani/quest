import { Component, ElementRef, EventEmitter, Input, OnDestroy, OnInit, Output, Renderer2 } from '@angular/core';
import { LARGE, AuditComponent } from 'utils-lib';

import { WindowService, WindowConfigService } from 'window-lib';
import { ChecklistSelectionComponent } from './checklist-selection/checklist-selection.component';
import { WorkflowService } from '../../services/workflow.service';
import { TransitionItem } from '../../models/transition-item';
import { Observable, Subscription } from 'rxjs';
import { TransitionSnapshot } from '../../models/transitionSnapshot';
import { MatrixTransition } from '../../models/matrix-transition';
import { Status, EntityAuditEnum, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { CustomChecklistService } from '../../../custom-checklist-builder/services/custom-checklist.service';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'transitions',
  templateUrl: './transitions.component.html',
  styleUrls: ['./transitions.component.css'],
})
export class TransitionsComponent extends AuditComponent implements OnInit, OnDestroy {
   @Input() data;
  isWorkflowOverwriteMode: boolean = false;
  transitionSnapshot: TransitionSnapshot = new TransitionSnapshot();
  adjacencyMatrix: MatrixTransition[][];
  statusList: Status[] = [];
  customWorkflowId: number;
  workflowDefinitionId: number;
  private subscription = new Subscription();
  @Output() closeEvent = new EventEmitter();
  componentName: any;
  loadTransitions: boolean = false;

  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private workflowService: WorkflowService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    private customChecklistBuilder: CustomChecklistService,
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

  ngOnInit(): void {
    console.log(this.data);
    this.initialize();
    this.subscription.add(
      this.workflowService.$dealStatusChange.subscribe(() => {
        this.initialize();
      }),
    );
  }

  viewHistory() {
    let title = 'Revisions';
    var data = { entity: this.transitionSnapshot, entityName: EntityAuditEnum.TRANSITION_SNAPSHOT };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  setTransitionDetails() {
    this.transitionSnapshot = this.data.transitionSnapshot;
    if (this.transitionSnapshot.statusGroup != null) {
      const statuses = this.transitionSnapshot.statusGroup.status;
      this.statusList = statuses;
      this.adjacencyMatrix = [];
      for (let i: number = 0; i < statuses.length; i++) {
        this.adjacencyMatrix[i] = [];
        for (var j: number = 0; j < statuses.length; j++) {
          this.adjacencyMatrix[i][j] = new MatrixTransition();
        }
      }
      const transitions: Array<TransitionItem> = JSON.parse(JSON.stringify(this.transitionSnapshot.transitionItemList));
      transitions.map((transitionItem) => {
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['id'] =
          transitionItem.id;
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['active'] = true;
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['hasChecklist'] =
          transitionItem.checklistInstance != null;
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['checklistName'] =
          this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['hasChecklist']
            ? `Selected checklist: ${transitionItem.checklistInstance.checklistMetaData.name}`
            : 'Add a checklist';
        console.log(
          this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['checklistName'],
        );
      });
    }
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  initialize() {
    const next = (res) => {
      if (res != null) {
        this.transitionSnapshot = res;

        if (this.transitionSnapshot.statusGroup != null) {
          const statuses = this.transitionSnapshot.statusGroup.status;
          this.statusList = statuses;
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
          transitions.map((transitionItem) => {
            this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['id'] =
              transitionItem.id;
            this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['active'] = true;
            this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['hasChecklist'] =
              transitionItem.checklistInstance != null;
            this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['checklistName'] =
              this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['hasChecklist']
                ? this.componentName.SELECTED_CHECKLIST + transitionItem.checklistInstance.checklistMetaData.name
                : this.componentName.ADD_CHECKLIST;
          });
          console.log(this.adjacencyMatrix);
          console.log(transitions);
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

  handleCheckboxChange(r, c, $event) {
    const isUnchecked = !$event.checked;
    if (isUnchecked) {
      this.adjacencyMatrix[r][c] = new MatrixTransition();
      const transitionItem = this.transitionSnapshot.transitionItemList.find(
        (t) =>
          JSON.stringify(t.source) == JSON.stringify(this.statusList[r]) &&
          JSON.stringify(t.destination) == JSON.stringify(this.statusList[c]),
      );
      this.transitionSnapshot.transitionItemList.splice(
        this.transitionSnapshot.transitionItemList.indexOf(transitionItem),
        1,
      );
    } else {
      this.transitionSnapshot.transitionItemList.push(new TransitionItem(r, c, this.statusList));
    }
  }

  openChecklistSelection(r, c) {
    const transitionItem = this.transitionSnapshot.transitionItemList.find(
      (t) =>
        JSON.stringify(t.source) == JSON.stringify(this.statusList[r]) &&
        JSON.stringify(t.destination) == JSON.stringify(this.statusList[c]),
    );
    this.windowService
      .openWindowDeprecated(
        ChecklistSelectionComponent,
        transitionItem,
        { ...this.data },
        this.windowConfigService.createConfig(LARGE, this.componentName.SELECT_CHECKLIST),
      )
      .then((window) => {
        window.onDataChange.subscribe((customChecklist) => {
          if (customChecklist == null) {
            transitionItem.checklistInstance = null;
            this.adjacencyMatrix[r][c]['hasChecklist'] = false;
            this.adjacencyMatrix[r][c]['checklistName'] = this.componentName.ADD_CHECKLIST;
          } else {
            this.customChecklistBuilder
              .getChecklistInstanceByChecklistMetaDataId(customChecklist.id)
              .subscribe((checklistInstance) => {
                transitionItem.checklistInstance = checklistInstance;
                this.adjacencyMatrix[r][c]['hasChecklist'] = true;
                this.adjacencyMatrix[r][c]['checklistName'] =
                  this.componentName.SELECTED_CHECKLIST + transitionItem.checklistInstance.checklistMetaData.name;
              });
          }
        });
      });
  }

  cancel() {
    this.closeEvent.emit();
    this.ngOnDestroy();
  }

  save() {
    const next = () => {
      this.initialize();
      this.workflowService.emitWorkflowVersionChange();
      this.workflowService.refreshNewSnapshot();
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Edit,
        EntityEnum.TRANSITIONS,
      );
    };
    if (this.transitionSnapshot.statusGroup.status.length > 0) {
      if (!this.isWorkflowOverwriteMode) {
        console.log({ transitionSnapshotDOTtransitionItemList: this.transitionSnapshot.transitionItemList });
        this.workflowService
          .saveTransitionSnapshot(this.customWorkflowId, this.transitionSnapshot.transitionItemList)
          .subscribe(next);
      } else {
        const newTransitionsItemOnly = this.transitionSnapshot.transitionItemList.filter(
          (transitionItem) => transitionItem.id == null,
        );
        this.workflowService.addToTransitionSnapshot(this.workflowDefinitionId, newTransitionsItemOnly).subscribe(next);
      }
    }
  }
}
