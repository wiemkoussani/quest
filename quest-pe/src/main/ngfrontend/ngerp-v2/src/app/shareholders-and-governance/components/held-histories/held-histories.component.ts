import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ACTIONS_CONFIG } from 'src/app/actions-steps/actions-config';
import { WindowConfigService, WindowService } from 'window-lib';
import { isNil } from 'lodash';
import { HeldHistory } from '../../models/held-history';
import { ShareholderService } from '../../services/shareholder.service';
import { AddHeldHistoryComponent } from '../add-held-history/add-held-history.component';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-held-histories',
  templateUrl: './held-histories.component.html',
  styleUrls: ['./held-histories.component.css'],
})
export class HeldHistoriesComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  heldHistories: HeldHistory[] = [];
  deal: any;
  dates: Number[] = [];

  constructor(
    public windowService: WindowService,
    public windowConfigService: WindowConfigService,
    public shareholderService: ShareholderService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.shareholderService.getHeldHistories(this.deal.id).subscribe((res) => {
      this.heldHistories = [...res];
      this.heldHistories.map((history) => this.dates.push(history.heldDate.getDate()));
    });
  }

  addHeldHistory() {
    this.edit();
  }

  edit(heldHistory?: HeldHistory, index?: number) {
    let data = {
      heldHistory,
      deal: this.deal,
      heldDates: this.dates,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
    };
    let editMode = !isNil(heldHistory);

    this.windowService
      .openWindow(
        AddHeldHistoryComponent,
        data,
        this.windowConfigService.createConfig(ACTIONS_CONFIG, 'Add Held History'),
      )
      .then((addHeldHistoryWindow) => {
        addHeldHistoryWindow.onDataChange.subscribe((res) => {
          if (editMode) {
            this.dates[index] = res['heldDate'].getDate();
            this.heldHistories[index] = res;
          } else {
            this.dates.push(res['heldDate'].getDate());
            this.heldHistories.push(res);
          }
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.ACTION,
          );
        });
      });
  }
}
