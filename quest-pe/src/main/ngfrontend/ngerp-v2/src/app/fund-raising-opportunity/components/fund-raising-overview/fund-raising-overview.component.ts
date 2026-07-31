import {
  Component,
  OnInit,
  ViewChild,
  Input,
  ViewContainerRef,
  Output,
  EventEmitter,
  AfterViewInit,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { FundRaising } from 'src/app/fund-raising-opportunity/models/fund-raising';
import { isNil } from 'lodash';
import { FundRaisingActivitiesComponent } from 'src/app/crm-activity/components/fund-raising-activities/fund-raising-activities.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { FundRaisingProfileComponent } from 'src/app/fund-raising-opportunity/components/fund-raising-profile/fund-raising-profile.component';
import { ActionsStepsListComponent } from 'src/app/actions-steps/components/actions-steps-list/actions-steps-list.component';
import { FundRaisingOpportunity } from '../../models/fund-raising-opportunity';
import { FundRaisingOpportunityService } from 'src/app/fund-raising-opportunity/services/fund-raising-opportunity.service';
import { AuditsService } from '../../../utils/services/audits.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-fund-raising-overview',
  templateUrl: './fund-raising-overview.component.html',
  styleUrls: ['./fund-raising-overview.component.css'],
})
export class FundRaisingOverviewComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('profile', { read: ViewContainerRef, static: false }) profileContainer: ViewContainerRef;
  @ViewChild('activities', { read: ViewContainerRef, static: false }) activitiesContainer: ViewContainerRef;
  @ViewChild('action', { read: ViewContainerRef, static: false }) actionContainer: ViewContainerRef;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  fundRaising: FundRaising = new FundRaising();
  profileComponent: FundRaisingProfileComponent;
  actionsComponent: ActionsStepsListComponent;
  activeIndex = 0;
  onTabChange(event: any) {
    this.activeIndex = event.index;

    if (event.index === 0) {
      setTimeout(async () => {
        await this.insertFRProfileComponent();
        await this.insertActionStepsComponent();
      });
    }

    if (event.index === 1) {
      setTimeout(async () => {
        await this.insertActivitiesComponent();
      });
    }
  }
  async ngAfterViewInit() {
    setTimeout(() => {
      this.onTabChange({ index: 0 });
    });
  }
  constructor(
    private moduleLoadService: ModuleLoadService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  async ngOnInit() {
    console.log('data', this.data);
    this.fundRaising.convertToFR(this.data);
  }
  setRelatedto() {
    this.data.fundRaisingRelated = true;
    this.data.editMode = true;
    this.data.relatedTo = true;
    this.data.investorRelated = true;
    this.data.investorVehicleRelated = true;
  }

  async insertFRProfileComponent() {
    this.profileContainer.clear();
    await this.moduleLoadService.loadModule(FundRaisingProfileComponent).then(() => {
      const profilefactory = this.moduleLoadService.cfr.resolveComponentFactory(FundRaisingProfileComponent);
      const profileComponent = profilefactory.create(this.profileContainer.parentInjector);
      profileComponent.instance.data = {
        ...this.data,
        fundRelated: this.data.fundRelated,
        fundRaisingRelated: this.data.fundRaisingRelated,
        investorRelated: this.data.investorRelated,
        isInvestorVehicle: this.data.investorVehicleRelated,
        investorVehicle: this.data.investorVehicle,
        editMode: this.data.editMode,
      };
      profileComponent.instance.FROpportunity = Object.assign(new FundRaisingOpportunity(), this.fundRaising);
      this.profileComponent = profileComponent.instance;
      this.profileContainer.insert(profileComponent.hostView);
      console.log('data', this.data);
    });
  }

  async insertActionStepsComponent() {
    this.actionContainer.clear();
    await this.moduleLoadService.loadModule(ActionsStepsListComponent).then(() => {
      const actionfactory = this.moduleLoadService.cfr.resolveComponentFactory(ActionsStepsListComponent);
      const ActionsStepsComponent = actionfactory.create(this.actionContainer.parentInjector);
      ActionsStepsComponent.instance.actions = this.fundRaising.actions;
      this.actionsComponent = ActionsStepsComponent.instance;
      this.actionsComponent.data = { ...this.data, byFundRaising: true };
      this.actionContainer.insert(ActionsStepsComponent.hostView);
      console.log('data', this.data);
    });
  }

  async insertActivitiesComponent() {
    this.activitiesContainer.clear();
    await this.moduleLoadService.loadModule(FundRaisingActivitiesComponent).then(() => {
      const activitiesfactory = this.moduleLoadService.cfr.resolveComponentFactory(FundRaisingActivitiesComponent);
      const activitiesComponent = activitiesfactory.create(this.activitiesContainer.parentInjector);
      activitiesComponent.instance.data = { ...this.data, fundName: this.fundRaising.fundName, isByFund: true };
      this.activitiesContainer.insert(activitiesComponent.hostView);
      console.log('data', activitiesComponent.instance.data);
    });
  }

  closeWindow() {
    this.closeEvent.emit();
  }

  validSave(): boolean {
    return (
      (!isNil(this.profileComponent.FROpportunity.investor) ||
        !isNil(this.profileComponent.FROpportunity.investorVehicle)) &&
      !isNil(this.profileComponent.FROpportunity.fundName) &&
      !isNil(this.profileComponent.FROpportunity.amount) &&
      !isNil(this.profileComponent.FROpportunity.fundName) &&
      !isNil(this.profileComponent.FROpportunity.fundRaisingStatus) &&
      !this.profileComponent.state.fundInvestorCombinationExist
    );
  }

  invalidApproach(): boolean {
    return this.profileComponent.state.invalidApproach;
  }

  saveFundRaising() {
    this.profileComponent.state.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (this.invalidApproach()) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    let fundRaising: FundRaising = new FundRaising();
    fundRaising.convertFromFROpportunity(this.profileComponent.FROpportunity);
    fundRaising.actions = this.actionsComponent.actions;
    this.fundRaisingOpportunityService.saveFundRaisingOpportunity(fundRaising).subscribe((res) => {
      this.profileComponent.FROpportunity.id = res.id;
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Edit,
        EntityEnum.FUNDRAISING,
      );
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }
}
