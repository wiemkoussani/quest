import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';
import { UnlockRequestHistory } from '../../models/UnlockRequestHistory';
import { GrantProcessStepsComponent } from '../grant-process-steps/grant-process-steps.component';
import { LARGE } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-unlock-requests-history',
  templateUrl: './unlock-requests-history.component.html',
  styleUrls: ['./unlock-requests-history.component.css'],
})
export class UnlockRequestsHistoryComponent implements OnInit, OnChanges {
  @Input() block: string;
  @Input() data: any;
  @Input() allRequests: any;

  translateData: any;
  unlockRequestHistory: UnlockRequestHistory[];

  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
  ) {
    this.translateService.get('GRANT_PROCESS').subscribe((res) => {
      this.translateData = res;
    });
  }

  ngOnInit(): void {}
  ngOnChanges(changes: SimpleChanges) {
    if (changes.allRequests) {
      this.unlockRequestHistory = changes.allRequests.currentValue;
    }
  }

  openProcessSteps(id: number) {
    console.log(this.unlockRequestHistory);
    this.windowService.openWindow(
      GrantProcessStepsComponent,
      {
        requestId: id,
        unlockRequestHistory: this.unlockRequestHistory,
        benefitName: this.unlockRequestHistory[0].relatedGrantBenefitName,
      },
      this.windowConfigService.createConfig(LARGE, 'save'),
    );
  }

  getRequestedStatusValue(requestedStatus: string) {
    if (requestedStatus == 'FIRST_UNLOCK_REQUEST') {
      return this.translateData.FIRST_BLOCK;
    } else if (requestedStatus == 'SECOND_UNLOCK_REQUEST') {
      return this.translateData.SECOND_BLOCK;
    } else if (requestedStatus == 'DECISION') {
      return this.translateData.DECISION;
    }
    return '';
  }
}
