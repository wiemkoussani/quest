import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { AuditComponent } from 'utils-lib';
import { WindowDisplayConfiguration } from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { TransportReservation } from '../../models/TransportReservation';
import { MissionRequestService } from '../../services/mission-request.service';
import { Budget } from '../../models/Budget';
import { MissionParametersService } from '../../services/mission-parameters.service';
import { MissionTransportReservationRequestsService } from '../../services/mission-transport-reservation-requests.service';

@Component({
  selector: 'app-add-transport-reservation',
  templateUrl: './add-transport-reservation.component.html',
  styleUrls: ['./add-transport-reservation.component.css'],
})
export class AddTransportReservationComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  windowDisplayConfig: WindowDisplayConfiguration;
  transportReservation: TransportReservation = new TransportReservation();
  submitted = false;
  countriesName: any[] = [];
  types: SelectItem[];
  currencies: SelectItem[];
  classPreference: SelectItem[];
  timePreference: SelectItem[];
  statusList: SelectItem[];
  constructor(
    private missionRequestService: MissionRequestService,
    private missionParametersService: MissionParametersService,
    private missionTransportReservationRequestsService: MissionTransportReservationRequestsService,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }
  ngOnInit(): void {
    this.getParameters();
    this.initializeTransportReservation();
  }

  initializeTransportReservation() {
    if (this.data.reservation == null) {
      this.transportReservation = new TransportReservation();
    } else {
      this.transportReservation = this.data.reservation;
    }
  }
  getParameters() {
    this.missionParametersService.getTransportReservationType().subscribe((res) => {
      this.types = res;
    });
    this.missionParametersService.getTimePreference().subscribe((res) => {
      this.timePreference = res;
    });
    this.missionParametersService.getClassPreference().subscribe((res) => {
      this.classPreference = res;
    });
    this.missionRequestService.getCountries().subscribe((res) => {
      for (const element of res) {
        this.countriesName.push(element);
      }
    });
    this.missionRequestService.getCurrencies().subscribe((res) => {
      this.currencies = res;
    });
    this.missionParametersService.getReservationStatusList().subscribe((res) => {
      this.statusList = res;
    });
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    this.missionTransportReservationRequestsService
      .saveTransportReservation(this.transportReservation, this.data.missionRequestId)
      .subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.cancel();
      });
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
}
