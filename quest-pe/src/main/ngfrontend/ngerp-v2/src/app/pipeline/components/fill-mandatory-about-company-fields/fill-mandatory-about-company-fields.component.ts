import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { CustomAboutCompanyComponent } from '../custom-about-company/custom-about-company.component';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-fill-mandatory-about-company-fields',
  templateUrl: './fill-mandatory-about-company-fields.component.html',
  styleUrls: ['./fill-mandatory-about-company-fields.component.css'],
})
export class FillMandatoryAboutCompanyFieldsComponent implements OnInit {
  @Input() data: any = {};
  @Output() updatedCompanyData: EventEmitter<any> = new EventEmitter();
  @Output() updatedDealData: EventEmitter<any> = new EventEmitter();
  @Output() companyUpdated: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @ViewChild(CustomAboutCompanyComponent) customAboutCompanyComponent: CustomAboutCompanyComponent;

  inputValidationState: any = {};

  constructor(private globalMessageService: GlobalMessageService) {}

  ngOnInit(): void {}

  setInputValidationState() {
    this.inputValidationState = this.customAboutCompanyComponent.aboutCompanyComponent.inputValidationState;
  }

  saveCompanyTask() {
    this.setInputValidationState();
    this.customAboutCompanyComponent.aboutCompanyComponent.state.submitted = true;
    this.customAboutCompanyComponent.aboutCompanyComponent.submitted = true;
    if (!this.data.isFillMandatoryMode) {
      return;
    }
    const hasCodeInjection = !(
      this.inputValidationState.isValidAddress &&
      this.inputValidationState.isValidAlias &&
      this.inputValidationState.isValidCompanyName &&
      this.inputValidationState.isValidFRBusinessDesc &&
      this.inputValidationState.isValidFRIndShareholding &&
      this.inputValidationState.isValidIdentYear &&
      this.inputValidationState.isValidShortName
    );
    if (hasCodeInjection) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }

    this.customAboutCompanyComponent.aboutCompanyComponent.extractTaskCompanyKeyDates();

    return this.customAboutCompanyComponent.aboutCompanyComponent.company;
  }

  updateCompany(event: any) {
    this.updatedCompanyData.emit(event);
  }
  async saveCompany() {
    this.customAboutCompanyComponent.aboutCompanyComponent.companyUpdated.subscribe((res) =>
      this.companyUpdated.emit(res),
    );
    await this.customAboutCompanyComponent.aboutCompanyComponent.saveCompany();
  }
}
