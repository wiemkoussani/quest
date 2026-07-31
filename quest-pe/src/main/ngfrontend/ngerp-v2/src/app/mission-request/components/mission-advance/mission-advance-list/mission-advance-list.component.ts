import { Component, ElementRef, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Table } from 'primeng/table';
import { SMALL } from 'utils-lib';
import { MissionAdvance } from 'src/app/mission-request/models/MissionAdvance';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { AddMissionAdvanceComponent } from '../add-mission-advance/add-mission-advance.component';
import { isNil } from 'lodash';
@Component({
  selector: 'app-mission-advance-list',
  templateUrl: './mission-advance-list.component.html',
  styleUrls: ['./mission-advance-list.component.css'],
})
export class MissionAdvanceListComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @ViewChild('dt', { static: true }) table: Table;
  filterWord: string;
  allowEdit: boolean = false;
  @ViewChild('content', { static: false }) el!: ElementRef;
  advances: MissionAdvance[] = [];
  displayActions: boolean = false;
  public idNewMissionAdvance = -1;
  advancesToBeRemovedIds: any[] = [];
  idCurrentUser: number;
  selectedAdvances: any[] = [];
  constructor(
    private missionService: MissionService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private notificationService: NotificationService,
  ) {}

  ngOnInit(): void {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (this.data.missionAdvances) {
      this.advances = this.data.missionAdvances;
      this.advances.sort((a, b) => b.id - a.id);
    }
    if (this.data.validator != null) {
      this.idCurrentUser == this.data.validator?.id ? (this.allowEdit = true) : (this.allowEdit = false);
    }
  }
  addAdvance(advance?) {
    let window: any;
    let makeReadOnly = false;
    advance != null ? (makeReadOnly = !this.allowEdit) : (makeReadOnly = false);
    const data = {
      advance,
      id: this.data.id,
      readOnly: makeReadOnly,
    };
    let title: string;
    advance != undefined ? (title = advance.label) : (title = 'Add Advance');
    this.windowService
      .openWindowDeprecated(AddMissionAdvanceComponent, data, this.windowConfigService.createConfig(SMALL, title))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          if (advance != null) {
            this.refresh(res);
            this.data.advancesDto = this.advances;
          } else {
            this.advances.unshift(res);
            this.data.advancesDto = this.advances;
            this.dataChangeEvent.emit(this.data);
          }
          this.dataChangeEvent.emit(this.data);
          window.close();
        });
      });
  }
  remove(advance) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this advance?')
      .subscribe(() => {
        this.missionService.deleteAdvance(advance.id).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Advance " + advance.title + " is deleted succesfully!",',
            'Success',
          );
        });
        this.advances.splice(this.advances.indexOf(advance), 1);

        this.data.missionAdvances = this.advances;
        this.dataChangeEvent.emit(this.data);
      });
  }
  refresh(other?) {
    let index = this.advances.findIndex((c) => c.id == other.id);
    this.advances[index] = other;
  }
  acceeptOrRejectAdvances(approveOrReject: boolean) {
    let notiftext = '';
    let confirmText = '';
    let status = '';
    if (approveOrReject == true) {
      notiftext = 'Advances are approved successfully';
      confirmText = 'Are you sure you want to approve these advances?';
      status = 'APPROVED';
    } else {
      notiftext = 'Advances are rejected successfully';
      confirmText = 'Are you sure you want to reject these advances?';
      status = 'REJECTED';
    }
    this.confirmationDialogService.displayConfirmModal(confirmText).subscribe(() => {
      this.missionService.approveOrRejectAdvances(this.selectedAdvances, approveOrReject).subscribe((data) => {
        this.changeAdvancesStatus(status);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'notiftext,',
          'Success',
        );
        this.displayActions = false;
        this.data.missionAdvances = this.advances;
        this.selectedAdvances = [];
        this.dataChangeEvent.emit(this.data);
      });
    });
  }

  getClassBasedOnValue(value): string {
    if (value == 'SENT') {
      return 'submitted';
    }
    if (value == 'APPROVED') {
      return 'accepted';
    }
    if (value == 'REJECTED') {
      return 'rejected';
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
  onCheckboxChange(advanceId: number, isChecked: boolean) {
    if (isChecked) {
      if (this.selectedAdvances.filter((id) => id == advanceId).length == 0) {
        this.selectedAdvances.push(advanceId);
      }
    } else {
      if (this.selectedAdvances.filter((id) => id == advanceId).length > 0) {
        this.selectedAdvances = this.selectedAdvances.filter((id) => id != advanceId);
      }
    }
    this.selectedAdvances.length > 0 ? (this.displayActions = true) : (this.displayActions = false);
  }
  changeAdvancesStatus(status) {
    for (const advance of this.advances) {
      if (this.selectedAdvances.includes(advance.id)) {
        advance.status = status;
        advance.checked = false;
      }
    }
  }
  deleteAdvances() {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete these advances?')
      .subscribe(() => {
        this.missionService.deleteAdvancesList(this.selectedAdvances).subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Advances deleted successfully!",',
            'Success',
          );
          this.displayActions = false;
          this.advances = this.advances.filter((advance) => !this.selectedAdvances.includes(advance.id));
          this.data.missionAdvances = this.advances;
          this.selectedAdvances = [];
          this.dataChangeEvent.emit(this.data);
        });
      });
  }
  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.advances;
      this.table.totalRecords = this.advances.length;
    }
  }
}
