import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { SearchDirective } from 'utils-lib';
import { Shareholder } from '../../../models/shareholder';
import { SelectItem } from 'primeng/api';
import { WindowDisplayConfiguration } from 'models-lib';
import { SearchService } from '../../../../utils/services/search.service';
import { ShareholderService } from '../../../services/shareholder.service';
import { OtherShareholder } from '../../../models/other-shareholder';
import { Shareholder2 } from '../../../models/shareholder2';
import { Window, ConfirmationDialogService } from 'window-lib';
import { isNil } from 'lodash';

@Component({
  selector: 'app-add-operations',
  templateUrl: './add-operations.component.html',
  styleUrls: ['./add-operations.component.css'],
})
export class AddOperationsComponent extends Window implements OnInit {
  @ViewChild('searchDirective', { static: true }) schDirective: SearchDirective;

  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  shareholder: Shareholder2 = new Shareholder2();
  shareholderTypes: SelectItem[];
  shareholders: Shareholder2[] = [];
  windowDisplayConfig: WindowDisplayConfiguration;
  operationType: any;
  operationDate: Date = new Date();
  transferForm: any = null;
  transferTo: any = null;
  transferSharesCount: number;
  splitCoeff: number;
  operationComment: string;
  operationLabel: string;
  amount: number;
  capitalStock: number;
  conversionPrice: number;
  conversionShareholders: Shareholder2[];
  increaseShareholders: Shareholder2[];
  conversionTotalSharesSpent: number;
  conversionTotalAmountSpent: number;
  conversionShareIssued: number;
  submitted = false;

  constructor(
    private searchService: SearchService,
    private shareholderService: ShareholderService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super();
    this.shareholder = new Shareholder2();
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    console.log('dataaaa', this.data);
    console.log(this.shareholder);
    this.shareholders = this.data.shareholders;
    this.conversionPrice = this.data.lastSharePrice;
    this.shareholders.forEach((shareholder) => (shareholder.name = shareholder.shareholderInfo.name));
  }

  getParameters() {
    this.shareholderService.getShareholderParameters().subscribe((res) => {
      this.shareholderTypes = res.types;
    });
    this.schDirective.searchResults.push(new OtherShareholder());
  }

  setData() {}

  save() {
    this.submitted = true;
    if (!this.checkDivisibility()) {
      return;
    }
    if (!this.validSave()) {
      return;
    }
    if (!this.validParameters()) {
      return;
    }
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      this.increaseShareholders = this.shareholders.filter((shareholder) => shareholder.sharesCount != null);
    }
    if (
      Math.abs(this.conversionShareIssued - this.conversionTotalSharesSpent) >= 0.001 &&
      (this.operationType.name == 'Capital increase - Conversion' ||
        this.operationType.name == 'Capital increase – New Money' ||
        this.operationType.name == 'Capital increase – Reserves')
    ) {
      if (this.conversionShareIssued - this.conversionTotalSharesSpent >= 0.001) {
        this.confirmationDialogService.displayAlertModal(
          `${
            this.conversionShareIssued - this.conversionTotalSharesSpent
          } of shares issued are unassociated with shareholders.`,
        );
      } else if (this.conversionTotalSharesSpent - this.conversionShareIssued >= 0.001) {
        this.confirmationDialogService.displayAlertModal(
          `Surpassed the available shares by ${this.conversionTotalSharesSpent - this.conversionShareIssued}`,
        );
      }
      return;
    }
    this.dataChangeEvent.emit({
      eventType: this.operationType,
      shareholders: this.shareholders,
      eventDate: this.operationDate,
      transferForm: this.transferForm,
      transferTo: this.transferTo,
      transferSharesCount: this.transferSharesCount,
      splitCoeff: this.splitCoeff,
      description: this.operationComment,
      label: this.operationLabel,
      amount: this.amount,
      capitalStock: this.capitalStock,
      conversionPrice: this.conversionPrice,
      conversionShareholders: this.conversionShareholders,
      increaseShareholders: this.increaseShareholders,
    });
    this.closeEvent.emit();
  }

  checkDivisibility() {
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      if (this.conversionPrice == 0) {
        this.confirmationDialogService.displayAlertModal('Conversion price is 0. Please set conversion price.');
        return;
      }
    }
    return true;
  }

  validSave(): boolean {
    return this.operationType != null && this.operationType.name && this.operationLabel && this.operationDate != null;
  }

  validParameters(): boolean {
    if (this.operationType.name === 'Shares transfer') {
      return (
        this.transferForm != null &&
        this.transferTo != null &&
        this.transferSharesCount != null &&
        this.transferSharesCount !== 0
      );
    } else if (this.operationType.name === 'Shares split') {
      return this.splitCoeff != null && this.splitCoeff !== 0;
    } else if (this.operationType.name === 'Existing structure') {
      if (this.data.eventsNumber === 0) {
        for (let sh of this.shareholders) {
          if (sh.sharesCount == null || sh.sharesCount === 0) {
            return false;
          }
        }
      }
    } else if (this.operationType.name === 'Capital decrease') {
      return true;
    } else if (
      this.operationType.name === 'Capital increase - Conversion' ||
      this.operationType.name === 'Capital increase – New Money' ||
      this.operationType.name === 'Capital increase – Reserves'
    ) {
      return true;
    }
    return true;
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  searchName(event) {
    this.schDirective.searchResults = [
      { name: 'Shares transfer', value: 'TRANSFER' },
      { name: 'Shares split', value: 'SPLIT' },
      { name: 'Existing structure', value: 'STOCK' },
      { name: 'Capital decrease', value: 'CASHOUT' },
      { name: 'Capital increase - Conversion', value: 'CONVERSION' },
      { name: 'Capital increase – New Money', value: 'INCREASE' },
      { name: 'Capital increase – Reserves', value: 'INCORPORATION' },
    ];
  }

  clearItem(field: string) {
    switch (field) {
      case 'ShareholderType': {
        this.shareholder.type = null;
        break;
      }
      case 'Shareholder': {
        this.shareholder.shareholder = null;
        break;
      }
      default: {
        break;
      }
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  eventTypeEnumToLabel(event: any) {
    switch (event) {
      case 'TRANSFER':
        return 'Shares transfer';
      case 'SPLIT':
        return 'Shares split';
      case 'STOCK':
        return 'Existing structure';
      case 'CASHOUT':
        return 'Capital decrease';
      case 'CONVERSION':
        return 'Capital increase - Conversion';
      case 'INCREASE':
        return 'Capital increase – New Money';
      case 'INCORPORATION':
        return 'Capital increase – Reserves';
      case 'ENTRY':
        return 'Entry';
      case 'PRIOR_ENTRY':
        return 'Prior Entry';
      default:
        return event;
    }
  }

  initLabel() {
    this.operationLabel = this.eventTypeEnumToLabel(this.operationType.name);
  }

  onConversionPriceChange() {
    if (this.conversionPrice == 0 || this.conversionPrice == null) return;
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      if ((isNil(this.amount) || this.amount == 0) && this.conversionShareIssued != 0) {
        this.amount = this.conversionShareIssued * this.conversionPrice;
      } else {
        this.conversionShareIssued = this.amount / this.conversionPrice;
      }
    }
  }
  onAmountChange() {
    if (this.amount == 0 || this.amount == null) return;
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      if (isNil(this.conversionShareIssued) || this.conversionShareIssued == 0) {
        if (this.conversionPrice == 0 || this.conversionPrice == null) return;
        this.conversionShareIssued = this.amount / this.conversionPrice;
      } else {
        if (this.conversionShareIssued == 0 || this.conversionShareIssued == null) return;
        this.conversionPrice = this.amount / this.conversionShareIssued;
      }
    }
  }

  onConversionShareIssuedChange() {
    if (this.conversionShareIssued == 0 || this.conversionShareIssued == null) return;
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      if (isNil(this.amount) || this.amount == 0) {
        this.amount = this.conversionPrice * this.conversionShareIssued;
      } else {
        this.conversionPrice = this.amount / this.conversionShareIssued;
      }
    }
  }

  calculateShareholderShares(shareholder: Shareholder2) {
    if (this.conversionPrice == 0) return;
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      shareholder.sharesCount = shareholder.amount / this.conversionPrice;
      this.conversionTotalSharesSpent = this.shareholders.reduce(
        (previousValue, currentValue) => previousValue + currentValue.sharesCount,
        0,
      );
      this.conversionTotalAmountSpent = this.shareholders.reduce(
        (previousValue, currentValue) => previousValue + currentValue.amount,
        0,
      );
    }
    this.roundAmounts(shareholder);
  }

  calculateShareholderAmount(shareholder: Shareholder2) {
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      shareholder.amount = shareholder.sharesCount * this.conversionPrice;
      this.conversionTotalSharesSpent = this.shareholders.reduce(
        (previousValue, currentValue) => previousValue + currentValue.sharesCount,
        0,
      );
      this.conversionTotalAmountSpent = this.shareholders.reduce(
        (previousValue, currentValue) => previousValue + currentValue.amount,
        0,
      );
    }
    this.roundAmounts(shareholder);
  }

  roundAmounts(shareholder) {
    this.conversionTotalAmountSpent =
      Math.abs(this.amount - this.conversionTotalAmountSpent) < 0.1 ? this.amount : this.conversionTotalAmountSpent;
    shareholder.amount = +shareholder.amount.toFixed(1);
  }

  checkDivisibilityShareholder(shareholder: Shareholder2) {
    if (
      this.operationType.name == 'Capital increase - Conversion' ||
      this.operationType.name == 'Capital increase – New Money' ||
      this.operationType.name == 'Capital increase – Reserves'
    ) {
      if (this.conversionPrice == 0) {
        this.confirmationDialogService.displayAlertModal('Conversion price is 0. Please set conversion price.');
        return;
      }
      // if (shareholder.amount % this.conversionPrice != 0) {
      //     this.confirmationDialogService.displayAlertModal(`Amount should be divisible by conversion price. Extra amount equal ${shareholder.amount % this.conversionPrice} equivalent to  <b> ${((shareholder.amount % this.conversionPrice) / this.conversionPrice)} of shares. </b>`);
      // }
    }
  }

  removeSender(shareholders: Shareholder2[]) {
    if (this.transferForm != null) return shareholders.filter((shareholder) => shareholder.id != this.transferForm.id);
    return shareholders;
  }
  verifyReceiver() {
    if (this.transferForm != null && this.transferTo != null)
      if (this.transferForm.id == this.transferTo.id) this.transferTo = null;
  }
}
