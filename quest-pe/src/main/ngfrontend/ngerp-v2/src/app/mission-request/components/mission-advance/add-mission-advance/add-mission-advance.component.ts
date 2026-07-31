import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Expense } from 'src/app/mission-request/models/Expense';
import { MissionRequestService } from 'src/app/mission-request/services/mission-request.service';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { Window } from 'window-lib';
import { isNil } from 'lodash';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { MissionAdvance } from 'src/app/mission-request/models/MissionAdvance';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-add-mission-advance',
  templateUrl: './add-mission-advance.component.html',
  styleUrls: ['./add-mission-advance.component.css'],
})
export class AddMissionAdvanceComponent extends Window implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  submitted: boolean = false;
  Currencies: any[] = [];
  displayActionButtons: boolean = false;
  idCurrentUser: number;
  advance: MissionAdvance = new MissionAdvance();
  constructor(
    private missionRequestService?: MissionRequestService,
    private missionService?: MissionService,
    private globalMessageService?: GlobalMessageService,
    private notificationService?: NotificationService,
    private sharedService?: SharedAuditService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
  ) {
    super();
  }
  ngOnInit(): void {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    this.getParameters();

    if (!isNil(this.data.advance)) {
      this.advance = this.data.advance;
      if (this.advance.receivedBefore) {
        this.advance.receivedBefore = new Date(this.advance.receivedBefore);
      }
    }
    if (this.data.readOnly == true) {
      this.sharedService.initializeState('advance');
      this.sharedService.makeReadOnly(this['renderer'], this['elementRef']);
    }
  }
  getParameters() {
    this.missionRequestService.getCurrencies().subscribe((res) => {
      this.Currencies = res;
    });
  }
  save(invalidForm: boolean, submission: boolean) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    let res: any = this.advance;
    this.missionService.saveAdvance(this.advance, this.data.id, submission).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Advance saved successfully!",',
        'Success',
      );
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
  submit(invalidForm) {
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    this.save(invalidForm, true);
  }
}
