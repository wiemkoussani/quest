import { AfterViewInit, Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import {
  AboutDealViewModel,
  CompanyDetails,
  DealCheckDto,
  DealDetails,
  DealState,
  InjectedFields,
  OverviewMainterms,
  SubmittedForm,
  NotificationStatusEnum,
} from 'models-lib';
import { CustomSearchEntityEnum } from 'utils-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { AboutDealComponent, DealCompanyParameters, NewDeal } from 'company-deal-lib';
import { SearchService } from '../../../utils/services/search.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { DealService } from '../../services/deal.service';
import { INVESTMENTTYPE } from '../../models/investment-type.enum';
import { CONFIG } from '../../../../environments/overviewFieldsConfig';
import { ConfirmationDialogService } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-custom-about-deal',
  templateUrl: './custom-about-deal.component.html',
  styleUrls: ['./custom-about-deal.component.css'],
})
export class CustomAboutDealComponent implements OnInit {
  @Input() data: any;

  @Output() updatedCompanyData: EventEmitter<any> = new EventEmitter();
  @Output() updatedDealData: EventEmitter<any> = new EventEmitter();
  @Output() dealUpdated: EventEmitter<any> = new EventEmitter();

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @ViewChild(AboutDealComponent) aboutDealComponent: AboutDealComponent;

  searchableEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.COMPANY];

  checkDealExistenceByInvestmentType: Map<String, any>;
  dealCheckDto: DealCheckDto = new DealCheckDto();
  dealState: DealState = new DealState();
  dealDetails: DealDetails = new DealDetails();
  isEditable = true;
  viewModel: AboutDealViewModel = new AboutDealViewModel();
  dealParameters: DealCompanyParameters;

  submitted = false;
  iCApproval: any = [];
  subICApproval: any = [];
  isFillMandatoryMode = false;
  icApprovals: any[] = [];
  icApprovalStructure: any[] = [];
  dealICApproval: any[] = [];
  deal: any = [];
  dynamicDealMainTerm: any = [];
  unfilledDealDynamicMainTerms: any = [];
  countriesOfOperations: any[] = [];

  // Ids of mandatory custom overviews! (custom overview = overview created from a customField)
  customKeyFigureFields: any = [];
  customOtherDealInfoFields: any = [];
  customValuationAtEntryFields: any = [];
  customDealOverviewFields: any = [];

  profile: string;
  cashInOut: string;

  configurableKeyDatesFieldsMap = new Map<String, any>();
  invalidCompanyProfileSave: any = {
    invalidFRCompanyDescription: false,
    validSectorsPer: true,
    isDuplicateShortName: false,
  };
  inputValidationState = {
    isValidSourceName: true,
    isValidFRInvThesis: true,
    isValidFRSrcCtxt: true,
    isValidFRUseFund: true,
    isValidFRIdentRisk: true,
    isValidFRSoughtTrans: true,
    isValidFRDescApprTrans: true,
    isValidFRComment: true,
  };
  fieldSetsWithRelatedFields: any = {};
  overviewFieldsConfig: any = CONFIG.FieldSetsConfig;
  company: any;
  aboutDealData: any;
  isDisableCompany = false;
  disabledSaveButton = false;
  translationData: any;

  injectedFields: InjectedFields = new InjectedFields();
  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private translate: TranslateService,
    private dealService?: DealService,
    public searchService?: SearchService,
    private globalMessageService?: GlobalMessageService,
    public featureToggleService?: FeatureToggleService,
  ) {
    this.translationData = this.translate.instant('DEAL');

    this.fieldSetsWithRelatedFields = JSON.parse(JSON.stringify(this.overviewFieldsConfig));
    this.dealParameters = new DealCompanyParameters();
  }

  async ngOnInit() {
    this.setDealDetails();
    this.getCompanyAndDealParameters();
    this.isDisableCompany = this.data?.isDisableCompany ?? false;
    this.aboutDealData = this.combinedData();
    this.injectedFields.injectedCompany = true;
  }

  combinedData(): any {
    return {
      dealDetails: this.data?.deal ?? {},
      deal: this.data?.deal ?? {},
      isFillMandatoryMode: false,
      data: { company: this.data?.company ?? new CompanyDetails(), deal: this.data?.deal ?? {} },
      countriesOfOperations: this.data?.company?.countriesOfOperations ?? [],
      fieldSetsWithRelatedFields: this.fieldSetsWithRelatedFields,
      source: 'erp',
      dropboxLink: this.deal.dropboxLink,
      company: this.data?.company ?? new CompanyDetails(),
      iCAproval: this.deal.icApprovals,
      icApprovals: this.deal.icApprovals,
      subICApproval: this.subICApproval,
      dynamicDealMainTerm: this.dynamicDealMainTerm,
      customKeyFigureFields: this.customKeyFigureFields,
      customValuationAtEntryFields: this.customValuationAtEntryFields,
      customOtherDealInfoFields: this.customOtherDealInfoFields,
      customDealOverviewFields: this.customDealOverviewFields,
      fromTaskOpportunity: this.data?.fromTaskOpportunity ?? false,
      isEditable: this.data?.isEditable ?? true,
      displayProceedToDealBtn: this.data?.displayProceedToDealBtn ?? false,
      isRevalidation: this.data?.isRevalidation ?? false,
    };
  }

  async checkDuplicateDeal() {
    this.dealCheckDto.name = this.data.name;
    this.dealCheckDto.shortName = this.data.hasOwnProperty('shortName') ? this.data.shortName : this.data.name;
    this.dealCheckDto.firstInvestmentId =
      this.dealParameters.selectedInvestmentEntity != null ? this.dealParameters.selectedInvestmentEntity.id : null;
    this.dealCheckDto.secondInvestmentId =
      this.dealParameters.selectedSecondInvestmentEntity != null
        ? this.dealParameters.selectedSecondInvestmentEntity.id
        : null;
    this.dealCheckDto.isCoInvestment = !isNil(this.deal.investmentType)
      ? this.deal.investmentType.investmentType === INVESTMENTTYPE.COINV
      : false;
    const res = await this.dealService.checkDealNameExistence(this.dealCheckDto).toPromise();
    if (isNil(this.data.isRevalidationDeal) || !this.data.isRevalidationDeal) {
      this.dealState.isDuplicatedDeal = res['result'];
    }
  }
  getCompanyAndDealParameters() {
    this.dealService.getCompanyAndDealParameters().subscribe((res) => {
      this.dealParameters.investmentTypes = res.investmentTypes;
    });
  }
  async getRelatedDealParameter() {
    const res = await this.dealService.getRelatedDealParameter(this.aboutDealComponent.deal.id).toPromise();
    this.aboutDealComponent.icApprovalStructure = res;
  }
  async saveDeal() {
    this.submitted = true;
    this.aboutDealComponent.submitted = true;
    this.aboutDealComponent.getAboutDealFields();
    if (
      !this.aboutDealComponent.validateDealView() ||
      this.company == null ||
      this.aboutDealComponent.dealProfile.viewModel.isDuplicate
    ) {
      return;
    }
    if (!this.aboutDealComponent.isValidDynamicMainTerms()) return;
    if (
      !this.aboutDealComponent.isValidCustomKeyFigure ||
      !this.aboutDealComponent.isValidCustomValuationAtEntry ||
      !this.aboutDealComponent.isValidCustomOtherDealInfo ||
      !this.aboutDealComponent.isValidCustomDealOverview ||
      !this.aboutDealComponent.isValidDynamicCustomForms
    ) {
      return;
    }
    const hasCodeInjection = !(
      this.inputValidationState.isValidSourceName &&
      this.inputValidationState.isValidFRComment &&
      this.inputValidationState.isValidFRDescApprTrans &&
      this.inputValidationState.isValidFRIdentRisk &&
      this.inputValidationState.isValidFRInvThesis &&
      this.inputValidationState.isValidFRSoughtTrans &&
      this.inputValidationState.isValidFRSrcCtxt &&
      this.inputValidationState.isValidFRUseFund
    );
    if (hasCodeInjection) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.aboutDealComponent.dealDetails.overviewMainTerms = new OverviewMainterms();
    this.aboutDealComponent.dealDetails.overviewMainTerms.mainTerms =
      this.aboutDealComponent.unfilledDealDynamicMainTerms;
    if (this.data?.isRevalidation || this.data?.isRevalidationDeal) {
      this.aboutDealComponent.getParameters();
      this.aboutDealComponent.updateRevalidationDealIcApproval();
    } else {
      this.aboutDealComponent.updateIcApproval();
    }
    if (!(this.data?.isRevalidation || this.data?.isRevalidationDeal)) {
      this.aboutDealComponent.icApprovals = this.aboutDealComponent.approvalsToValidate;
    }
    if (!this.aboutDealComponent.validateIcApproval()) {
      return;
    }
    this.aboutDealComponent.dealDetails.customKeyFigures = this.aboutDealComponent.dealDetails.customKeyFigures
      ? this.aboutDealComponent.dealDetails.customKeyFigures
      : new SubmittedForm();
    this.aboutDealComponent.dealDetails.customKeyFigures.customFieldValues = Array.from(
      this.aboutDealComponent.customKeyFigureValues.values(),
    );

    this.aboutDealComponent.dealDetails.customValuationAtEntry = this.aboutDealComponent.dealDetails
      .customValuationAtEntry
      ? this.aboutDealComponent.dealDetails.customValuationAtEntry
      : new SubmittedForm();
    this.aboutDealComponent.dealDetails.customValuationAtEntry.customFieldValues = Array.from(
      this.aboutDealComponent.customValuationAtEntryValues.values(),
    );

    this.aboutDealComponent.dealDetails.customDealInfo = this.aboutDealComponent.dealDetails.customDealInfo
      ? this.aboutDealComponent.dealDetails.customDealInfo
      : new SubmittedForm();
    this.aboutDealComponent.dealDetails.customDealInfo.customFieldValues = Array.from(
      this.aboutDealComponent.customOtherDealInfoValues.values(),
    );

    this.aboutDealComponent.dealDetails.customDealOverview = this.aboutDealComponent.dealDetails.customDealOverview
      ? this.aboutDealComponent.dealDetails.customDealOverview
      : new SubmittedForm();
    this.aboutDealComponent.dealDetails.customDealOverview.customFieldValues = Array.from(
      this.aboutDealComponent.customDealOverviewValues.values(),
    );
    this.aboutDealComponent.dealDetails.investmentType = this.getInitialInvestmentTypeParam();
    this.aboutDealComponent.dealDetails.companyDetails = this.company;
    this.confirmationDialogService.displayConfirmModal(this.translationData.SUBMIT_DEAL).subscribe(() => {
      this.disabledSaveButton = true;
      this.dealService.saveNewCompanyAndDeal(this.aboutDealComponent.dealDetails).subscribe(
        (dealDetails) => {
          this.dataChangeEvent.emit('save');
          this.closeEvent.emit();

          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Deal had been updated',
            'Success',
          );
          this.dealUpdated.emit('save');
        },
        (error1) => {
          this.disabledSaveButton = false;
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            '`Deal Update Failed`',
            'Error',
          );
        },
      );
    });
  }

  getInitialInvestmentTypeParam() {
    return this.dealParameters.investmentTypes.filter((type) => type.investmentType == 'INITIALINV')[0];
  }

  private setDealDetails() {
    this.company = this.data?.company;
    this.dealDetails = this.data?.deal ?? {};
    this.isEditable = this.data?.isEditable ?? true;
  }

  sendCompanyData() {
    this.aboutDealComponent.dealProfile.data.deal.company = this.company;
    this.aboutDealData.company = this.company;
    this.aboutDealData = { ...this.aboutDealData };
    if (this.aboutDealComponent.dealProfile.dealDetails.firstInvestmentEntity.investmentEntity != null) {
      this.aboutDealComponent.dealProfile.verifyDealNameExistence();
    }
  }
}
