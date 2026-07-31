import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { WindowDisplayConfiguration } from 'models-lib';
import { OtherReservation } from '../../models/OtherReservation';
import { TransportReservation } from '../../models/TransportReservation';
@Component({
  selector: 'app-mission-reservations',
  templateUrl: './mission-reservations.component.html',
  styleUrls: ['./mission-reservations.component.css'],
})
export class MissionReservationsComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  windowDisplayConfig: WindowDisplayConfiguration;
  componentName: any;

  transportReservations: TransportReservation[] = [];
  otherReservations: OtherReservation[] = [];
  constructor(private translateService: TranslateService) {}

  ngOnInit(): void {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    if (this.data.id != null) {
      this.transportReservations = this.data.transportReservations;
      this.otherReservations = this.data.otherReservations;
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
}
