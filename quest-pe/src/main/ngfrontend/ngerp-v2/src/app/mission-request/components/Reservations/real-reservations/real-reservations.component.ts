import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SMALL } from 'utils-lib';
import { Mission } from 'src/app/mission-request/models/Mission';
import { RealOtherReservation } from 'src/app/mission-request/models/RealOtherReservation';
import { RealTransportReservation } from 'src/app/mission-request/models/RealTransportReservation';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { isNil } from 'lodash';
import { AddRealOtherReservationComponent } from '../add-real-other-reservation/add-real-other-reservation.component';
import { AddRealTransportReservationComponent } from '../add-real-transport-reservation/add-real-transport-reservation.component';
import { NotificationService } from 'src/app/utils/services/notification.service';

@Component({
  selector: 'app-real-reservations',
  templateUrl: './real-reservations.component.html',
  styleUrls: ['./real-reservations.component.css'],
})
export class RealReservationsComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  submitted: boolean = false;
  transportReservations: RealTransportReservation[] = [];
  otherReservations: RealOtherReservation[] = [];
  transportReservationsToBeRemovedIds: any[] = [];
  otherReservationsToBeRemovedIds: any[] = [];
  idNewTransportRes = -1;
  idNewOtherRes = -1;
  tReservation: any;
  oReservation: any;
  idCurrentUser: number;
  allowEdit: boolean = false;
  mission: Mission = new Mission();
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private missionService: MissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private notificationService: NotificationService,
  ) {}

  ngOnInit(): void {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (!isNil(this.data.id)) {
      this.missionService
        .getMissionById(this.data.id)
        .toPromise()
        .then((res) => {
          this.mission = res;
          this.transportReservations = res.realTransportReservation;
          this.otherReservations = res.realOtherReservation;
        });
    }
    if (this.data.validator != null) {
      this.idCurrentUser == this.data.validator?.id ? (this.allowEdit = true) : (this.allowEdit = false);
    }
  }
  addTransportReservation() {
    let window: any;
    const data = { reservation: this.tReservation };
    this.windowService
      .openWindow(AddRealTransportReservationComponent, data, this.windowConfigService.createConfig(SMALL, 'TRANSPORT'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          res.reservation.id = this.idNewTransportRes;
          this.idNewTransportRes--;
          window.close();
          this.transportReservations.push(res.reservation);
        });
      });
  }
  addOtherReservation() {
    let window: any;
    const data = { reservation: this.oReservation };
    this.windowService
      .openWindow(
        AddRealOtherReservationComponent,
        data,
        this.windowConfigService.createConfig(SMALL, 'Other Reservation'),
      )
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          res.reservation.id = this.idNewOtherRes;
          this.idNewOtherRes--;
          window.close();
          this.otherReservations.push(res.reservation);
        });
      });
  }
  save(invalidForm: boolean) {
    this.submitted = true;

    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection",',
        'Code Injection',
      );
      return;
    }
    this.setNewReservationIds(this.transportReservations);
    this.setNewReservationIds(this.otherReservations);
    if (this.transportReservationsToBeRemovedIds.length > 0) {
      this.missionService.deleteTransportReservation(this.transportReservationsToBeRemovedIds).subscribe(() => {});
    }
    if (this.otherReservationsToBeRemovedIds.length > 0) {
      this.missionService.deleteOtherReservation(this.otherReservationsToBeRemovedIds).subscribe(() => {});
    }
    this.missionService.saveTransportReservation(this.transportReservations, this.mission.id).subscribe(() => {});
    this.missionService.saveOtherReservation(this.otherReservations, this.mission.id).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Reservations saved",',
        'Success',
      );
    });
    this.closeEvent.emit();
  }

  remove(reservation, type) {
    if (type == 'transport') {
      this.confirmationDialogService
        .displayConfirmModal('Do you really want to delete this reservation?')
        .subscribe(() => {
          if (reservation.id > 0) {
            this.transportReservationsToBeRemovedIds.push(reservation.id);
          }
          this.transportReservations.splice(this.transportReservations.indexOf(reservation), 1);
        });
    } else {
      this.confirmationDialogService
        .displayConfirmModal('Do you really want to delete this reservation?')
        .subscribe(() => {
          if (reservation.id > 0) {
            this.otherReservationsToBeRemovedIds.push(reservation.id);
          }
          this.otherReservations.splice(this.otherReservations.indexOf(reservation), 1);
        });
    }
  }
  editTransportReservation(treservation) {
    let window: any;
    const data = {
      reservation: treservation,
      readOnly: !this.allowEdit,
    };
    this.windowService
      .openWindow(AddRealTransportReservationComponent, data, this.windowConfigService.createConfig(SMALL, 'TRANSPORT'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.refresh(res, 'transport');
          window.close();
        });
      });
  }
  editOtherReservation(oreservation) {
    let window: any;
    const data = {
      reservation: oreservation,
      readOnly: !this.allowEdit,
    };
    this.windowService
      .openWindow(AddRealOtherReservationComponent, data, this.windowConfigService.createConfig(SMALL, 'OTHER'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          window.close();
          this.refresh(res, 'other');
        });
      });
  }
  refresh(other?, type?) {
    if (type == 'transport') {
      let index = this.transportReservations.findIndex((c) => c.id == other.reservation.id);
      this.transportReservations[index] = other.reservation;
    } else {
      let index = this.otherReservations.findIndex((c) => c.id == other.reservation.id);
      this.otherReservations[index] = other.reservation;
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  setNewReservationIds(reservations) {
    for (const reservation of reservations) {
      if (reservation.id < 0) {
        reservation.id = null;
      }
    }
  }
}
