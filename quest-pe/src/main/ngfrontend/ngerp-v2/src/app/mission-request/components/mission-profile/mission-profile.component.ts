import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { WindowDisplayConfiguration, NotificationStatusEnum } from 'models-lib';
import { Mission } from '../../models/Mission';
import { OtherReservation } from '../../models/OtherReservation';
import { TransportReservation } from '../../models/TransportReservation';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { MissionRequestService } from '../../services/mission-request.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { MissionService } from '../../services/mission.service';
import { NotificationService } from 'src/app/utils/services/notification.service';

@Component({
  selector: 'app-mission-profile',
  templateUrl: './mission-profile.component.html',
  styleUrls: ['./mission-profile.component.css'],
})
export class MissionProfileComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  windowDisplayConfig: WindowDisplayConfiguration;
  componentName: any;
  tReservation: any;
  idCurrentUser: number;
  transportReservations: TransportReservation[] = [];
  transportReservationsToBeSaved: TransportReservation[] = [];
  otherReservations: OtherReservation[] = [];
  oReservation: any;
  transportCategory: any;
  otherCategory: any;
  mission: Mission = new Mission();
  countriesName: any[] = [];
  showBtn: boolean = false;
  constructor(
    private translateService: TranslateService,
    private sanitizer: DomSanitizer,
    private missionRequestService: MissionRequestService,
    private missionService: MissionService,
    public searchService: SearchService,
    private notificationService: NotificationService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit(): void {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;

    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    if (this.data.id != null) {
      this.showBtn = this.data.validator == null || this.data.validator?.id == this.idCurrentUser;
      this.mission = this.data;
      this.transportReservations = this.mission.transportReservations;
      this.otherReservations = this.mission.otherReservations;
    }
  }

  getParameters() {
    this.missionRequestService.getCountries().subscribe((res) => {
      for (let i = 0; i < res.length; i++) {
        this.countriesName.push(res[i]);
      }
    });
  }
  sanitizeHtml(html: string): SafeHtml {
    return this.sanitizer.bypassSecurityTrustHtml(html);
  }
  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }
  save(validator, validForm: boolean) {
    if (validForm == true) {
      this.missionService.submit(this.data.id, validator).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Validator defined.",',
          'Success',
        );
        this.closeEvent.emit();
        this.data.validator = validator;
        this.dataChangeEvent.emit(this.data);
      });
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
}
