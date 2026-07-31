import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { isNil } from 'lodash';
import { HeldHistory } from '../../models/held-history';
import { ShareholderService } from '../../services/shareholder.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-add-held-history',
  templateUrl: './add-held-history.component.html',
  styleUrls: ['./add-held-history.component.css'],
})
export class AddHeldHistoryComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  heldHistory: HeldHistory;
  submitted: boolean;

  heldDates: Number[] = [];
  dateExist: boolean;
  duplicatedDate: boolean;
  oldDate: Number;

  constructor(
    private shareholderService: ShareholderService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.heldHistory = !isNil(this.data.heldHistory) ? this.data.heldHistory : new HeldHistory();
    this.heldHistory.deal = this.data.deal;
    this.heldDates = this.data.heldDates;
    this.oldDate = this.heldHistory.heldDate !== null ? this.heldHistory.heldDate.getDate() : null;
  }


  validSave() {
    return this.heldHistory.heldDate != null && this.heldHistory.held != null && !this.duplicatedDate;
  }

  saveHeldHistory() {
    this.submitted = true;
    if (this.validSave()) {
      this.shareholderService.saveHeldHistory(this.data.deal.id, this.heldHistory).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
}
