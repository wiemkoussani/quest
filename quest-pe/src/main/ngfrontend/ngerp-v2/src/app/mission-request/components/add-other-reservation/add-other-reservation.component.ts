import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { AuditComponent } from 'utils-lib';
import { WindowDisplayConfiguration } from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { OtherReservation } from '../../models/OtherReservation';
import { MissionRequestService } from '../../services/mission-request.service';
import { Budget } from '../../models/Budget';
import { MissionParametersService } from '../../services/mission-parameters.service';
import { MissionOtherReservationRequestsService } from '../../services/mission-other-reservation-requests.service';

@Component({
  selector: 'app-add-other-reservation',
  templateUrl: './add-other-reservation.component.html',
  styleUrls: ['./add-other-reservation.component.css'],
})
export class AddOtherReservationComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  windowDisplayConfig: WindowDisplayConfiguration;
  otherReservation: OtherReservation = new OtherReservation();
  submitted = false;
  countriesName: any[] = [];
  types: SelectItem[];
  currencies: SelectItem[];
  statusList: SelectItem[];

  constructor(
    private missionRequestService: MissionRequestService,
    private missionParametersService: MissionParametersService,
    private missionOtherReservationRequestsService: MissionOtherReservationRequestsService,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit(): void {
    this.getParameters();
    this.initializeOtherReservation();
  }

  initializeOtherReservation() {
    if (this.data.reservation == null) {
      this.otherReservation = new OtherReservation();
    } else {
      this.otherReservation = this.data.reservation;
    }
  }
  getParameters() {
    this.missionParametersService.getOtherReservationType().subscribe((res) => {
      this.types = res;
    });

    this.missionRequestService.getCountries().subscribe((res) => {
      for (let i = 0; i < res.length; i++) {
        this.countriesName.push(res[i]);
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
    this.missionOtherReservationRequestsService
      .saveOtherReservation(this.otherReservation, this.data.missionRequestId)
      .subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.cancel();
      });
  }
  cancel() {
    this.closeEvent.emit();
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  isStartDateGreaterThanEndDate(): boolean {
    return (
      this.otherReservation.startDate &&
      this.otherReservation.endDate &&
      this.otherReservation.startDate > this.otherReservation.endDate
    );
  }
}
