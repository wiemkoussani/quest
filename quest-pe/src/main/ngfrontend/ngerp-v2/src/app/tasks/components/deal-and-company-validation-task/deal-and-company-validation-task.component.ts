import { AfterViewInit, Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { ConfirmationDialogService, Window, WindowConfigService, WindowService } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';
import { ReasonOfRejectionComponent } from '../reason-of-rejection/reason-of-rejection.component';
import { SMALL } from 'utils-lib';
import { REASON_OF_REJECTION_CONFIG } from '../../../pipeline/pipeline.config';
import { CompanyService } from '../../../company/services/company.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CustomAboutDealComponent } from '../../../pipeline/components/deal-details/profile/custom-about-deal/custom-about-deal.component';
import { CustomAboutCompanyComponent } from '../../../pipeline/components/custom-about-company/custom-about-company.component';
import { isNil } from 'lodash';
import { CONFIG } from '../../../../environments/overviewFieldsConfig';
import { NotificationService } from '../../../utils/services/notification.service';
import { TaskOpportunity } from '../../models/task-opportunity';
import { DealService } from '../../../deal/services/deal.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-deal-and-company-validation-task',
  templateUrl: './deal-and-company-validation-task.component.html',
  styleUrls: ['./deal-and-company-validation-task.component.css'],
})
export class DealAndCompanyValidationTaskComponent extends Window implements OnInit {
  @ViewChild('AboutDeal', { read: ViewContainerRef, static: true }) aboutDealContainerRef: ViewContainerRef;
  @ViewChild('AboutTheCompany', { read: ViewContainerRef, static: true }) aboutTheCompanyContainer: ViewContainerRef;

  customAboutDealComponent: CustomAboutDealComponent;
  customAboutCompanyComponent: CustomAboutCompanyComponent;

  taskToBeValidated: TaskOpportunity;
  translateData: any;
  translateTaskOpportunity: any;
  translateDeal: any;
  fieldSetsWithRelatedFields: any = {};

  constructor(
    private dealService: DealService,
    private globalMessageService: GlobalMessageService,
    private companyService: CompanyService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private notificationService: NotificationService,
  ) {
    super();
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('TASKS.TASK_OPPORTUNITY').subscribe((res) => {
      this.translateTaskOpportunity = res;
    });
    this.translateService.get('DEAL').subscribe((res) => {
      this.translateDeal = res;
    });
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
  }

  ngOnInit(): void {
    this.createCustomAboutCompanyComponent();
    this.createCustomAboutDealComponent();
  }

  setCompanyOwner() {
    this.customAboutCompanyComponent.aboutCompanyComponent.aboutCompanyData.company.companyOwners = [
      { ...this.notificationService.user },
    ];
  }

  createCustomAboutCompanyComponent() {
    const aboutTheCompanyFactory = this.componentFactoryResolver.resolveComponentFactory(CustomAboutCompanyComponent);
    const abouTheCompanyComponent = aboutTheCompanyFactory.create(this.aboutTheCompanyContainer.parentInjector);
    this.customAboutCompanyComponent = abouTheCompanyComponent.instance;
    // if (!isNil(this.data.viewStepContext)) {
    //     this.customAboutCompanyComponent.data.viewMode = true;
    //
    // }
    if (!isNil(this.data.task.dealDetails.companyDetails.countriesOfOperations)) {
      this.customAboutCompanyComponent.data.countriesOfOperations =
        this.data.task.dealDetails.companyDetails.countriesOfOperations;
    }
    this.customAboutCompanyComponent.data.company = this.data.task.dealDetails.companyDetails;

    // this.customAboutCompanyComponent.data.company.convertToCompany(this.data.task.dealOpportunity.companyOpportunity);
    this.customAboutCompanyComponent.data.company.companyOwners = [{ ...this.notificationService.user }];

    this.customAboutCompanyComponent.data.deal = this.data.task.dealDetails;
    this.customAboutCompanyComponent.data.isFillMandatoryMode = false;
    this.customAboutCompanyComponent.data.editCompanyProfileMode = false;
    this.customAboutCompanyComponent.data.fieldSetsWithRelatedFields = this.fieldSetsWithRelatedFields;
    this.customAboutCompanyComponent.data.fromTaskOpportunity = true;

    this.aboutTheCompanyContainer.insert(abouTheCompanyComponent.hostView);
  }

  createCustomAboutDealComponent() {
    const aboutDealFactory = this.componentFactoryResolver.resolveComponentFactory(CustomAboutDealComponent);
    const customAboutDealComponentRef = this.aboutDealContainerRef.createComponent(aboutDealFactory);
    this.customAboutDealComponent = customAboutDealComponentRef.instance;

    this.customAboutDealComponent.data.deal = this.data.task.dealDetails;
    this.customAboutDealComponent.data.deal.dealOwners = [{ ...this.notificationService.user }];
    this.customAboutDealComponent.data.company = this.data.task.dealDetails.companyDetails;

    this.customAboutDealComponent.data.deal.investmentType = this.data.task.dealDetails.investmentType;

    this.customAboutDealComponent.data.countriesOfOperations = this.data.task.dealDetails.countriesOfOperations;

    this.customAboutDealComponent.data.fieldSetsWithRelatedFields = this.fieldSetsWithRelatedFields;
    this.customAboutDealComponent.data.isFillMandatoryMode = false;
    this.customAboutDealComponent.data.iCAproval = [];
    this.customAboutDealComponent.data.icApprovals = this.data.task.dealDetails.icApprovals;
    this.customAboutDealComponent.data.subICApproval = [];
    this.customAboutDealComponent.data.dynamicDealMainTerm = [];
    this.customAboutDealComponent.data.customKeyFigureFields = [];
    this.customAboutDealComponent.data.customValuationAtEntryFields = [];
    this.customAboutDealComponent.data.customOtherDealInfoFields = [];
    this.customAboutDealComponent.data.customDealOverviewFields = [];
    this.customAboutDealComponent.data.taskId = null;
    this.customAboutDealComponent.data.relatedValidationTaskId = null;
    this.customAboutDealComponent.data.fromTaskOpportunity = true;
    this.customAboutDealComponent.data.isEditable = false;
  }

  proceedWithSave = () => {
    this.taskToBeValidated = new TaskOpportunity();
    this.taskToBeValidated.taskId = this.data.task.id;
    this.taskToBeValidated.selectedWorkflow = this.customAboutDealComponent.selectedCustomWorkflow;
    this.taskToBeValidated.teamMemberInstanceList = this.customAboutDealComponent.toTeamMemberInstanceList();
    this.customAboutDealComponent.updateConfidential();
    this.taskToBeValidated.dealDetails = this.customAboutDealComponent.aboutDealComponent.dealDetails;
    this.taskToBeValidated.companyDetails = this.customAboutCompanyComponent.aboutCompanyComponent.company;

    this.dealService.validateOpportunity(this.taskToBeValidated).subscribe(
      (res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Deal had been saved successfully',
        );
        this.reference.display = false;
        this.windowService.removeFromActiveWindow(this.reference);
      },
      (error2) => {
        if (error2.status == 406) this.confirmationDialogService.displayAlertModal('Fund in charge is required');
        if (error2.status == 400)
          this.confirmationDialogService.displayAlertModal('Last saved workflow version is not full configured');
        if (error2.status == 404)
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Unable to save deal',
          );
        if (error2.status == 409)
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Investment entity is required for Follow On deals',
            'Failed',
          );
      },
    );
  };

  saveOpportunity() {
    if (
      this.customAboutCompanyComponent.aboutCompanyComponent.isDuplicatedShortName ||
      this.customAboutCompanyComponent.aboutCompanyComponent.state.isDuplicateName ||
      this.customAboutCompanyComponent.aboutCompanyComponent.isDuplicatedCompanyId
    ) {
      this.confirmationDialogService
        .displayConfirmModal(this.translateTaskOpportunity.DUPLICATED_COMPANY_MESSAGE)
        .subscribe(() => {
          if (this.customAboutDealComponent.aboutDealComponent.isDuplicatedDeal)
            this.confirmationDialogService.displayAlertModal(this.translateDeal.DEAL_NAME_ALREADY_EXIST);
          else this.proceedWithSave();
        });
    } else {
      if (this.customAboutDealComponent.aboutDealComponent.isDuplicatedDeal)
        this.confirmationDialogService.displayAlertModal(this.translateDeal.DEAL_NAME_ALREADY_EXIST);
      else this.proceedWithSave();
    }
  }

  save() {
    this.confirmationDialogService
      .displayConfirmModal(this.translateTaskOpportunity.CONFIRM_OPPORTUNITY_VALIDATION)
      .subscribe(() => {
        this.companyService
          .checkIsInvestorOrSicarType(
            this.data.task.dealDetails.companyDetails.name,
            this.data.task.dealDetails.companyDetails.shortName,
          )
          .subscribe(
            (res) => {
              if (res.result) {
                this.confirmationDialogService.displayAlertModal(
                  this.translateTaskOpportunity.COMPANY_INVESTOR_OR_SICAR_TYPE_MESSAGE,
                );
              } else {
                this.saveOpportunity();
              }
            },
            () => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Error,
                'Something went wrong error',
                'Something went wrong error',
              );
              return;
            },
          );
      });
  }

  reject() {
    this.confirmationDialogService.displayConfirmModal(this.translateData.REJECT_TASK).subscribe(() => {
      this.data.taskType = 'DEAL_VALIDATION_TASK';
      this.windowService
        .openWindow(
          ReasonOfRejectionComponent,
          this.data,
          this.windowConfigService.createConfig(SMALL, 'Reason of rejection'),
          REASON_OF_REJECTION_CONFIG,
        )
        .then((window) =>
          window.onDataChange.subscribe((res) => {
            this.closeEvent.emit();
            this.dataChangeEvent.emit('Rejection');
          }),
        );
    });
  }
}
