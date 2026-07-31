import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { MessageService, SelectItem } from 'primeng/api';
import { RealOtherReservation } from 'src/app/mission-request/models/RealOtherReservation';
import { WindowDisplayConfiguration } from 'models-lib';
import { Window } from 'window-lib';
import { MissionRequestService } from 'src/app/mission-request/services/mission-request.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { MissionParametersService } from '../../../services/mission-parameters.service';
@Component({
  selector: 'app-add-real-other-reservation',
  templateUrl: './add-real-other-reservation.component.html',
  styleUrls: ['./add-real-other-reservation.component.css'],
})
export class AddRealOtherReservationComponent extends Window implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  windowDisplayConfig: WindowDisplayConfiguration;
  componentName: any;
  paymentMethods: any[] = [];
  otherReservation: RealOtherReservation = new RealOtherReservation();
  submitted = false;
  countriesName: any[] = [];
  Types: SelectItem[];
  Currencies: SelectItem[];

  constructor(
    private globalMessageService: GlobalMessageService,
    private missionRequestService: MissionRequestService,
    private missionParametersService: MissionParametersService,
    private sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super();
  }

  ngOnInit(): void {
    if (this.data.readOnly) {
      this.sharedService.initializeState('reservation');
      this.sharedService.makeReadOnly(this['renderer'], this['elementRef']);
    }
    this.getParameters();
    if (this.data.reservation == null) {
      this.otherReservation = new RealOtherReservation();
    } else {
      this.otherReservation = this.data.reservation;
    }
  }
  getParameters() {
    this.missionParametersService.getOtherReservationType().subscribe((res) => {
      this.Types = res;
    });

    this.missionRequestService.getCountries().subscribe((res) => {
      for (let i = 0; i < res.length; i++) {
        this.countriesName.push(res[i]);
      }
    });
    this.missionParametersService.getPaymentMethods().subscribe((res) => {
      this.paymentMethods = res;
    });
  }
  save(invalidForm: boolean) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    if (this.otherReservation != null) {
      this.data.reservation = new RealOtherReservation();

      if (this.otherReservation.id != undefined) this.data.reservation.id = this.otherReservation.id;
      if (this.otherReservation.startDate != undefined)
        this.data.reservation.startDate = this.otherReservation.startDate;
      else this.data.reservation.startDate = null;
      if (this.otherReservation.endDate != undefined) this.data.reservation.endDate = this.otherReservation.endDate;
      else this.data.reservation.endDate = null;
      if (this.otherReservation.place != undefined) this.data.reservation.place = this.otherReservation.place;
      else this.data.reservation.place = null;

      if (this.otherReservation.type != undefined) this.data.reservation.type = this.otherReservation.type;
      else this.data.reservation.type = null;
      if (this.otherReservation.paymentMethod != undefined)
        this.data.reservation.paymentMethod = this.otherReservation.paymentMethod;
      else this.data.reservation.paymentMethod = null;
      if (this.otherReservation.bills != undefined) this.data.reservation.bills = this.otherReservation.bills;
      else this.data.reservation.bills = null;
    }
    this.dataChangeEvent.emit(this.data);

    this.closeWindow();
  }
  cancel() {
    this.closeEvent.emit();
  }
  isStartDateGreaterThanEndDate(): boolean {
    return (
      this.otherReservation.startDate &&
      this.otherReservation.endDate &&
      this.otherReservation.startDate > this.otherReservation.endDate
    );
  }
}
