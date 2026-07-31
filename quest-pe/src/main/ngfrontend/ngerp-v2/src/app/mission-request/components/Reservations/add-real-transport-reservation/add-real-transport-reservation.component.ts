import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { MissionRequestService } from 'src/app/mission-request/services/mission-request.service';
import { RealTransportReservation } from 'src/app/mission-request/models/RealTransportReservation';
import { WindowDisplayConfiguration } from 'models-lib';
import { Window } from 'window-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { MissionParametersService } from '../../../services/mission-parameters.service';

@Component({
  selector: 'app-add-real-transport-reservation',
  templateUrl: './add-real-transport-reservation.component.html',
  styleUrls: ['./add-real-transport-reservation.component.css'],
})
export class AddRealTransportReservationComponent extends Window implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  transportReservation: RealTransportReservation = new RealTransportReservation();
  windowDisplayConfig: WindowDisplayConfiguration;
  submitted: boolean = false;
  countriesName: any[] = [];
  Types: SelectItem[];
  Currencies: SelectItem[];
  paymentMethods: any[] = [];

  constructor(
    private missionRequestService: MissionRequestService,
    private missionParametersService: MissionParametersService,
    private sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super();
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit(): void {
    if (this.data.readOnly) {
      this.sharedService.initializeState('reservation');
      this.sharedService.makeReadOnly(this['renderer'], this['elementRef']);
    }

    this.getParameters();
    if (this.data.reservation == null) {
      this.transportReservation = new RealTransportReservation();
    } else {
      this.transportReservation = this.data.reservation;
    }
  }
  save(invalidForm) {
    this.submitted = true;

    if (invalidForm) {
      return;
    }
    if (this.transportReservation != null) {
      this.data.reservation = new RealTransportReservation();
      if (this.transportReservation.id != undefined) this.data.reservation.id = this.transportReservation.id;
      console.log(this.data.reservation.id);
      if (this.transportReservation.arrivalPoint != undefined)
        this.data.reservation.arrivalPoint = this.transportReservation.arrivalPoint;
      else this.data.reservation.arrivalPoint = null;
      if (this.transportReservation.departurePoint != undefined)
        this.data.reservation.departurePoint = this.transportReservation.departurePoint;
      else this.data.reservation.departurePoint = null;
      if (this.transportReservation.departureDate != undefined)
        this.data.reservation.departureDate = this.transportReservation.departureDate;
      else this.data.reservation.departureDate = null;
      if (this.transportReservation.type != undefined) this.data.reservation.type = this.transportReservation.type;
      else this.data.reservation.type = null;
      if (this.transportReservation.paymentMethod != undefined)
        this.data.reservation.paymentMethod = this.transportReservation.paymentMethod;
      else this.data.reservation.paymentMethod = null;
      if (this.transportReservation.bills != undefined) this.data.reservation.bills = this.transportReservation.bills;
      else this.data.reservation.bills = null;
    }
    this.dataChangeEvent.emit(this.data);
    console.log(this.data);
    this.closeWindow();
  }
  cancel() {
    this.closeEvent.emit();
  }
  getParameters() {
    this.missionParametersService.getTransportReservationType().subscribe((res) => {
      this.Types = res;
    });

    this.missionRequestService.getCountries().subscribe((res) => {
      for (const element of res) {
        this.countriesName.push(element);
      }
    });
    this.missionParametersService.getPaymentMethods().subscribe((res) => {
      this.paymentMethods = res;
    });
  }
}
