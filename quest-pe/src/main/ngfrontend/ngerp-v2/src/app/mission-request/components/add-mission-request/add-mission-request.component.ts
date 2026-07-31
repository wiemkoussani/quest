import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { Budget } from '../../models/Budget';

import { MissionRequest } from '../../models/MissionRequest';
import { OtherReservation } from '../../models/OtherReservation';
import { TransportReservation } from '../../models/TransportReservation';
import { MissionRequestService } from '../../services/mission-request.service';
import { MissionService } from '../../services/mission.service';
import { NotificationService } from 'src/app/utils/services/notification.service';

@Component({
  selector: 'app-add-mission-request',
  templateUrl: './add-mission-request.component.html',
  styleUrls: ['./add-mission-request.component.css'],
})
export class AddMissionRequestComponent extends AuditComponent implements OnInit {

  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  windowDisplayConfig: WindowDisplayConfiguration;
  missionReq: MissionRequest = new MissionRequest();
  transportReservations: TransportReservation[] = [];
  otherReservations: OtherReservation[] = [];
  submitted = false;
  displayActionButtons: boolean = false;
  idCurrentUser: number;
  countriesName: any[] = [];
  budget: Budget = new Budget();
  showSubmit: boolean = true;
  isFromTask: boolean = false;

  constructor(
    private missionRequestService: MissionRequestService,
    private missionService: MissionService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private notificationService: NotificationService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    this.getCurrentUserId();
    this.getParameters();
    this.fetchAndProcessRequestById();
  }
  private fetchAndProcessRequestById() {
    if (this.data.id != null)
      this.missionRequestService.getRequestById(this.data.id).subscribe((res) => this.processFetchedRequest(res));
  }

  private processFetchedRequest(res: any) {
    if (res.validator) {
      this.displayActionButtons =
        this.idCurrentUser === res.validator?.id && res.missionRequestStatus === 'SUBMITTED' && !this.isFromTask;
    }
    this.missionReq = res;
    this.transportReservations = this.missionReq.transportReservations;
    this.otherReservations = this.missionReq.otherReservations;
  }

  getCurrentUserId() {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
  }
  async saveMission(invalidForm: boolean, submission: boolean) {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      return;
    }
    this.missionReq.transportReservations = this.transportReservations;
    this.missionReq.otherReservations = this.otherReservations;
    if (this.missionReq.missionRequestStatus == null) {
      this.missionReq.missionRequestStatus = 'DRAFT';
    }
    this.missionRequestService.save(this.missionReq).subscribe(
      (res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Request had been saved successfully",',
          'Success',
        );
        this.missionReq = res;
        localStorage.setItem('idMission', this.missionReq.id.toString());
        res.displayValidator = submission;
        this.dataChangeEvent.emit(res);

        this.closeWindow();
      },
      (error) => {
        if (error.status == 400)
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Mail already exist",',
            'Error',
          );
      },
    );
  }
  getParameters() {
    this.missionRequestService.getCountries().subscribe(
      (res) => {
        for (const element of res) {
          this.countriesName.push(element);
        }
        this.countriesName = this.sortByPropertyName(this.countriesName, 'name');
      },
      (error) => {
        console.error('Error fetching countries:', error);
      },
    );
  }
  sortByPropertyName<T>(items: T[], propertyName: keyof T): T[] {
    return items.sort((a, b) => {
      const aValue = a[propertyName];
      const bValue = b[propertyName];

      if (typeof aValue === 'string' && typeof bValue === 'string') {
        return aValue.trim().localeCompare(bValue.trim());
      }

      return 0;
    });
  }
  submit(invalidForm: any) {
    this.saveMission(invalidForm, true);
  }
  accept() {
    if (this.missionReq.missionRequestStatus == 'SUBMITTED') {
      this.missionReq.missionRequestStatus = 'ACCEPTED';
      this.missionReq.transportReservations.forEach((tr) => {
        tr.id = undefined;
        if (tr.reservationBudget != null) {
          tr.reservationBudget.id = null;
        }
      });
      this.missionReq.otherReservations.forEach((or) => {
        or.id = null;
        if (or.reservationBudget != null) {
          or.reservationBudget.id = null;
        }
      });
      this.missionReq.budget.forEach((bg) => {
        bg.id = null;
      });
      this.missionReq.justifications.forEach((js) => {
        js.id = null;
      });
      this.missionService.save(this.missionReq).subscribe((res) => {
        this.dataChangeEvent.emit(res);
      });
      this.missionRequestService.removeRequest(this.missionReq.id).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeWindow();
      });
    }
  }
  async reject() {
    if (this.missionReq.missionRequestStatus == 'SUBMITTED') {
      this.missionReq.missionRequestStatus = 'REJECTED';
      await this.saveMission(false, false);
      this.missionRequestService.removeRequestTask(this.missionReq.missionTaskId).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeWindow();
      });
    }
  }
  validSave(): boolean {
    return true;
  }
  cancel() {
    this.closeEvent.emit();
  }
  closeWindow() {
    this.closeEvent.emit('close');
  }
  isStartDateGreaterThanEndDate(): boolean {
    return this.missionReq.startDate && this.missionReq.endDate && this.missionReq.startDate > this.missionReq.endDate;
  }
}
