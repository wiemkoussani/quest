import { Component, Inject, Input, OnInit } from '@angular/core';
import { NgxSpinnerService } from 'ngx-spinner';

@Component({
  selector: 'lib-custom-spinner',
  templateUrl: './custom-spinner.component.html',
  styleUrls: ['./custom-spinner.component.css'],
})
export class CustomSpinnerComponent implements OnInit {
  iconClass = 'non-special-icon';
  isSpinnerLoading: boolean;
  name = 'customSpinner';
  @Input() set onSpecialHeight(specialHeight: boolean) {
    specialHeight ? (this.iconClass = 'special-icon') : true;
  }
  @Input() set onSpinnerLoading(isSpinnerLoading: boolean) {
    this.isSpinnerLoading = isSpinnerLoading;
    if (this.isSpinnerLoading) {
      this.showSpinner();
    } else {
      this.hideSpinner();
    }
  }

  @Input() spinnerName: string;
  @Input() spinnerUniqueName: string;

  constructor(private spinner: NgxSpinnerService, @Inject('FeatureToggleService') public featureToggleService: any) {}

  ngOnInit(): void {}

  showSpinner() {
    this.isSpinnerLoading = true;
    this.spinner.show(this.spinnerUniqueName);
  }

  hideSpinner() {
    this.isSpinnerLoading = false;
    this.spinner.hide(this.spinnerUniqueName);
  }
}
