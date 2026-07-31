import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { WindowService, WindowConfigService } from 'window-lib';
import { LARGE, AuditComponent } from 'utils-lib';

import { EditMondatoryComponent } from './edit-mondatory/edit-mondatory.component';
import { Observable, Subscription } from 'rxjs';
import { WorkflowService } from '../../services/workflow.service';
import { TransitionItem } from '../../models/transition-item';
import { TransitionSnapshot } from '../../models/transitionSnapshot';
import { MatrixTransition } from '../../models/matrix-transition';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-mondatory-fields',
  templateUrl: './mondatory-fields.component.html',
  styleUrls: ['./mondatory-fields.component.css'],
})
/**
 * @deprecated mandatory fields are replaced by overviewfields
 */
export class MondatoryFieldsComponent extends AuditComponent implements OnInit {
   @Input() data;
  isWorkflowOverwriteMode: boolean = false;
  transitionSnapshot: TransitionSnapshot = new TransitionSnapshot();
  adjacencyMatrix: MatrixTransition[][];
  customWorkflowId: number;
  workflowDefinitionId: number;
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

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  initialize() {
    const updateAdjacencyMatrixFunction = (res) => {
      if (res != null) {
        this.transitionSnapshot = res;

        if (this.transitionSnapshot.statusGroup != null) {
          const statusList = this.transitionSnapshot.statusGroup.status;
          this.adjacencyMatrix = [];
          for (let i: number = 0; i < statusList.length; i++) {
            this.adjacencyMatrix[i] = [];
            for (var j: number = 0; j < statusList.length; j++) {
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
          });
        }
      }
    };
    this.isWorkflowOverwriteMode
      ? this.getTransitionSnapshotByWorkflowDefinition().subscribe(updateAdjacencyMatrixFunction)
      : this.workflowService
          .getLastTransitionSnapshotByCustomWorkflow(this.customWorkflowId)
          .subscribe(updateAdjacencyMatrixFunction);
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

  setMandatoryFieldsAudit() {
    this.transitionSnapshot = this.data.mandatoryFields;
    if (this.transitionSnapshot.statusGroup != null) {
      const statusList = this.transitionSnapshot.statusGroup.status;
      this.adjacencyMatrix = [];
      for (let i: number = 0; i < statusList.length; i++) {
        this.adjacencyMatrix[i] = [];
        for (var j: number = 0; j < statusList.length; j++) {
          this.adjacencyMatrix[i][j] = new MatrixTransition();
        }
      }
      const transitions: Array<TransitionItem> = JSON.parse(JSON.stringify(this.transitionSnapshot.transitionItemList));
      transitions.map((transitionItem) => {
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['id'] =
          transitionItem.id;
        this.adjacencyMatrix[transitionItem.source.rank - 1][transitionItem.destination.rank - 1]['active'] = true;
      });
    }
  }

  viewHistory() {
    let title = 'Revisions';
    var data = { entity: this.transitionSnapshot, entityName: EntityAuditEnum.MANDATORY_FIELD };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  generateIcon(adjacencyMatrix: MatrixTransition) {
    const transitionItem = this.transitionSnapshot.transitionItemList.find((t) => t.id == adjacencyMatrix['id']);
    if (transitionItem != undefined) {
      return transitionItem.mandatoryFields.length > 0 ||
        transitionItem.dynamicICApprovalMandatoryFields.length > 0 ||
        transitionItem.dynamicSubICApprovalMandatoryFields.length > 0 ||
        transitionItem.dynamicCompanyKeyDatesMandatoryFields.length > 0 ||
        transitionItem.dynamicDealMainTermMandatoryFields.length > 0 ||
        transitionItem.customKeyFigureFields.length > 0 ||
        transitionItem.customValuationAtEntryFields.length > 0 ||
        transitionItem.customOtherDealInfoFields.length > 0 ||
        transitionItem.customDealOverviewFields.length > 0
        ? 'fas fa-star-of-life'
        : 'fas fa-plus';
    }
  }

  openWindowEditMandatoryFields(r, c) {
    let title: string;
    this.translateService.get('WORKFLOW').subscribe((res) => {
      title = res.MANDATORY_FIELDS;
    });
    let transitionItem;
    if (this.data?.readOnly != null)
      transitionItem = this.data?.mandatoryFields.transitionItemList.find(
        (t) => t.id == this.adjacencyMatrix[r][c]['id'],
      );
    else
      transitionItem = this.transitionSnapshot.transitionItemList.find((t) => t.id == this.adjacencyMatrix[r][c]['id']);

    this.windowService
      .openWindowDeprecated(EditMondatoryComponent, transitionItem, this.windowConfigService.createConfig(LARGE, title))
      .then((editMandatoryWindow) =>
        editMandatoryWindow.onDataChange.subscribe((data) => {
          transitionItem.mandatoryFields = data.mandatoryFields;
          transitionItem.dynamicICApprovalMandatoryFields = data.dynamicICApprovalMandatoryFields;
          transitionItem.dynamicSubICApprovalMandatoryFields = data.dynamicSubICApprovalMandatoryFields;
          transitionItem.dynamicCompanyKeyDatesMandatoryFields = data.dynamicCompanyKeyDatesMandatoryFields;
          transitionItem.dynamicDealMainTermMandatoryFields = data.dynamicDealMainTermMandatoryFields;
          transitionItem.customKeyFigureFields = data.customKeyFigureFields;
          transitionItem.customValuationAtEntryFields = data.customValuationAtEntryFields;
          transitionItem.customOtherDealInfoFields = data.customOtherDealInfoFields;
          transitionItem.customDealOverviewFields = data.customDealOverviewFields;
        }),
      );
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    const next = (res) => {
      this.initialize();
      this.workflowService.emitWorkflowVersionChange();
      this.workflowService.refreshNewSnapshot();
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Mandatory fields has been updated',
        'Success',
      );
      console.log(this.transitionSnapshot.transitionItemList);
    };
    if (!this.isWorkflowOverwriteMode) {
      this.transitionSnapshot.transitionItemList.map((transitionItem) => (transitionItem.id = null));
      this.workflowService
        .saveTransitionSnapshotMandatoryFields(this.customWorkflowId, this.transitionSnapshot.transitionItemList)
        .subscribe(next);
      console.log(this.transitionSnapshot.transitionItemList);
    } else {
      const transitionsMandatoryFields = [];
      this.transitionSnapshot.transitionItemList.map((transition) =>
        transitionsMandatoryFields.push({
          id: transition.id,
          mandatoryFields: transition.mandatoryFields,
          dynamicICApprovalMandatoryFields: transition.dynamicICApprovalMandatoryFields,
          dynamicSubICApprovalMandatoryFields: transition.dynamicSubICApprovalMandatoryFields,
          dynamicCompanyKeyDatesMandatoryFields: transition.dynamicCompanyKeyDatesMandatoryFields,
          dynamicDealMainTermMandatoryFields: transition.dynamicDealMainTermMandatoryFields,
        }),
      );

      this.workflowService
        .updateTransitionsMandatoryFields(this.workflowDefinitionId, transitionsMandatoryFields)
        .subscribe(next);
    }
  }
}
