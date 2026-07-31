import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { Status, EntityAuditEnum, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { WorkflowService } from '../../../workflow/services/workflow.service';
import { MessageService, SelectItem } from 'primeng/api';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { AddEditStatusComponent } from '../add-edit-status/add-edit-status.component';
import { STATUS_CONFIG } from '../../../shareholding/shareholder.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ReplaceStatusComponent } from '../replace-status/replace-status.component';

@Component({
  selector: 'app-status',
  templateUrl: './status.component.html',
  styleUrls: ['./status.component.css'],
})
export class StatusComponent implements OnInit {
  customWorkflowId: number;
  statusDialog: boolean = false;
  label: string = '';
  opertaionDialog: string;
  rank: number;
  count: number = 1;
  sts: Status = new Status();
  statuses: Status[] = [];
  initStatuses: Status[] = [];
  isSavedStatusClicked = false;
  statusOptions: SelectItem[] = [];
  splitStatusLabel: string = null;
  cashflowStatus: Status[] = [];
  statusColor: string;
  componentName: any;
  readonly defaultColor: string = '#e5ecf1';

  statusReplacementMap: Map<number, string> = new Map();
  @Output() closeEvent = new EventEmitter();
  draggedStatusIndex: any;
  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
    private workflowService: WorkflowService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.statuses = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }
  ngOnInit() {
    this.workflowService.getLastStatusGroupByCustomWorkflow(this.customWorkflowId).subscribe((res) => {
      this.statuses = res.statusList;
      this.cashflowStatus = res.cashflowStatusList;
      this.initStatuses = JSON.parse(JSON.stringify(this.statuses));
      this.statuses.sort((a, b) => (a.rank > b.rank ? 1 : -1));
      // this.statuses.map(status => {
      //   status.originalStatus = null;
      // });
      if (res.coInvForkStatus != null) this.splitStatusLabel = res.coInvForkStatus.label;
    });
    this.statusColor = this.defaultColor;
  }
  addStatus() {
    let data = { statuses: this.statuses };
    this.windowService
      .openWindowDeprecated(
        AddEditStatusComponent,
        data,
        this.windowConfigService.createConfig(STATUS_CONFIG, this.componentName.ADD),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.statuses.push(res);
          this.initStatuses = JSON.parse(JSON.stringify(this.statuses));
        });
      });
  }

  edit(s) {
    let data = { status: s, statuses: this.statuses };
    this.windowService
      .openWindowDeprecated(
        AddEditStatusComponent,
        data,
        this.windowConfigService.createConfig(STATUS_CONFIG, this.componentName.EDIT),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.reorderList();
          this.statuses.map((item) => {
            if (item.rank == res.rank) {
              if (item.id != null) {
                item.originalStatus = JSON.parse(JSON.stringify(item));
              }
              if (item.label == this.splitStatusLabel) {
                this.splitStatusLabel = res.label;
              }
              this.cashflowStatus
                .filter((status) => status.label == item.label)
                .forEach((status) => (status.label = res.label));
              this.cashflowStatus = [...this.cashflowStatus];
              item.label = res.label;
              item.color = res.color;
              item.relatedConcreteStatus = res.relatedConcreteStatus;
            }
          });
          //this.cashflowStatus = [];
        });
      });
  }
  viewHistory(status) {
    let title = 'Revisions';
    var data = { entity: status, entityName: EntityAuditEnum.DEAL_STATUS };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  reorderList() {
    this.statuses.map((item) => {
      item.rank = this.statuses.indexOf(item) + 1;
    });
  }
  saveStatus() {
    this.isSavedStatusClicked = true;
    if (this.label != '') {
      this.statusDialog = false;
      if (this.opertaionDialog == this.componentName.ADD) {
        const newStatus: Status = new Status();
        newStatus.label = this.label;
        console.log(this.statusColor);
        console.log(this.defaultColor);
        newStatus.color = this.statusColor != this.defaultColor ? this.statusColor : null;
        console.log(newStatus.color);
        //newStatus.rank = this.rank;
        newStatus.rank = this.statuses.length + 1;
        this.statuses.push(newStatus);
        this.initStatuses = JSON.parse(JSON.stringify(this.statuses));
      } else {
        this.reorderList();
        this.statuses.map((item) => {
          if (item.rank == this.sts.rank) {
            if (item.id != null) {
              item.originalStatus = JSON.parse(JSON.stringify(item));
            }
            item.label = this.label;
            item.color = this.statusColor != this.defaultColor ? this.statusColor : null;
            item.id = null;
          }
        });
      }
    }
  }

  deleteStatus(index, newStatus) {
    if (newStatus != null && this.statuses[index].id != null) {
      this.statusReplacementMap.set(this.statuses[index].id, newStatus);
      this.statusReplacementMap.forEach((label, id) => {
        if (label == this.statuses[index].label) {
          this.statusReplacementMap.set(id, newStatus);
        }
      });
    }
    if (this.statuses[index].label == this.splitStatusLabel) this.splitStatusLabel = newStatus;
    let deletedStatusLabel = this.statuses.splice(index, 1)[0].label;
    let i = this.cashflowStatus.findIndex((status) => status.label == deletedStatusLabel);
    if (i > -1) {
      this.cashflowStatus[i] = this.statuses.find((status) => status.label == newStatus);
    }
    this.cashflowStatus = [...this.cashflowStatus];
    for (let i = index; i < this.statuses.length; i++) {
      if (this.statuses[i].originalStatus === null) {
        this.statuses[i].originalStatus = JSON.parse(JSON.stringify(this.statuses[i]));
        this.statuses[i].id = null;
      }
      this.statuses[i].rank = this.statuses[i].rank - 1;
    }
  }
  delete(index) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to delete this status : ${this.statuses[index].label} ?`)
      .subscribe(() => {
        let statusIsUsed = false;
        let toBeDeletedStatus = this.statuses[index];
        for (let label in this.statusReplacementMap.values) {
          if (label == toBeDeletedStatus.label) {
            statusIsUsed = true;
            break;
          }
        }
        statusIsUsed =
          statusIsUsed ||
          this.statuses[index].id != null ||
          this.splitStatusLabel == toBeDeletedStatus.label ||
          this.cashflowStatus.find((status) => status.label == toBeDeletedStatus.label) != null;

        if (statusIsUsed) {
          let statusOptions = this.statuses.filter((el, i) => i != index).map((status) => status.label);
          this.windowService
            .openWindowDeprecated(
              ReplaceStatusComponent,
              { statusOptions },
              this.windowConfigService.createConfig(STATUS_CONFIG, 'Replace Status'),
            )
            .then((editWindow) => {
              editWindow.onDataChange.subscribe((res) => {
                this.deleteStatus(index, res);
              });
            });
        } else {
          this.deleteStatus(index, null);
        }

        //this.cashflowStatus = [];
      });
  }
  hideDialog() {
    this.statusDialog = false;
  }
  saveList() {
    if (this.statuses.length > 0) {
      this.reorderList();
      console.log('--------- Before & After Save -------------');
      console.log(this.initStatuses);
      console.log(this.statuses);
      const coInvForkStatus = this.statusOptions.find((option) => option.label == this.splitStatusLabel);
      let map = {};
      this.statusReplacementMap.forEach((value, key) => (map[key] = value));
      const statusesAndCoInvForkStatus = {
        statusList: this.statuses,
        coInvForkStatus,
        cashflowStatusList: this.cashflowStatus,
        statusReplacementMap: map,
      };
      this.workflowService.saveStatusGroup(this.customWorkflowId, statusesAndCoInvForkStatus).subscribe(
        (res) => {
          this.workflowService.getLastStatusGroupByCustomWorkflow(this.customWorkflowId).subscribe((res) => {
            this.statuses = res.statusList;
            this.cashflowStatus = res.cashflowStatusList;
            this.initStatuses = JSON.parse(JSON.stringify(this.statuses));
            this.statuses.sort((a, b) => (a.rank > b.rank ? 1 : -1));
            // this.statuses.map(status => {
            //   status.originalStatus = null;
            // });
            if (res.coInvForkStatus != null) this.splitStatusLabel = res.coInvForkStatus.label;
          });
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.WORKFLOWSTATUSES,
          );
          this.workflowService.emitWorkflowVersionChange();
          this.workflowService.refreshNewSnapshot();
        },
        (error) => {
          if (error.status === 406)
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Status label must be distinct',
            );
        },
      );
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  log() {
    console.log(this.statusOptions);
  }

  generateOptions() {
    this.statusOptions = [];
    this.statuses.map((status) => {
      this.statusOptions.push({ label: status.label, value: status.label });
    });
  }

  setDefaultStatusColor() {
    this.statusColor = this.defaultColor;
  }

  dragStart(index) {
    this.draggedStatusIndex = index;
  }

  drop(index) {
    let draggedStatus = this.statuses[this.draggedStatusIndex];
    if (this.draggedStatusIndex > index) {
      for (let i = this.draggedStatusIndex; i > index; i--) {
        this.statuses[i] = this.statuses[i - 1];
      }
    } else {
      for (let i = this.draggedStatusIndex; i < index; i++) {
        this.statuses[i] = this.statuses[i + 1];
      }
    }
    this.statuses[index] = draggedStatus;
    this.statuses.map((status, index) => (status.rank = index + 1));
  }

  dragEnd() {
    this.draggedStatusIndex = null;
  }
}
