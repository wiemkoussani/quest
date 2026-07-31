import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-grant-pdf-info-entry',
  templateUrl: './grant-pdf-info-entry.component.html',
  styleUrls: ['./grant-pdf-info-entry.component.css'],
})
export class GrantPdfInfoEntryComponent implements OnInit, OnChanges {
  @Input() data: any;
  @Input() returnedScope: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() dataEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  rising: String = '';
  RIB: String = '';
  beneficiaryName: String = '';
  BankName: String = '';
  submitted = true;
  senderBankName: String = '';
  senderAccountNumber: String = '';
  scopedGrantInfo: any = {};
  doa: any = '';
  requestStatus: any = '';
  unlockRequestId: any = '';
  showCommaWarning = false;

  constructor() {}

  ngOnInit(): void {
    this.initData();
  }
  initData() {
    if (this.data != null && this.data.task) {
      this.beneficiaryName = this.data.task.benificiaryName;
      this.RIB = this.data.task.rib;
      this.rising = this.data.task.firstSliceAmount;
      this.doa = this.data.task.doa;
      if (this.data.task.unlockRequestHistory) {
        this.requestStatus = this.data.task.unlockRequestHistory.requestedStatus;
        this.unlockRequestId = this.data.task.unlockRequestHistory.id;
        if (this.data.task.unlockRequestHistory.requestedStatus == 'SECOND_UNLOCK_REQUEST') {
          this.rising = this.data.task.secondSliceAmount;
        }
      }
    }
    if (this.returnedScope) {
      this.beneficiaryName = this.returnedScope.beneficiaryName;
      this.BankName = this.returnedScope.BankName;
      this.RIB = this.returnedScope.RIB;
      this.rising = this.returnedScope.rising;
      this.doa = this.returnedScope.doa;
      this.senderAccountNumber = this.returnedScope.senderAccountNumber;
      this.senderBankName = this.returnedScope.senderBankName;
    }
  }
  ngOnChanges(changes: SimpleChanges): void {
    if (changes.returnedScope) {
      this.BankName = this.returnedScope.BankName;
      this.beneficiaryName = this.returnedScope.beneficiaryName;
      this.RIB = this.returnedScope.RIB;
      this.rising = this.returnedScope.rising;
      this.doa = this.returnedScope.doa;
      this.senderAccountNumber = this.returnedScope.senderAccountNumber;
      this.senderBankName = this.returnedScope.senderBankName;
    }
  }
  updateData() {
    this.scopedGrantInfo = {
      beneficiaryName: this.beneficiaryName,
      BankName: this.BankName,
      RIB: this.RIB,
      rising: this.rising,
      senderBankName: this.senderBankName,
      senderAccountNumber: this.senderAccountNumber,
      doa: this.doa,
      requestStatus: this.requestStatus,
      unlockRequestId: this.unlockRequestId,
    };

    this.dataEvent.emit(this.scopedGrantInfo);
  }
  validateData() {
    return (
      this.beneficiaryName.trim() !== '' &&
      this.beneficiaryName != null &&
      this.BankName.trim() !== '' &&
      this.BankName != null &&
      this.RIB.toString().trim() !== '' &&
      this.RIB != null &&
      this.rising.toString().trim() !== '' &&
      this.rising != null &&
      this.senderAccountNumber.trim() !== '' &&
      this.senderBankName != null &&
      this.senderBankName.trim() !== '' &&
      this.senderAccountNumber != null
    );
  }

    checkSeparator(value: string) {
    this.showCommaWarning = value.includes(',');
  }

}
