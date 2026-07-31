import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { NotificationStatusEnum, CompanyDetails, Contact } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { InvestmentPlan } from '../../models/InvestmentPlan';
import { FinancialPlan } from '../../models/FinancialPlan';
import { Project } from '../../models/Project';
import { RegionalDevelopmentGrantInfoComponent } from '../grant-information/regional-development-grant-info/regional-development-grant-info.component';
import { RegionalDevelopmentGrant } from '../../models/RegionalDevelopmentGrant';
import { InfrastructureExpensesService } from '../../services/infrastructure-expenses.service';
import { TranslateService } from '@ngx-translate/core';
import { GrantManagementService } from '../../services/grant-management.service';

@Component({
  selector: 'app-grant-profile',
  templateUrl: './grant-profile.component.html',
  styleUrls: ['./grant-profile.component.css'],
})
export class GrantProfileComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @ViewChild('RegionalDevelopmentComponentRef') regionalDevelopmentComponent: RegionalDevelopmentGrantInfoComponent;
  grantFirstAndSecondSliceDeblockedAmounts: any[];
  investmentPlan: InvestmentPlan;
  financialPlan: FinancialPlan;
  project: Project;
  company: CompanyDetails;
  promoter: Contact;
  benefitName: string;
  dataForRegionalDevelopmentGrantType: any;
  grant: RegionalDevelopmentGrant;
  translateData: any;

  constructor(
    private infrastructureExpensesService: InfrastructureExpensesService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    private grantManagementService: GrantManagementService,
  ) {
    this.translateService.get('GRANT').subscribe((res) => {
      this.translateData = res;
    });
  }

  ngOnInit(): void {
    this.initializeSliceAmounts();
    this.initDatas();
  }

  initializeSliceAmounts() {
    this.grantManagementService.getGrantById(this.data.id).subscribe((grant) => {
      const unlockRequestHistory = grant.unlockRequestHistory;
      const hasRequestStatus = (requestedStatus, status) =>
        unlockRequestHistory.some((item) => item.requestedStatus === requestedStatus && item.status === status);

      if (grant.status === 'DECISION' && !hasRequestStatus('FIRST_UNLOCK_REQUEST', 'PENDING')) {
        this.grantFirstAndSecondSliceDeblockedAmounts = [
          { title: this.translateData.FIRST_SLICE, unlocked: 0, unlocking: 0 },
          { title: this.translateData.SECOND_SLICE, unlocked: 0, unlocking: 0 },
          { title: 'Total', unlocked: 0, unlocking: 0 },
        ];
      } else if (grant.status === 'DECISION' && hasRequestStatus('FIRST_UNLOCK_REQUEST', 'PENDING')) {
        this.grantFirstAndSecondSliceDeblockedAmounts = [
          { title: this.translateData.FIRST_SLICE, unlocked: 0, unlocking: grant.firstSliceAmount },
          { title: this.translateData.SECOND_SLICE, unlocked: 0, unlocking: 0 },
          { title: 'Total', unlocked: 0, unlocking: grant.firstSliceAmount },
        ];
      } else if (
        grant.status === 'FIRST_UNLOCK_REQUEST' &&
        hasRequestStatus('FIRST_UNLOCK_REQUEST', 'FINISHED') &&
        !hasRequestStatus('SECOND_UNLOCK_REQUEST', 'PENDING')
      ) {
        this.grantFirstAndSecondSliceDeblockedAmounts = [
          { title: this.translateData.FIRST_SLICE, unlocked: grant.firstSliceAmount, unlocking: 0 },
          { title: this.translateData.SECOND_SLICE, unlocked: 0, unlocking: 0 },
          { title: 'Total', unlocked: grant.firstSliceAmount, unlocking: 0 },
        ];
      } else if (hasRequestStatus('SECOND_UNLOCK_REQUEST', 'FINISHED')) {
        this.grantFirstAndSecondSliceDeblockedAmounts = [
          { title: this.translateData.FIRST_SLICE, unlocked: grant.firstSliceAmount, unlocking: 0 },
          { title: this.translateData.SECOND_SLICE, unlocked: grant.secondSliceAmount, unlocking: 0 },
          { title: 'Total', unlocked: grant.firstSliceAmount + grant.secondSliceAmount, unlocking: 0 },
        ];
      } else if (hasRequestStatus('SECOND_UNLOCK_REQUEST', 'PENDING')) {
        this.grantFirstAndSecondSliceDeblockedAmounts = [
          { title: this.translateData.FIRST_SLICE, unlocked: grant.firstSliceAmount, unlocking: 0 },
          { title: this.translateData.SECOND_SLICE, unlocked: 0, unlocking: grant.secondSliceAmount },
          { title: 'Total', unlocked: grant.firstSliceAmount, unlocking: grant.secondSliceAmount },
        ];
      }
    });
  }

  initDatas() {
    this.promoter = this.data.promoter;
    this.project = this.data.project;
    this.company = this.project.company;
    this.investmentPlan = this.data.investmentPlan;
    this.financialPlan = this.data.financialPlan;
    this.benefitName = this.data.benefitName;
    if (this.benefitName == 'REGIONAL_DEVELOPMENT_GRANT') {
      this.dataForRegionalDevelopmentGrantType = { grant: this.data };
    } else if (this.benefitName == 'INFRASTRUCTURE_EXPENSES') {
      this.dataForRegionalDevelopmentGrantType = {
        grant: this.data,
        addInfraExp: true,
      };
    }
  }

  saveGrant() {
    this.grant = this.regionalDevelopmentComponent.getGrant();
    this.infrastructureExpensesService.saveGrant(this.grant).subscribe();
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      this.translateData.GRANT_SAVED,
    );
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }

  updateGrant() {
    this.grant = this.regionalDevelopmentComponent.getGrant();
    this.infrastructureExpensesService.updateGrant(this.grant).subscribe();
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      this.translateData.GRANT_UPDATED,
    );
    this.closeEvent.emit();
  }
}
