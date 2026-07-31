import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NotificationStatusEnum, TableUtil, WindowDisplayConfiguration } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent, SMALL, TableDirective } from 'utils-lib';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { Budget } from '../../models/Budget';

import { MissionRequest } from '../../models/MissionRequest';
import { OtherReservation } from '../../models/OtherReservation';
import { TransportReservation } from '../../models/TransportReservation';
import { MissionRequestService } from '../../services/mission-request.service';
import { MissionService } from '../../services/mission.service';
import { AddOtherReservationComponent } from '../add-other-reservation/add-other-reservation.component';
import { AddTransportReservationComponent } from '../add-transport-reservation/add-transport-reservation.component';
import { MissionTransportReservationRequestsService } from '../../services/mission-transport-reservation-requests.service';
import { MissionOtherReservationRequestsService } from '../../services/mission-other-reservation-requests.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ReservationConfig } from '../../table-config/reservation.config';
import { isNil } from 'lodash';
import { TransportReservationFilter } from '../../models/TransportReservationFilter';
import { OtherReservationFilter } from '../../models/OtherReservationFilter';

@Component({
  selector: 'app-mission-request-reservations',
  templateUrl: './mission-request-reservations.component.html',
  styleUrls: ['./mission-request-reservations.component.css'],
})
export class MissionRequestReservationsComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  transportReservationTableUtil: TableUtil;
  otherReservationTableUtil: TableUtil;
  transportReservationTableDirective: TableDirective;
  otherReservationTableDirective: TableDirective;

  windowDisplayConfig: WindowDisplayConfiguration;
  missionReq: MissionRequest = new MissionRequest();
  tReservation: any;
  transportReservations: TransportReservation[] = [];
  otherReservations: OtherReservation[] = [];
  oReservation: any;
  displayActionButtons: boolean = false;
  idCurrentUser: number;
  countriesName: any[] = [];
  budget: Budget = new Budget();
  idNewOtherReservation: number = -1;
  idNewTransportReservation: number = -1;
  transportReservationFilter: TransportReservationFilter = new TransportReservationFilter();
  otherReservationFilter: OtherReservationFilter = new OtherReservationFilter();
  constructor(
    private missionRequestService: MissionRequestService,
    private missionService: MissionService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private missionTransportReservationRequestsService: MissionTransportReservationRequestsService,
    private missionOtherReservationRequestsService: MissionOtherReservationRequestsService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    this.initializeTableUtils();
    this.getCountriesNames();
    this.fetchAndProcessRequestById();
    this.setFields();
  }

  initializeTableUtils() {
    this.transportReservationTableUtil = new TableUtil(
      this.missionTransportReservationRequestsService.loadTransportReservationPage,
      this.missionTransportReservationRequestsService.getMissionTransportReservationRequestsTableColumns,
      null,
      ReservationConfig.getTransportReservationFieldMapping(),
    );
    this.otherReservationTableUtil = new TableUtil(
      this.missionOtherReservationRequestsService.loadOtherReservationPage,
      this.missionOtherReservationRequestsService.getMissionOtherReservationRequestsTableColumns,
      null,
      ReservationConfig.getOtherReservationFieldMapping(),
    );
  }
  setFields() {
    if (!isNil(this.data.id)) {
      this.transportReservationFilter.missionRequestId.push(this.data.id);
      this.otherReservationFilter.missionRequestId.push(this.data.id);
    }

    this.missionTransportReservationRequestsService.filter.next(this.transportReservationFilter);
    this.missionOtherReservationRequestsService.filter.next(this.otherReservationFilter);
  }

  getCountriesNames() {
    this.missionRequestService.getCountries().subscribe((res) => {
      for (const element of res) {
        this.countriesName.push(element);
      }
    });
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

  cancel() {
    this.closeEvent.emit();
  }

  closeWindow() {
    this.closeEvent.emit('close');
  }

  removeTransportReservation(reservation) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this reservation  ?')
      .subscribe(() => {
        if (reservation.id != null) {
          this.missionTransportReservationRequestsService.deleteTransportReservation(reservation.id).subscribe(() => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Reservation deleted",',
              'Success',
            );
            this.transportReservationTableDirective.reloadTable();
          });
        }
      });
  }

  removeOtherReservation(reservation) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this reservation  ?')
      .subscribe(() => {
        if (reservation.id != null) {
          this.missionOtherReservationRequestsService.deleteOtherReservation(reservation.id).subscribe(() => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Reservation deleted",',
              'Success',
            );
            this.otherReservationTableDirective.reloadTable();
          });
        }
      });
  }

  addTransportReservation() {
    let window: any;
    const data = { reservation: this.tReservation, missionRequestId: this.missionReq.id };
    this.windowService
      .openWindow(AddTransportReservationComponent, data, this.windowConfigService.createConfig(SMALL, 'TRANSPORT'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          window.close();
          this.transportReservationTableDirective.reloadTable();
        });
      });
  }

  addOtherReservation() {
    let window: any;
    const data = { reservation: this.oReservation, missionRequestId: this.missionReq.id };
    this.windowService
      .openWindow(AddOtherReservationComponent, data, this.windowConfigService.createConfig(SMALL, 'OTHER'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          window.close();
          this.otherReservationTableDirective.reloadTable();
        });
      });
  }

  editTransportReservation(treservation) {
    let window: any;
    const data = {
      reservation: treservation,
      missionRequestId: this.missionReq.id,
    };
    this.windowService
      .openWindow(AddTransportReservationComponent, data, this.windowConfigService.createConfig(SMALL, 'TRANSPORT'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.transportReservationTableDirective.reloadTable();
          window.close();
        });
      });
  }

  editOtherReservation(oreservation) {
    let window: any;
    const data = {
      reservation: oreservation,
      missionRequestId: this.missionReq.id,
    };
    this.windowService
      .openWindow(AddOtherReservationComponent, data, this.windowConfigService.createConfig(SMALL, 'OTHER'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          window.close();
          this.otherReservationTableDirective.reloadTable();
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

  getClassBasedOnValue(value): string {
    if (value == 'Pending') {
      return 'pending';
    }
    if (value == 'Cancelled') {
      return 'cancelled';
    }
    if (value == 'Approved') {
      return 'approved';
    }
    if (value == 'Rejected') {
      return 'rejected';
    }
    if (value == 'Active') {
      return 'active';
    }
  }

  private fetchAndProcessRequestById() {
    if (this.data.id != null)
      this.missionRequestService.getRequestById(this.data.id).subscribe((res) => this.processFetchedRequest(res));
  }

  private processFetchedRequest(res: any) {
    if (res.validator) {
      this.displayActionButtons = this.idCurrentUser === res.validator?.id && res.missionRequestStatus === 'SUBMITTED';
    }
    this.missionReq = res;
    this.transportReservations = this.missionReq.transportReservations;
    this.otherReservations = this.missionReq.otherReservations;
  }
}
