import { Component, Inject, Input, OnInit, Optional } from '@angular/core';
import { UploadServiceInterface } from '../../../upload-file/interfaces/upload-service.interface';

@Component({
  selector: 'app-spinner',
  templateUrl: './spinner.component.html',
  styleUrls: ['./spinner.component.css'],
})
export class SpinnerComponent implements OnInit {
  iconClass = 'non-special-icon';
  brNumber = Array.from(Array(16).keys());
  isSpinnerLoading: boolean;
  @Input() set onSpecialHeight(specialHeight: boolean) {
    specialHeight ? (this.iconClass = 'special-icon') : true;
  }
  @Input() set onSpinnerLoading(isSpinnerLoading: boolean) {
    this.isSpinnerLoading = isSpinnerLoading;
  }
  @Input() spinnerName: string;
  @Input() spinnerUniqueName: string;

  constructor(@Inject('FeatureToggleService') protected featureToggleService: any) {}

  ngOnInit(): void {}
}
