import { Component, OnInit, Output, EventEmitter, Renderer2, ElementRef } from '@angular/core';
import { FeesHistory } from '../../models/fees-history';
import { isThisMinute } from 'date-fns';
import { isNil } from 'lodash';
import { NotificationService } from '../../../utils/services/notification.service';
import { SearchService } from '../../../utils/services/search.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FeesState } from '../../models/fees-state';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-fees-history',
  templateUrl: './add-fees-history.component.html',
  styleUrls: ['./add-fees-history.component.css'],
})
export class AddFeesHistoryComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  feesHistory: FeesHistory;

  user: any;

  feesState: FeesState;

  constructor(
    private notificationService: NotificationService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private toggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.feesHistory = new FeesHistory();
    this.feesState = new FeesState();
  }

  ngOnInit() {
    this.user = this.notificationService.user;
    this.user.name = `${this.user.firstName} ${this.user.lastName}`;
    if (!isNil(this.data)) {
      this.data.invoiceUploadedBy.name = `${this.data.invoiceUploadedBy.firstName} ${this.data.invoiceUploadedBy.lastName}`;
      this.feesHistory = this.data;
    } else {
      this.feesHistory.invoiceUploadedBy = this.user;
    }
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  validSave() {
    if (this.toggleService.isVisible('FEES.INVOICED_LCY')) {
      return !isNil(this.feesHistory.date) && this.feesHistory.invoicedInLcy > 0;
    }

    return !isNil(this.feesHistory.date);
  }

  save(invalidForm: boolean) {
    this.feesState.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.dataChangeEvent.emit(this.feesHistory);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
