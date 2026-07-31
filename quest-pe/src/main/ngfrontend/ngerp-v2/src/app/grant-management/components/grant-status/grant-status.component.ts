import { Component, OnInit } from '@angular/core';
import { GrantManagementService } from '../../services/grant-management.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { FtiGrant } from '../../models/FtiGrant';
import { LARGE } from 'utils-lib';

import { WindowService, WindowConfigService } from 'window-lib';
import { GrantDetailsComponent } from '../grant-details/grant-details.component';

@Component({
  selector: 'app-grant-status',
  templateUrl: './grant-status.component.html',
  styleUrls: ['./grant-status.component.css'],
})
export class GrantStatusComponent implements OnInit {
  DECISION_STATUS = 'DECISION';
  FIRST_UNLOCK_REQUEST_STATUS = 'FIRST_UNLOCK_REQUEST';
  SECOND_UNLOCK_REQUEST_STATUS = 'SECOND_UNLOCK_REQUEST';
  grantsInDecisionStatus: any[] = [];
  grantsInFirstUnLockRequestStatus = [];
  grantsInSecondUnLockRequestStatus = [];
  grantClone: any = {};
  ID: string;

  constructor(
    private grantManagementService: GrantManagementService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.ID = this.generateID();
  }

  ngOnInit(): void {
    this.getGrantsInDecisionStatus();
    this.getGrantsInFirstUnlockRequestStatus();
    this.getGrantsInSecondUnlockRequestStatus();
  }
  getGrantsInDecisionStatus() {
    this.grantManagementService.getGrantsByStatus(this.DECISION_STATUS).subscribe((res) => {
      this.grantsInDecisionStatus = res;
    });
  }
  getGrantsInFirstUnlockRequestStatus() {
    this.grantManagementService.getGrantsByStatus(this.FIRST_UNLOCK_REQUEST_STATUS).subscribe((res) => {
      this.grantsInFirstUnLockRequestStatus = res;
    });
  }
  getGrantsInSecondUnlockRequestStatus() {
    this.grantManagementService.getGrantsByStatus(this.SECOND_UNLOCK_REQUEST_STATUS).subscribe((res) => {
      this.grantsInSecondUnLockRequestStatus = res;
    });
  }

  showMoreDetails(grant: FtiGrant) {
    let data = grant;
    this.windowService.openWindow(
      GrantDetailsComponent,
      data,
      this.windowConfigService.createConfig(LARGE, 'Edit Grant'),
    );
  }

  generateID() {
    return `_${Math.random().toString(36).substr(2, 9)}`;
  }

  showPanel($event, panel: OverlayPanel, row, grantType: string) {
    let target = <HTMLElement>document.getElementById(`image` + `-${this.ID}-${grantType}-${row}`);
    panel.toggle($event, target);
  }
}
