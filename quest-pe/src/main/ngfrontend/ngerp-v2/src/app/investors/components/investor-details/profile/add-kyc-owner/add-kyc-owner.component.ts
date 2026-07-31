import { Component, ComponentFactoryResolver, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { FormBuilderService } from 'src/app/custom-form/services/form-builder.service';
import { InvestorsService } from 'src/app/investors/services/investors.service';
import { AuditsService } from 'src/app/utils/services/audits.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { isNil } from 'lodash';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';

@Component({
  selector: 'app-add-kyc-owner',
  templateUrl: './add-kyc-owner.component.html',
  styleUrls: ['./add-kyc-owner.component.css'],
})
export class AddKycOwnerComponent extends AuditComponent implements OnInit {
  @ViewChild('newOwnerPerc', { static: true }) percentageInput: ElementRef;
  searchingList: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.INVESTOR,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.USER,
    CustomSearchEntityEnum.FUND,
  ];
  beneficialOwners: any[] = [];
  newOwner: any = {};
  kyc: any = {};
  remainingPercentage: number = 100;
  usPersonValid: boolean = false;
  percentageValid: boolean = true;
  selectedName: any;
  submitted: boolean = false;
  id;
  constructor(
    sharedService: SharedAuditService,
    public searchService: SearchService,
    private investorsService: InvestorsService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    private moduleLoadService: ModuleLoadService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private auditsService: AuditsService,
    public featureToggleService: FeatureToggleService,
    private formBuilderService: FormBuilderService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.newOwner = !isNil(this.data) && !isNil(this.data.newOwner) ? this.data.newOwner : {};
    if (!isNil(this.newOwner) && !isNil(this.newOwner.usPerson)) {
      this.usPersonValid = true;
    }
    this.kyc = !isNil(this.data) && !isNil(this.data.kyc) ? this.data.kyc : {};
    this.id = !isNil(this.data) && !isNil(this.data.id) ? this.data.id : null;
    this.updateRamainingPercentageValue();
  }

  validatePercentage(event) {
    if (this.percentageInput.nativeElement.value.length !== 0) {
      this.percentageValid =
        this.remainingPercentage - event >= 0 &&
        parseInt(this.percentageInput.nativeElement.value, 10) <= 100 &&
        0 <= parseInt(this.percentageInput.nativeElement.value, 10);
    }
  }

  onSubmit() {
    // this.saveBtnClicked = true;
    // switch (operation) {
    //   case 'owner': {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.updateRamainingPercentageValue();
    this.beneficialOwners.push(this.newOwner);
    this.kyc.benificialOwners = this.beneficialOwners;
    this.investorsService.saveKYCOwners(this.kyc, this.id).subscribe(
      (res) => {
        this.kyc.id = res.id;
        this.dataChangeEvent.emit(res.beneficialOwners);
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Edit,
          EntityEnum.KYC,
        );
      },
      (error1) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Edit,
          EntityEnum.KYC,
        );
      },
    );
    this.closeEvent.emit();
  }
  updateRamainingPercentageValue() {
    this.remainingPercentage = 100;
    let beneficialOwnersHolder = [...this.kyc.benificialOwners];
    beneficialOwnersHolder = beneficialOwnersHolder.filter((owner) => owner.id !== this.newOwner.id);
    if (!isNil(this.newOwner) && !isNil(this.newOwner.owned))
      this.remainingPercentage - this.newOwner.owned;
    beneficialOwnersHolder.forEach((owner) => (this.remainingPercentage = this.remainingPercentage - owner.owned));
  }
  validSave(): boolean {
    return !isNil(this.newOwner.name) && this.usPersonValid && this.percentageValid;
  }
}
