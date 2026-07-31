import { Component, ElementRef, EventEmitter, Input, OnDestroy, OnInit, Output, Renderer2 } from '@angular/core';
import { WindowService, WindowConfigService } from 'window-lib';
import { EditValidatorsComponent } from './edit-validators/edit-validators.component';
import { WorkflowService } from '../../services/workflow.service';
import { Observable, Subscription } from 'rxjs';
import { TransitionItem } from '../../models/transition-item';
import { TransitionSnapshot } from '../../models/transitionSnapshot';
import { MatrixTransition } from '../../models/matrix-transition';
import { NotificationStatusEnum, TeamGroup, EntityAuditEnum } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-validators',
  templateUrl: './validators.component.html',
  styleUrls: ['./validators.component.css'],
})
export class ValidatorsComponent extends AuditComponent implements OnInit, OnDestroy {
  @Input() data;
  isWorkflowOverwriteMode: boolean = false;
  transitionSnapshot: TransitionSnapshot = new TransitionSnapshot();
  adjacencyMatrix: MatrixTransition[][];
  customWorkflowId: number;
  workflowDefinitionId: number;
  private lastTeamGroupList: TeamGroup[];
  private subscription = new Subscription();
  @Output() closeEvent = new EventEmitter();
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
  }

  ngOnInit() {
    this.initialize();
    this.subscription.add(
      this.workflowService.$dealStatusChange.subscribe(() => {
        this.initialize();
      }),
    );
  }

  setValidatorDetails() {
    this.transitionSnapshot = this.data.validators;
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
      }
    }
    this.lastTeamGroupList = this.data.lastTeamGroupList;
  }

  viewHistory() {
    let title = 'Revisions';
    var data = {
      entity: this.transitionSnapshot,
      entityName: EntityAuditEnum.VALIDATOR,
      lastTeamGroupList: this.lastTeamGroupList,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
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
          }
        }
      }
    };
    this.isWorkflowOverwriteMode
      ? this.getTransitionSnapshotByWorkflowDefinition().subscribe(next)
      : this.workflowService.getLastTransitionSnapshotByCustomWorkflow(this.customWorkflowId).subscribe(next);
    this.isWorkflowOverwriteMode
      ? this.workflowService
          .getTeamDefinitionByWorkflowDefinition(this.workflowDefinitionId)
          .subscribe((res) => (this.lastTeamGroupList = res))
      : this.workflowService
          .getTeamDefinitionByCustomWorkflowId(this.customWorkflowId)
          .subscribe((res) => (this.lastTeamGroupList = res.teamGroupList));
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
  openValidators(r, c) {
    let title: string;
    this.translateService.get('WORKFLOW').subscribe((res) => {
      title = res.VALIDATORS;
    });
    let transitionItem;

    this.transitionSnapshot.transitionItemList.find((t) => t.id == this.adjacencyMatrix[r][c]['id']);
    if (this.data?.readOnly != null) {
      transitionItem = this.data?.validators.transitionItemList.find((t) => t.id == this.adjacencyMatrix[r][c]['id']);
    } else {
      transitionItem = this.transitionSnapshot.transitionItemList.find((t) => t.id == this.adjacencyMatrix[r][c]['id']);
    }
    if (transitionItem.validators == undefined) {
      transitionItem.validators = [];
    }
    const data = { transitionItem, lastTeamGroupList: this.lastTeamGroupList, ...this.data };
    this.windowService
      .openWindowDeprecated(EditValidatorsComponent, data, this.windowConfigService.createConfig({ width: 550 }, title))
      .then((window) => window.onDataChange.subscribe((data) => (transitionItem.validators = data)));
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
        'Validators has been updated',
        'Success',
      );
    };
    if (!this.isWorkflowOverwriteMode) {
      this.transitionSnapshot.transitionItemList.map((transitionItem) => (transitionItem.id = null));
      this.workflowService
        .saveTransitionSnapshotValidators(this.customWorkflowId, this.transitionSnapshot.transitionItemList)
        .subscribe(next);
    } else {
      const transitionsValidators = [];
      this.transitionSnapshot.transitionItemList.map((transition) =>
        transitionsValidators.push({ id: transition.id, validators: transition.validators }),
      );
      this.workflowService
        .updateTransitionsValidators(this.workflowDefinitionId, transitionsValidators)
        .subscribe(next);
    }
  }

  generateIcon(adjacencyMatrix: MatrixTransition) {
    const transitionItem = this.transitionSnapshot.transitionItemList.find((t) => t.id == adjacencyMatrix['id']);
    if (transitionItem != undefined) return transitionItem.validators.length > 0 ? 'fas fa-user-check' : 'fas fa-plus';
  }
}
