import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { Window } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';
import { TasksService } from '../../services/tasks.service';
import { CustomAboutDealComponent } from '../../../pipeline/components/deal-details/profile/custom-about-deal/custom-about-deal.component';
import { CustomAboutCompanyComponent } from '../../../pipeline/components/custom-about-company/custom-about-company.component';
import { isNil } from 'lodash';
import { CONFIG } from '../../../../environments/overviewFieldsConfig';
import { CompanyDetails } from 'models-lib';
import { NotificationService } from '../../../utils/services/notification.service';

@Component({
  selector: 'app-deal-and-company-evaluation-task',
  templateUrl: './deal-and-company-evaluation-task.component.html',
  styleUrls: ['./deal-and-company-evaluation-task.component.css'],
})
export class DealAndCompanyEvaluationTaskComponent extends Window implements OnInit {
  @ViewChild('deal') customAboutDealComponent: CustomAboutDealComponent;
  @ViewChild('company') customAboutCompanyComponent: CustomAboutCompanyComponent;

  @ViewChild('AboutDeal', { read: ViewContainerRef, static: true }) aboutDealContainerRef: ViewContainerRef;
  @ViewChild('AboutTheCompany', { read: ViewContainerRef, static: true }) aboutTheCompanyContainer: ViewContainerRef;

  isValid: boolean = true;
  dataDeal: any;
  dataCompany: any;
  translateTaskOpportunity: any;
  comment: Text = new Text();
  overviewFieldsConfig: any = CONFIG.FieldSetsConfig;
  fieldSetsWithRelatedFields: any = {};

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private translateService: TranslateService,
    private taskService: TasksService,
    private notificationService: NotificationService,
  ) {
    super();
    this.translateService.get('TASK_OPPORTUNITY').subscribe((res) => {
      this.translateTaskOpportunity = res;
    });
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
  }

  ngOnInit(): void {
    this.createAboutDealComponent();
    this.createAboutCompanyComponent();
  }

  createAboutDealComponent() {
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

  createAboutCompanyComponent() {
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

  submit() {
    let evaluation = {
      taskId: this.data.task.id,
      valid: this.isValid,
      comment: this.comment.length == 0 ? null : this.comment,
    };
    this.taskService.sendEvaluation(evaluation).subscribe(
      (res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      },
      (error) => {
        console.log(error);
      },
    );
  }
}
