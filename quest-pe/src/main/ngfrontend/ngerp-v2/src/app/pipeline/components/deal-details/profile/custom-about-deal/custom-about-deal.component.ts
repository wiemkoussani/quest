import { Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import {
  CustomForm,
  CustomWorkflow,
  DealDetails,
  DealState,
  InjectedFields,
  NotificationStatusEnum,
  OverviewMainterms,
  SubmittedForm,
  User,
} from 'models-lib';
import { PipelineService } from '../../../../services/pipeline.service';
import { SearchService } from '../../../../../utils/services/search.service';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { isArray, isNil } from 'lodash';
import { AboutDealComponent, DealCompanyParameters } from 'company-deal-lib';
import { ParameterStorageService } from '../../../../../utils/services/parameter-storage.service';
import { WorkflowService } from '../../../../../workflow/services/workflow.service';
import { tap } from 'rxjs/operators';
import { DealService } from '../../../../../deal/services/deal.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-custom-about-deal',
  templateUrl: './custom-about-deal.component.html',
  styleUrls: ['./custom-about-deal.component.css'],
})
export class CustomAboutDealComponent implements OnInit {
  data: any = {};

  @ViewChild('deal') aboutDealComponent: AboutDealComponent;

  submitted: boolean = false;
  allCustomWorkflow: CustomWorkflow[];
  subStatus: any[] = [];
  dealParameters: DealCompanyParameters;
  selectedCustomWorkflow: CustomWorkflow = null;
  isWorkflowSelectionVisible: boolean = false;
  dealState: DealState = new DealState();
  teamMemberToAiUser: Map<any, any> = new Map<any, any>();
  users: any[] = [];
  confidential: boolean = false;

  @Output() dealUpdated: EventEmitter<any> = new EventEmitter();
  @Output() updatedCompanyData: EventEmitter<any> = new EventEmitter();
  @Output() updatedDealData: EventEmitter<any> = new EventEmitter();

  sectorNames = '';
  customForm: CustomForm;
  companyProfileKeys: any = {};
  companyProfile: any;
  configurableKeyDatesFieldsMap = new Map<String, any>();
  invalidCompanyProfileSave: any = {
    invalidFRCompanyDescription: false,
    validSectorsPer: true,
    isDuplicateShortName: false,
  };
  injectedFields: InjectedFields = new InjectedFields();

  constructor(
    private workflowService: WorkflowService,
    private dealService: DealService,
    private parameterStorageService: ParameterStorageService,
    private pipelineService?: PipelineService,
    public searchService?: SearchService,
    private globalMessageService?: GlobalMessageService,
    public featureToggleService?: FeatureToggleService,
  ) {
    this.dealParameters = new DealCompanyParameters();
  }

  async ngOnInit() {
    this.getParameters();
    this.getDealTeamParameters();
    this.injectedFields.injectedCompany =
      !isNil(this.data?.fromTaskOpportunity) && this.data?.fromTaskOpportunity;
    this.injectedFields.injectedWorkflow =
      !isNil(this.data?.fromTaskOpportunity) && this.data?.fromTaskOpportunity;
    this.injectedFields.injectedConfidential =
      !isNil(this.data?.fromTaskOpportunity) &&
      this.data?.fromTaskOpportunity &&
      this.featureToggleService.isVisible('AddDeal.DefaultStructure');
  }

  getDealTeamParameters() {
    this.dealService.getDealTeamParmaters().subscribe((res) => {
      for (let list of res.aiUsers) {
        let converted: User = new User();
        converted = converted.convertUserListDTO(list);
        this.users.push(converted);
      }
      this.dealParameters.teamGroupList = res.teamGroupList;
    });
  }
  getParameters() {
    this.subStatus = this.parameterStorageService.dealOverviewParameters['subStatus'];
    this.dealService.getSnapshotFilterParameters().subscribe((res) => {
      this.allCustomWorkflow = res.customWorkflows;
      this.workflowService.getLastUsedCustomWorkflow().subscribe((res) => {
        this.selectedCustomWorkflow = this.allCustomWorkflow.find((workflow) => workflow.id == res.id);
        this.workflowService
          .getLastCompanyStatusDefinition()
          .pipe(
            tap((res) => {
              this.dealParameters.companyStatuses = res.companyStatusConfigList;
            }),
          )
          .subscribe();
      });
    });
  }

  toTeamMemberInstanceList() {
    const teamMemberInstanceList = [];
    this.teamMemberToAiUser.forEach((AIUser, teamMember) => {
      if (isArray(AIUser)) {
        AIUser.map((user) => teamMemberInstanceList.push({ teamMember, concreteUser: user }));
      } else {
        teamMemberInstanceList.push({ teamMember, concreteUser: AIUser });
      }
    });
    return teamMemberInstanceList;
  }
  updateConfidential() {
    if (this.aboutDealComponent.dealDetails.confidential == null || this.dealState.confidentialValid) {
      this.aboutDealComponent.dealDetails.confidential = this.confidential;
    }
  }
  saveDeal() {
    this.submitted = true;
    const hasCodeInjection = !(
      this.aboutDealComponent.inputValidationState.isValidSourceName &&
      this.aboutDealComponent.inputValidationState.isValidFRComment &&
      this.aboutDealComponent.inputValidationState.isValidFRDescApprTrans &&
      this.aboutDealComponent.inputValidationState.isValidFRIdentRisk &&
      this.aboutDealComponent.inputValidationState.isValidFRInvThesis &&
      this.aboutDealComponent.inputValidationState.isValidFRSoughtTrans &&
      this.aboutDealComponent.inputValidationState.isValidFRSrcCtxt &&
      this.aboutDealComponent.inputValidationState.isValidFRUseFund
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
    this.aboutDealComponent.updateIcApproval();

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

    this.pipelineService.updateDeal(this.aboutDealComponent.dealDetails).subscribe(
      (dealDetails) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Deal had been updated',
          'Success',
        );
        this.dealUpdated.emit('save');
      },
      (error1) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          '`Deal Update Failed`',
          'Error',
        );
      },
    );
  }

  saveDealTask() {
    this.aboutDealComponent.submitted = true;
    const hasCodeInjection = !(
      this.aboutDealComponent.inputValidationState.isValidSourceName &&
      this.aboutDealComponent.inputValidationState.isValidFRComment &&
      this.aboutDealComponent.inputValidationState.isValidFRDescApprTrans &&
      this.aboutDealComponent.inputValidationState.isValidFRIdentRisk &&
      this.aboutDealComponent.inputValidationState.isValidFRInvThesis &&
      this.aboutDealComponent.inputValidationState.isValidFRSoughtTrans &&
      this.aboutDealComponent.inputValidationState.isValidFRSrcCtxt &&
      this.aboutDealComponent.inputValidationState.isValidFRUseFund
    );
    if (hasCodeInjection) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (this.aboutDealComponent.unfilledDealDynamicMainTerms.length > 0) {
      //in this case we  have all main terms are filled so they are not displayed ..we need only previous values
      this.aboutDealComponent.dealDetails.overviewMainTerms = new OverviewMainterms();
      this.aboutDealComponent.dealDetails.overviewMainTerms.mainTerms =
        this.aboutDealComponent.unfilledDealDynamicMainTerms;
    }
    this.aboutDealComponent.dealDetails.customKeyFigures = new SubmittedForm();
    this.aboutDealComponent.dealDetails.customKeyFigures.customFieldValues = Array.from(
      this.aboutDealComponent.customKeyFigureValues.values(),
    );
    this.aboutDealComponent.dealDetails.customValuationAtEntry = new SubmittedForm();
    this.aboutDealComponent.dealDetails.customValuationAtEntry.customFieldValues = Array.from(
      this.aboutDealComponent.customValuationAtEntryValues.values(),
    );
    this.aboutDealComponent.dealDetails.customDealInfo = new SubmittedForm();
    this.aboutDealComponent.dealDetails.customDealInfo.customFieldValues = Array.from(
      this.aboutDealComponent.customOtherDealInfoValues.values(),
    );
    this.aboutDealComponent.dealDetails.customDealOverview = new SubmittedForm();
    this.aboutDealComponent.dealDetails.customDealOverview.customFieldValues = Array.from(
      this.aboutDealComponent.customDealOverviewValues.values(),
    );

    if (!isNil(this.aboutDealComponent.dealDetails.asOfDate))
      this.aboutDealComponent.dealDetails.asOfYear = this.aboutDealComponent.dealDetails.asOfDate.getFullYear();

    this.aboutDealComponent.updateIcApproval();
    return this.aboutDealComponent.dealDetails;
  }

  isCoInvestedDeal() {
    return !isNil(this.aboutDealComponent.dealDetails.investmentType)
      ? this.aboutDealComponent.dealDetails.investmentType.investmentType == 'COINV'
      : false;
  }

  updateTaskIcApprovls() {
    this.aboutDealComponent.icApprovals = this.aboutDealComponent.approvalsToValidate;
  }

  updateCompanyData(event) {
    this.updatedCompanyData.emit(event);
  }
}
