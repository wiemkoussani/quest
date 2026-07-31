import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { GrantOrderServiceService } from '../../services/grant-order-service.service';
import numberToLetters from 'number-2-letters';
import { isNil } from 'lodash';

@Component({
  selector: 'app-grant-pdf-review',
  templateUrl: './grant-pdf-review.component.html',
  styleUrls: ['./grant-pdf-review.component.css'],
})
export class GrantPdfReviewComponent implements OnInit {
  @Output() dataEvent = new EventEmitter();

  subType: any;
  data: any;
  dataPdfReview: any;
  senderBankRib: String = '';
  bankNameToReview: String;
  RIBToReview: String;
  risingToReview: String;
  beneficiaryNameToReview: String;
  senderBankNameToReview: String = '';
  senderAccountNumberToReview: String = '';
  scopedGrantInfoToValidate = {};
  date: String;
  amountAsAlphabet: String;
  doa: String = '';
  requestStatus: String = '';
  isSecondUnlock = false;
  unlockRequestId: String = '';
  constructor(private grantOrderService: GrantOrderServiceService) {}

  ngOnInit(): void {
    this.initData();
  }

  initData() {
    this.dataPdfReview = this.grantOrderService.getFormData();
    this.bankNameToReview = this.dataPdfReview.BankName;
    this.RIBToReview = this.dataPdfReview.RIB;
    this.risingToReview = this.dataPdfReview.rising;
    this.doa = this.dataPdfReview.doa;
    this.requestStatus = this.dataPdfReview.requestStatus;
    this.beneficiaryNameToReview = this.dataPdfReview.beneficiaryName;
    this.senderBankNameToReview = this.dataPdfReview.senderBankName;
    this.senderAccountNumberToReview = this.dataPdfReview.senderAccountNumber;
    this.unlockRequestId = this.dataPdfReview.unlockRequestId;
    if (this.requestStatus == 'SECOND_UNLOCK_REQUEST') {
      this.isSecondUnlock = true;
    }
    const now = new Date();
    const options: Intl.DateTimeFormatOptions = { day: '2-digit', month: '2-digit', year: 'numeric' };
    this.date = now.toLocaleDateString(undefined, options);
    const rawValue = !isNil(this.risingToReview) ? this.risingToReview : 0;

    const normalized = String(rawValue).replace(',', '.');
    const [intPart, decimalPart] = normalized.split('.');

    console.log('Partie entière :', intPart);
    console.log('Partie décimale :', decimalPart);

    const intNumber = parseInt(intPart, 10);

    let decimalNumber: number | null = null;
    if (decimalPart) {
      const fixedDecimals = Math.round(parseFloat("0." + decimalPart) * 1000);
      decimalNumber = fixedDecimals;
    }

    console.log('Entier:', intNumber, 'Millimes:', decimalNumber);

    if (decimalNumber != null && !isNaN(decimalNumber) && decimalNumber > 0) {
      this.amountAsAlphabet =
        numberToLetters(intNumber, { lang: 'fr' }) + " DINARS ET " +
        numberToLetters(decimalNumber, { lang: 'fr' }) + " MILLIMES";
    } else {
      this.amountAsAlphabet =
        numberToLetters(intNumber, { lang: 'fr' }) + " DINARS";
    }
  }
  updateData() {
    this.scopedGrantInfoToValidate = {
      senderBankRib: this.senderBankRib,
      beneficiaryName: this.beneficiaryNameToReview,
      BankName: this.bankNameToReview,
      RIB: this.RIBToReview,
      rising: this.risingToReview,
      senderBankName: this.senderBankNameToReview,
      senderAccountNumber: this.senderAccountNumberToReview,
      doa: this.doa,
      requestStatus: this.requestStatus,
      unlockRequestId: this.unlockRequestId,
    };
    this.dataEvent.emit(this.scopedGrantInfoToValidate);
  }


roundToDecimals(value: number, decimals: number): number {
  const factor = Math.pow(10, decimals);
  return Math.round(value * factor) / factor;
}


  
}
