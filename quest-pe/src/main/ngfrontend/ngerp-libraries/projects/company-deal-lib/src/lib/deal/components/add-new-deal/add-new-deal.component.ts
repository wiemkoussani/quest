import {
  AfterContentInit,
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Optional,
  Output,
} from '@angular/core';
import { isArray, isNil } from 'lodash';
import { tap } from 'rxjs/operators';
import { noop } from 'rxjs';
import {
  NotificationStatusEnum,
  CompanySummary,
  CustomWorkflow,
  DealCheckDto,
  DealDto,
  DealState,
  DealVisibility,
  INVESTMENT_PROFILES,
  Team,
  User,
} from 'models-lib';

import { DealCompanyParameters } from '../../../models/dealCompanyParameters';

import {
  ConfirmationDialogService,
  DynamicWindowComponent,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { CustomSearchEntityEnum } from 'utils-lib';

import { DealServiceInterface } from '../../../interfaces/deal-service.interface';
import { SearchServiceInterface } from '../../../interfaces/search-service.interface';
import { WorkflowServiceInterface } from '../../../interfaces/workflow-service.interface';
import { TeamServiceInterface } from '../../../interfaces/team-service.interface';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';
import { DealCompanyOverviewServiceInterface } from '../../../interfaces/deal-company-overview-service.interface';
import { NotificationServiceInterface } from '../../../interfaces/notification-service.interface';
import { AddNewDealServiceInterface } from '../../../interfaces/add-new-deal-service.interface';
import { ParameterStorageServiceInterface } from '../../../interfaces/parameter-storage-service.interface';
import { globalMessageServiceInterface } from '../../../interfaces/global-message-service.interface';

@Component({
  selector: 'app-add-new-deal',
  templateUrl: './add-new-deal.component.html',
  styleUrls: ['./add-new-deal.component.css'],
})
export class AddNewDealComponent extends Window implements OnInit, AfterContentInit {
  @Input() reference: DynamicWindowComponent;
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  // company: Company;
  companySummary: CompanySummary;
  deal: DealDto = new DealDto();
  dealParameters: DealCompanyParameters;
  dealState: DealState = new DealState();
  checkDealExistenceByInvestmentType: Map<String, any>;
  investmentTypeLabelMap: Map<string, string>;
  investmentTypeMap: Map<string, any>;
  users: any[] = [];
  team: Team = new Team();
  dealToBeSaved: NewDeal = new NewDeal();
  dealCheckDto: DealCheckDto = new DealCheckDto();
  teamMemberToAiUser: Map<any, any> = new Map<any, any>();
  subStatus: any[] = [];
  isWorkflowSelectionVisible: boolean = false;
  selectedCustomWorkflow: CustomWorkflow = null;
  allCustomWorkflow: CustomWorkflow[];
  sectors: any[];
  investmentProfile: string;
  investmentProfiles: string[] = [];
  defaultCurrency: any;
  disabledCurrency: boolean;
  disabledCompany: boolean;
  searchableEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.COMPANY];
  isRelatedDeal: boolean;
  isCompanyDeal: boolean;
  details: any;
  canSave: boolean = true;
  isEditable: boolean = true;
  oldSelectedInvestmentEntity: any;
  oldSelectedCoInvestmentEntity: any[] = [];
  isNeedToCheck: boolean = true;
  constructor(
    @Optional() @Inject('AddNewDealService') private addNewDealService: AddNewDealServiceInterface,
    @Inject('DealService') private dealService: DealServiceInterface,
    @Inject('SearchService') public searchService: SearchServiceInterface,
    @Inject('WorkflowService') private workflowService: WorkflowServiceInterface,
    private cfr: ComponentFactoryResolver,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Inject('TeamService') private teamService: TeamServiceInterface,
    private confirmationDialogService: ConfirmationDialogService,
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
    @Inject('DealCompanyOverviewService') private overviewService: DealCompanyOverviewServiceInterface,
    @Optional() @Inject('NotificationService') private notificationService: NotificationServiceInterface,
    @Inject('TranslateService') public translateService: any,
    @Inject('ParameterStorageService') private parameterStorageService: ParameterStorageServiceInterface,
  ) {
    super();

    this.dealParameters = new DealCompanyParameters();

    this.investmentTypeLabelMap = new Map([
      ['Initial Investement', 'INITIALINV'],
      ['Co-Investment', 'COINV'],
      ['Cross-Investment', 'CROSSINV'],
      ['Follow-on Investment', 'FOLLOWONINV'],
    ]);
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  updateDeal(dealToBeUpdated, deal) {}
  ngOnInit(): void {
    if (this.data != null && this.data.isRevalidationDeal) {
      this.companySummary = this.data.companySummary;
      this.disabledCompany = true;
      this.isRelatedDeal = this.data.isRelatedDeal;
      this.isCompanyDeal = this.data.isCompanyDeal;
      this.deal.id = this.data.dealOpportunity.id;
      this.deal.currency = this.data.dealOpportunity.currency;
      this.deal.exchangeRate = this.data.dealOpportunity.exchangeRate;

      this.deal.investments.firstInvestment.investmentSize =
        this.data.dealOpportunity.investments.firstInvestment.investmentSize;
      this.deal.investments.firstInvestment.investmentSizeLcy =
        this.data.dealOpportunity.investments.firstInvestment.investmentSizeLcy;
      this.deal.investments.firstInvestment.initialTicket =
        this.data.dealOpportunity.investments.firstInvestment.initialTicket;
      this.deal.investments.firstInvestment.initialTicketLcy =
        this.data.dealOpportunity.investments.firstInvestment.initialTicketLcy;

      this.deal.investments.secondInvestment.investmentSize =
        this.data.dealOpportunity.investments.secondInvestment == null
          ? null
          : this.data.dealOpportunity.investments.secondInvestment.investmentSize;
      this.deal.investments.secondInvestment.investmentSizeLcy =
        this.data.dealOpportunity.investments.secondInvestment == null
          ? null
          : this.data.dealOpportunity.investments.secondInvestment.investmentSizeLcy;
      this.deal.investments.secondInvestment.initialTicket =
        this.data.dealOpportunity.investments.secondInvestment == null
          ? null
          : this.data.dealOpportunity.investments.secondInvestment.initialTicket;
      this.deal.investments.secondInvestment.initialTicketLcy =
        this.data.dealOpportunity.investments.secondInvestment == null
          ? null
          : this.data.dealOpportunity.investments.secondInvestment.initialTicketLcy;

      this.dealParameters.selectedInvestmentEntity =
        this.data.dealOpportunity.investments.firstInvestment.investmentEntity;
      this.oldSelectedInvestmentEntity = this.dealParameters.selectedInvestmentEntity;

      this.deal.dealSources = this.data.dealOpportunity.source;

      this.dealParameters.selectedCoInvestmentEntity =
        this.data.dealOpportunity.investments.secondInvestment == null
          ? []
          : [this.data.dealOpportunity.investments.secondInvestment.investmentEntity];
      this.oldSelectedCoInvestmentEntity = this.dealParameters.selectedCoInvestmentEntity;

      this.deal.investmentType = {
        label: this.data.dealOpportunity.investmentType.value,
        value: this.data.dealOpportunity.investmentType.value,
        param: this.data.dealOpportunity.investmentType,
      };
      this.dealState.isCoInvestment = this.deal.investmentType.param.investmentType == 'COINV';
    }
    if (this.data != null && this.data.isRevalidation) {
      this.dealService.getRejectedDealOpportunityByRejectedCompany(this.data.companySummary.id).subscribe((res) => {
        this.companySummary = this.data.companySummary;
        this.disabledCompany = true;

        this.data.dealOpportunity = res;
        this.deal.id = this.data.dealOpportunity.id;
        this.deal.currency = this.data.dealOpportunity.currency;
        this.deal.exchangeRate = this.data.dealOpportunity.exchangeRate;

        this.deal.investments.firstInvestment.investmentSize =
          this.data.dealOpportunity.investments.firstInvestment.investmentSize;
        this.deal.investments.firstInvestment.investmentSizeLcy =
          this.data.dealOpportunity.investments.firstInvestment.investmentSizeLcy;
        this.deal.investments.firstInvestment.initialTicket =
          this.data.dealOpportunity.investments.firstInvestment.initialTicket;
        this.deal.investments.firstInvestment.initialTicketLcy =
          this.data.dealOpportunity.investments.firstInvestment.initialTicketLcy;

        this.deal.investments.secondInvestment.investmentSize =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.investmentSize;
        this.deal.investments.secondInvestment.investmentSizeLcy =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.investmentSizeLcy;
        this.deal.investments.secondInvestment.initialTicket =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.initialTicket;
        this.deal.investments.secondInvestment.initialTicketLcy =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.initialTicketLcy;

        this.dealParameters.selectedInvestmentEntity =
          this.data.dealOpportunity.investments.firstInvestment.investmentEntity;
        this.oldSelectedInvestmentEntity = this.dealParameters.selectedInvestmentEntity;

        this.deal.dealSources = this.data.dealOpportunity.source;

        this.dealParameters.selectedCoInvestmentEntity =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? []
            : [this.data.dealOpportunity.investments.secondInvestment.investmentEntity];
        this.oldSelectedCoInvestmentEntity = this.dealParameters.selectedCoInvestmentEntity;

        this.deal.investmentType = {
          label: this.data.dealOpportunity.investmentType.value,
          value: this.data.dealOpportunity.investmentType.value,
          param: this.data.dealOpportunity.investmentType,
        };
        this.dealState.isCoInvestment = this.deal.investmentType.param.investmentType == 'COINV';
      });
    } else {
      if (this.data != null && !this.data.fromTaskOpportunity) {
        this.disabledCompany = true;
        this.companySummary = this.data.companySummary;
      } else if (this.data != null && this.data.fromTaskOpportunity) {
        this.deal.id = this.data.dealOpportunity.id;
        this.companySummary = this.data.companySummary;
        this.isEditable = false;
        this.deal.currency = this.data.dealOpportunity.currency;
        this.deal.exchangeRate = this.data.dealOpportunity.exchangeRate;

        this.deal.investments.firstInvestment.investmentSize =
          this.data.dealOpportunity.investments.firstInvestment.investmentSize;
        this.deal.investments.firstInvestment.investmentSizeLcy =
          this.data.dealOpportunity.investments.firstInvestment.investmentSizeLcy;
        this.deal.investments.firstInvestment.initialTicket =
          this.data.dealOpportunity.investments.firstInvestment.initialTicket;
        this.deal.investments.firstInvestment.initialTicketLcy =
          this.data.dealOpportunity.investments.firstInvestment.initialTicketLcy;

        this.deal.investments.secondInvestment.investmentSize =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.investmentSize;
        this.deal.investments.secondInvestment.investmentSizeLcy =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.investmentSizeLcy;
        this.deal.investments.secondInvestment.initialTicket =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.initialTicket;
        this.deal.investments.secondInvestment.initialTicketLcy =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? null
            : this.data.dealOpportunity.investments.secondInvestment.initialTicketLcy;

        this.dealParameters.selectedInvestmentEntity =
          this.data.dealOpportunity.investments.firstInvestment.investmentEntity;

        this.deal.dealSources = this.data.dealOpportunity.source;

        this.dealParameters.selectedCoInvestmentEntity =
          this.data.dealOpportunity.investments.secondInvestment == null
            ? []
            : [this.data.dealOpportunity.investments.secondInvestment.investmentEntity];

        this.deal.investmentType = {
          label: this.data.dealOpportunity.investmentType.value,
          value: this.data.dealOpportunity.investmentType.value,
          param: this.data.dealOpportunity.investmentType,
        };
        this.dealState.isCoInvestment = this.deal.investmentType.param.investmentType == 'COINV';
      }
    }
    this.getCompanyAndDealParameters();
    this.getDealTeamParameters();
    this.initializeCheckDealExistenceMap();
    this.getParameters();
    this.getAllInvestmentProfiles();
    if (this.notificationService != null) this.deal.dealOwners = [{ ...this.notificationService.user }];
    if (this.deal.dealOwners != null) {
      this.deal.dealOwners.forEach((owner) => {
        owner.fullName = `${owner.firstName} ${owner.lastName}`;
      });
    }
  }

  ngAfterContentInit() {}

  getParameters() {
    this.subStatus = this.parameterStorageService?.dealOverviewParameters['subStatus'];
    this.dealService.getSnapshotFilterParameters().subscribe((res) => {
      this.allCustomWorkflow = res.customWorkflows;
      this.workflowService.getLastUsedCustomWorkflow().subscribe((res) => {
        this.selectedCustomWorkflow = this.allCustomWorkflow.find((workflow) => workflow.id == res.id);
        this.workflowService
          .getLastCompanyStatusDefinitionByCustomWorkflow(res.id)
          .pipe(
            tap((res) => {
              this.dealParameters.companyStatuses = res.companyStatusConfigList;
            }),
          )
          .subscribe();
      });
    });
  }

  onWorkflowSelect(selectedCustomWorkflow: any) {
    this.isWorkflowSelectionVisible = !this.isWorkflowSelectionVisible;
    this.getDealTeamParameters(selectedCustomWorkflow?.id);
  }

  selectFollowOnWorkflow(name: string) {
    this.allCustomWorkflow.forEach((worflow) => {
      if (worflow.name == name) this.selectedCustomWorkflow = worflow;
    });
    this.getDealTeamParameters(this.selectedCustomWorkflow?.id);
  }

  initializeCheckDealExistenceMap() {
    this.checkDealExistenceByInvestmentType = new Map([
      ['INITIALINV', this.checkInitialInvestementDeal],
      ['COINV', this.checkCoInvestementDeal],
      ['CROSSINV', this.checkCrossInvestementDeal],
      ['FOLLOWONINV', this.checkFollowInvestementDeal],
    ]);
  }
  checkInitialInvestementDeal = async (): Promise<void> => {
    if (!isNil(this.companySummary) && !isNil(this.deal.investments.firstInvestment)) {
      await this.checkDuplicateDeal();
    } else {
      this.dealState.isDuplicatedDeal = false;
    }
  };

  checkCoInvestementDeal = async (): Promise<void> => {
    if (
      !isNil(this.companySummary) &&
      !isNil(this.deal.investments.firstInvestment) &&
      !isNil(this.deal.investments.secondInvestment)
    ) {
      await this.checkDuplicateDeal();
    } else {
      this.dealState.isDuplicatedDeal = false;
    }
  };

  checkCrossInvestementDeal = async (): Promise<void> => {
    let status: string;
    let isValidCompanyStatus: boolean = true;
    if (!isNil(this.companySummary)) {
      status = this.companySummary.hasOwnProperty('status')
        ? this.companySummary['status']
        : this.companySummary['subType'];
      isValidCompanyStatus =
        !isNil(this.companySummary) && status == 'IN_PORTFOLIO' && !isNil(this.deal.investments.firstInvestment);
    }

    if (!isNil(this.companySummary) && isValidCompanyStatus && !isNil(this.deal.investments.firstInvestment)) {
      await this.checkDuplicateDeal();
    } else {
      this.dealState.isDuplicatedDeal = false;
    }

    if (!isNil(this.companySummary) && status != 'IN_PORTFOLIO') {
      this.dealState.isInvalidCrossInv = true;
    } else {
      this.dealState.isInvalidCrossInv = false;
    }
  };
  checkFollowInvestementDeal = async (): Promise<void> => {
    this.dealState.isFollowOn = true;
    this.dealState.isDuplicatedDeal = false;
    if (
      !isNil(this.companySummary) &&
      (!isNil(this.deal.investments.firstInvestment) || !isNil(this.dealParameters.selectedInvestmentEntity))
    ) {
      this.dealCheckDto.name = this.companySummary.name;
      this.dealCheckDto.shortName = this.companySummary.hasOwnProperty('shortName')
        ? this.companySummary.shortName
        : this.companySummary.name;
      this.dealCheckDto.firstInvestmentId =
        this.dealParameters.selectedInvestmentEntity != null ? this.dealParameters.selectedInvestmentEntity.id : null;
      let res = await this.dealService.checkFollowOnInvestment(this.dealCheckDto).toPromise();
      this.dealState.isInvalidFollowOnInv = !res['result'];
      if (!this.dealState.isInvalidFollowOnInv) {
        this.selectFollowOnWorkflow(res['followOnWorkflow']);
      }
      /*this.dealService.checkFollowOnInvestment(this.dealCheckDto).pipe(
                switchMap(res => of(res['result']))
            ).subscribe(res => {
                this.dealState.isInvalidFollowOnInv = !res;
            });*/
    } else {
      this.dealState.isInvalidFollowOnInv = true;
    }
  };

  async validateDealExistence() {
    if (!isNil(this.deal.investmentType)) {
      await this.checkDealExistenceByInvestmentType.get(this.deal.investmentType.param.investmentType)();
    } else {
      this.dealState.isDuplicatedDeal = false;
    }
  }
  changeInvestmentType() {
    this.dealState.isInvalidFollowOnInv = false;
    console.log(this.deal.investmentType);

    this.dealState.isCoInvestment = this.deal.investmentType.param.investmentType == 'COINV';
    this.dealState.isInvalidCrossInv = false;
    if (!this.dealState.isCoInvestment) {
      this.dealParameters.selectedCoInvestmentEntity = [];
      this.dealState.investmentEntitiesEqual = false;
    }
    this.checkDealExistenceByInvestmentType.get(this.deal.investmentType.param.investmentType)();
    this.validateDealExistence();
  }
  companyChanges() {
    if (
      this.deal &&
      this.deal.investmentType &&
      this.deal.investmentType.param &&
      this.deal.investmentType.param.investmentType
    ) {
      this.checkDealExistenceByInvestmentType.get(this.deal.investmentType.param.investmentType);
    }
    this.validateDealExistence();
  }
  setCompanySummary(event) {
    this.companySummary = event;
  }

  selectCompany() {
    /* console.log("select company  ", this.company);
        this.company.shortName = this.company.name;
        this.dealService.getCompany(this.company.id).subscribe(
            res => {
                console.log(res)
                if (!isNil(res.office))
                    this.getOfficeSelected(res.office);
            }
        ) */
  }
  getOfficeSelected(office: any) {
    this.team = new Team(); //{};
    this.teamService.getDealTeamParametersByOffice(office.id).subscribe((res) => {
      if (res != null) {
        // this.getFromResult(res);
        this.initTeamMemberToAiUser({ teamMemberInstanceList: res });
        this.dealState.existDealTeam = true;
      } else {
        this.dealState.existDealTeam = false;
      }
    });
  }

  getDealTeamParameters(workflowid: number = null) {
    this.dealParameters.teamGroupList = [];
    if (workflowid == null) {
      this.dealService.getDealTeamParmaters().subscribe((res) => {
        this.users = [];
        for (let list of res.aiUsers) {
          let converted: User = new User();
          converted = converted.convertUserListDTO(list);
          this.users.push(converted);
        }
        this.dealParameters.teamGroupList = [...res.teamGroupList];
      });
    } else {
      this.dealService.getDealTeamParametersByWorkflow(workflowid).subscribe((res) => {
        this.users = [];
        for (let list of res.aiUsers) {
          let converted: User = new User();
          converted = converted.convertUserListDTO(list);
          this.users.push(converted);
        }
        this.dealParameters.teamGroupList = [...res.teamGroupList];
        console.log('NEW RES', res.teamGroupList);
      });
    }
  }

  getCompanyAndDealParameters() {
    this.dealService.getCompanyAndDealParameters().subscribe((res) => {
      this.dealParameters.investmentTypes = res.investmentTypes;
      console.log(res.investmentTypes);

      this.dealParameters.convertedInvestmentTypes = this.convertInvestementTypes();
      console.log(this.dealParameters.convertedInvestmentTypes);

      this.dealParameters.investmentEntities = res.funds;
      this.dealParameters.currencies = res.currencies;
      this.dealParameters.sourceTypes = res.sourceTypes;
      this.dealParameters.sectors = res.sectors;
      this.defaultCurrency = res.defaultCurrency;
      this.disabledCurrency = !res.editableDealCurrency;
      !isNil(this.defaultCurrency) ? (this.deal.currency = this.defaultCurrency) : noop;
    });
  }
  convertInvestementTypes() {
    let investmentTypes: any[] = [];
    console.log(this.dealParameters.investmentTypes);

    this.dealParameters.investmentTypes.forEach((element) => {
      investmentTypes.push({ label: element.value, value: element.value, param: element });
      if (element.defaultValue) {
        this.deal.investmentType = { label: element.value, value: element.value, param: element };
        this.changeInvestmentType();
      }
    });
    console.log(investmentTypes);

    return investmentTypes;
  }
  createFullName = (o: any): any => {
    o.fullName = `${o.firstName} ${o.lastName}`;
    return o;
  };

  validSave(): boolean {
    let isValid: boolean;
    let isValidCrossInv: boolean = true;
    let isValidCoInv = this.dealState.isCoInvestment ? this.dealParameters.selectedCoInvestmentEntity.length > 0 : true;

    /*  if (this.deal.investmentType.value == 'Cross-Investment') {
             let status = this.companySummary.hasOwnProperty('status') ? this.companySummary['status'] : this.companySummary['subType'];
             isValidCrossInv = !isNil(this.companySummary) && status == "IN_PORTFOLIO";
         } */
    let isValidDealOwners =
      (this.featureToggleService.isErp() && this.deal.dealOwners?.length > 0) ||
      this.featureToggleService.isCompanyPortal();
    isValid =
      isValidCrossInv &&
      isValidCoInv &&
      isValidDealOwners &&
      !isNil(this.companySummary) &&
      !isNil(this.deal.investmentType) &&
      (this.invEntityHasRequiredAttribute() ? !isNil(this.dealParameters.selectedInvestmentEntity) : true) &&
      !this.dealState.isDuplicatedDeal;
    return isValid;
  }

  convertDeal() {
    let convertedDeal = { ...this.deal };

    convertedDeal.investmentType = this.deal.investmentType;
    convertedDeal.investments.firstInvestment.investmentEntity = this.dealParameters.selectedInvestmentEntity;
    if (this.dealState.isCoInvestment && convertedDeal.investments.coInvestments.length > 0) {
      convertedDeal.investments.firstInvestment = convertedDeal.investments.coInvestments[0];
      convertedDeal.investments.coInvestments.splice(0, 1);
    }
    this.dealToBeSaved.teamMemberInstanceList = this.toTeamMemberInstanceList();
    // this.dealToBeSaved.company = this.company;
    this.dealToBeSaved.companySummary = this.companySummary;
    this.dealToBeSaved.deal = convertedDeal;
    this.dealToBeSaved.deal.investmentType = this.deal.investmentType.param;

    if (this.deal.confidential || this.dealState.existDealTeam) {
      this.dealToBeSaved.team = this.team;
    }
  }

  async OnSubmit() {
    if (this.canSave == true) {
      if (this.isNeedToCheck) await this.validateDealExistence();
      this.dealState.submitted = true;
      if (!this.validSave()) {
        return;
      }
      this.convertDeal();
      this.dealToBeSaved.selectedWorkflow = this.selectedCustomWorkflow;

      this.canSave = false;
      this.getSaveMethode().subscribe(
        (res) => {
          this.openSavedDealOverview(res);
          this.closeEvent.emit();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Deal had been saved successfully',
            'Success',
          );
          this.reference.display = false;
          this.windowService.removeFromActiveWindow(this.reference);
          this.canSave = true;
        },
        (error2) => {
          this.canSave = true;
          if (error2.status == 406) this.confirmationDialogService.displayAlertModal('Fund in charge is required');
          if (error2.status == 400)
            this.confirmationDialogService.displayAlertModal('Last saved workflow version is not full configured');
          if (error2.status == 404)
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Unable to save deal',
              'Error',
            );
          if (error2.status == 409)
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Investment entity is required for Follow On deals',
              'Failed',
            );
        },
      );
    }
  }

  async openSavedDealOverview(deal: NewDeal) {
    let data = { operation: 'profile', visibility: '', operationOrigin: 'pipeline', id: deal.deal.id };
    let title = deal.company.shortName;
    if (
      this.dealParameters.selectedInvestmentEntity !== null &&
      this.dealParameters.selectedInvestmentEntity !== undefined
    ) {
      if (
        this.dealParameters.selectedInvestmentEntity.name !== null &&
        this.dealParameters.selectedInvestmentEntity.name !== undefined
      )
        title += `_${this.dealParameters.selectedInvestmentEntity.name}`;
    }

    await this.overviewService
      .checkDealVisibility(deal.deal.id)
      .toPromise()
      .then((res) => {
        data.visibility = res.visibility;
      });

    if (data.visibility == DealVisibility.NONE) {
      this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
      return;
    }
    this.addNewDealService.openWindow(this.windowService, this.windowConfigService, title, data);

    this.dataChangeEvent.emit();
    this.closeEvent.emit();
  }

  getSaveMethode() {
    if (this.data != null && this.data.fromTaskOpportunity)
      return this.dealService.validateOpportunity(this.dealToBeSaved);
    return this.isRelatedDeal
      ? this.dealService.saveRelatedDeal(this.data.dealId, this.dealToBeSaved)
      : this.dealService.saveNewCompanyAndDeal(this.dealToBeSaved);
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
  initTeamMemberToAiUser(fetchResult: {
    teamMemberInstanceList: any[];
    id?: number;
    dealId?: number;
    teamDefinitionId?: number;
  }) {
    const loadedTeamMemberInstance = fetchResult.teamMemberInstanceList;
    this.dealParameters.teamGroupList.map((teamGroup) =>
      teamGroup.teamMemberList.map((teamMember) => {
        const matchedInstanceList = loadedTeamMemberInstance.filter(
          (instance) => instance.teamMember.id == teamMember.id,
        );
        if (matchedInstanceList.length > 0) {
          this.teamMemberToAiUser.set(
            teamMember,
            teamMember.type != 'Multiple'
              ? this.fetchFromSuggestions(matchedInstanceList[0].concreteUser)
              : this.fetchFromSuggestions(matchedInstanceList.map((instance) => instance.concreteUser)),
          );
        } else {
          this.teamMemberToAiUser.set(teamMember, []);
        }
      }),
    );
  }
  fetchFromSuggestions(aiUser: any) {
    if (isArray(aiUser)) {
      const users: any[] = [];
      aiUser.map((aiUser) => users.push(this.users.find((user) => user.id == aiUser.id)));
      return users;
    }
    return this.users.find((user) => user.id == aiUser.id);
  }

  async checkDuplicateDeal() {
    this.dealCheckDto.name = this.companySummary.name;
    this.dealCheckDto.shortName = this.companySummary.hasOwnProperty('shortName')
      ? this.companySummary.shortName
      : this.companySummary.name;
    this.dealCheckDto.firstInvestmentId =
      this.dealParameters.selectedInvestmentEntity != null ? this.dealParameters.selectedInvestmentEntity.id : null;
    this.dealCheckDto.coInvestmentIds =
      this.dealParameters.selectedCoInvestmentEntity.length > 0
        ? this.dealParameters.selectedCoInvestmentEntity.map((investment) => investment.id)
        : [];
    this.dealCheckDto.isCoInvestment = !isNil(this.deal.investmentType)
      ? this.deal.investmentType.investmentType == INVESTMENTTYPE.COINV
      : false;
    let res = await this.dealService.checkDealNameExistence(this.dealCheckDto).toPromise();

    if (
      !(
        this.data != null &&
        (this.data.isRevalidation || this.data.isRevalidationDeal) &&
        this.dealParameters.selectedCoInvestmentEntity == this.oldSelectedCoInvestmentEntity &&
        this.dealParameters.selectedInvestmentEntity == this.oldSelectedInvestmentEntity
      )
    )
      this.dealState.isDuplicatedDeal = res['result'];
    /*this.dealService.checkDealNameExistence(this.dealCheckDto).pipe(
            switchMap(res => of(res['result']))
        ).subscribe(res => {
            this.dealState.isDuplicatedDeal = res;
        });*/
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

  clearInvestmentEntityCompany(type) {
    type == 'company' ? (this.companySummary = null) : (this.dealParameters.selectedInvestmentEntity = null);
    this.dealState.isFollowOn ? (this.deal.investmentType = null) : noop();
    this.dealState.isFollowOn = false;
  }
  calculateDefaultWorkflowByCompanyProfile() {
    this.workflowService.getCustomWorkflowByCompanyProfile(this.companySummary.id).subscribe((res) => {
      this.selectedCustomWorkflow = this.allCustomWorkflow.find((workflow) => res.id == workflow.id);
    });
  }

  getAllInvestmentProfiles() {
    this.investmentProfiles = INVESTMENT_PROFILES;
    console.log(this.investmentProfiles);
  }

  invEntityHasRequiredAttribute(): boolean {
    return !isNil(this.deal.investmentType) && ['Follow-on Investment'].includes(this.deal.investmentType.value);
  }
  cancel() {
    this.closeEvent.emit();
  }
  updateInvestmentTicketFCY(event, investment) {
    investment.initialTicket = event;
    if (this.deal.exchangeRate != null) {
      investment.initialTicketLcy = investment.initialTicket * this.deal.exchangeRate;
    }
  }
  updateInvestmentTicketLCY(event, investment) {
    investment.initialTicketLcy = event;
    if (this.deal.exchangeRate != null) {
      investment.initialTicket = investment.initialTicketLcy / this.deal.exchangeRate;
    }
  }

  updateInvestmentInvestmentSizeLCY(event, investment) {
    investment.investmentSizeLcy = event;
    if (this.deal.exchangeRate != null) {
      investment.investmentSize = investment.investmentSizeLcy / this.deal.exchangeRate;
    }
  }
  updateInvestmentInvestmentSizeFCY(event, investment) {
    investment.investmentSize = event;
    if (this.deal.exchangeRate != null) {
      investment.investmentSizeLcy = investment.investmentSize * this.deal.exchangeRate;
    }
  }

  updateTeamMember(teamMember: any, event: any) {
    if (isNil(event)) this.teamMemberToAiUser.delete(teamMember);
    else this.teamMemberToAiUser.set(teamMember, event);
  }
  updateCoInvestments() {
    this.deal.investments.coInvestments = this.dealParameters.selectedCoInvestmentEntity.map((investment) => {
      return { investmentEntity: investment };
    });
  }
}

export class NewDeal {
  taskId: number;
  company: any;
  companySummary: any;
  deal: any;
  team: any;
  teamMemberInstanceList: any[];
  selectedWorkflow: any = null;
}
enum INVESTMENTTYPE {
  COINV = 'COINV',
  INITIALINV = 'INITIALINV',
  CROSSINV = 'CROSSINV',
  FOLLOWONINV = 'FOLLOWONINV',
}
