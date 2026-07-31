import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Work } from 'src/app/mission-request/models/work';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { Window } from 'window-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
@Component({
  selector: 'app-add-work',
  templateUrl: './add-work.component.html',
  styleUrls: ['./add-work.component.css'],
})
export class AddWorkComponent extends Window implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  work: Work = new Work();
  submitted: boolean = false;
  constructor(
    private missionService: MissionService,
    private globalMessageService: GlobalMessageService,
    private sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super();
  }
  ngOnInit(): void {
    if (this.data.readOnly == true) {
      this.sharedService.initializeState('work');
      this.sharedService.makeReadOnly(this['renderer'], this['elementRef']);
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  save(invalidForm) {
    this.submitted = true;

    if (invalidForm) {
      return;
    }
    console.log(this.data.mission);
    this.missionService.saveWork(this.work, this.data.mission.id).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Task saved",',
        'Success',
      );
      this.dataChangeEvent.emit(res);
      this.closeWindow();
    });
  }
  isStartDateGreaterThanEndDate(): boolean {
    const startDate = new Date(this.work.startDate);
    const endDate = new Date(this.work.endDate);
    if (startDate > endDate) {
      return true;
    }
    return false;
  }
}
