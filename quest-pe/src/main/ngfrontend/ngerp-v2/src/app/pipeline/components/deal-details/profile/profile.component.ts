import { Component, ComponentFactoryResolver, Inject, Input, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { ActivitiesMeetingsComponent } from './activities-meetings/activities-meetings.component';
import { DocumentsListComponent } from '../../../../documents/components/documents-list/documents-list.component';
import { ShareholdingGovernanceOverviewComponent } from 'src/app/shareholders-and-governance/components/shareholding-governance-overview/shareholding-governance-overview.component';

import { CoInvestorsComponent } from 'src/app/co-investors/components/co-investors/co-investors.component';
import { ContactWindowComponent } from 'src/app/crm-contact/components/contact-window/contact-window.component';
import { PhaseHistoryComponent } from './phase-history/phase-history.component';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { DealProfileActiveViewService } from '../../../services/deal-profile-active-view.service';
import { ComponentType } from '@angular/cdk/portal';
import { CREATE_DEAL_COMPANY_DASHBOARD_TOKEN } from '../../../models/DealCompanyDashboardToken';
import { isNil } from 'lodash';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { StakeholderComponent } from './stakeholder/stakeholder.component';
import { RelatedDealsComponent } from './related-deals/related-deals.component';
import { DocumentLinkedToEnum } from 'models-lib';

@Component({
  selector: 'app-deal-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css'],
})
export class ProfileComponent extends AuditComponent implements OnInit {
  @ViewChild('AboutDeal', {
    read: ViewContainerRef,
    static: true,
  })
  aboutDealContainerRef: ViewContainerRef;
  @ViewChild('AboutTheCompany', {
    read: ViewContainerRef,
    static: true,
  })
  aboutTheCompanyContainer: ViewContainerRef;
  @ViewChild('ShareholdersComponent', {
    read: ViewContainerRef,
    static: true,
  })
  shareholdersContainerRef: ViewContainerRef;
  @ViewChild('DocumentsComponent', {
    read: ViewContainerRef,
    static: true,
  })
  documentsComponentRef: ViewContainerRef;
  @ViewChild('Overview', {
    read: ViewContainerRef,
    static: true,
  })
  overviewContainer: ViewContainerRef;
  @ViewChild('ActivitiesAndMeetings', {
    read: ViewContainerRef,
    static: true,
  })
  activitiesAndMeetingsContainer: ViewContainerRef;
  @ViewChild('CoInvestorsComponent', {
    read: ViewContainerRef,
    static: true,
  })
  coInvestorsComponentRefContainer: ViewContainerRef;
  @ViewChild('DocumentsInputComponent', {
    read: ViewContainerRef,
    static: true,
  })
  documentsComponentRefContainer: ViewContainerRef;
  @ViewChild('Contacts', {
    read: ViewContainerRef,
    static: true,
  })
  contactsComponentRefContainer: ViewContainerRef;
  @ViewChild('Stakeholder', {
    read: ViewContainerRef,
    static: true,
  })
  stakeholdersComponentRefContainer: ViewContainerRef;
  @ViewChild('RelatedDeals', {
    read: ViewContainerRef,
    static: true,
  })
  relatedDealsComponentRefContainer: ViewContainerRef;
  @ViewChild('PhaseHistoryComponent', {
    read: ViewContainerRef,
    static: true,
  })
  phaseHistoryComponentRefContainer: ViewContainerRef;
  hasUpdateAccess: boolean = true;
  viewDisplayByIndex: Map<number, any> = new Map();

  constructor(
    @Inject(CREATE_DEAL_COMPANY_DASHBOARD_TOKEN) private component: ComponentType<any>,
    sharedService: SharedAuditService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
    private overviewActiveService: DealProfileActiveViewService,
  ) {
    /* this.viewDisplayByIndex.set(0, this.injectAboutDealComponent);
    this.viewDisplayByIndex.set(1, this.injectAboutCompanyComponent); */
    super(sharedService);
    this.viewDisplayByIndex.set(0, this.injectOverviewComponent);
    this.viewDisplayByIndex.set(1, this.injectActivitiesMeetingComponent);
    this.viewDisplayByIndex.set(2, this.injectContactComponent);
    this.viewDisplayByIndex.set(3, this.injectStakeholdersComponent);
    this.viewDisplayByIndex.set(4, this.injectRelatedDealsComponent);
    this.viewDisplayByIndex.set(5, this.injectShareholdersComponent);
    this.viewDisplayByIndex.set(6, this.injectCoInvestorComponent);
    this.viewDisplayByIndex.set(7, this.injectPhaseHistoryComponent);
    this.viewDisplayByIndex.set(8, this.injectDocumentComponent);
  }

  ngOnInit() {
    this.injectOverviewComponent();
  }

  onTabChange(event) {
    this.viewDisplayByIndex.get(event.index)();
  }

  injectContactComponent = () => {
    console.log(this.data);
    this.overviewActiveService.setSubjectValue(false);
    this.contactsComponentRefContainer.detach();
    this.moduleLoadService.loadModule(ContactWindowComponent).then(() => {
      const contactsFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactWindowComponent);
      const contactsComponent = contactsFactory.create(this.contactsComponentRefContainer.parentInjector);
      contactsComponent.instance.data = {
        ...this.data,
        relatedComponent: 'deal',
        id: this.data.deal.id,
        entity: this.data.deal.company,
        hasUpdateAccess: this.hasUpdateAccess,
      };
      this.contactsComponentRefContainer.insert(contactsComponent.hostView);
    });
  };
  injectStakeholdersComponent = () => {
    this.overviewActiveService.setSubjectValue(false);
    this.stakeholdersComponentRefContainer.detach();
    this.moduleLoadService.loadModule(StakeholderComponent).then(() => {
      const stakeholdersFactory = this.moduleLoadService.cfr.resolveComponentFactory(StakeholderComponent);
      const stakeholdersComponent = stakeholdersFactory.create(this.stakeholdersComponentRefContainer.parentInjector);
      stakeholdersComponent.instance.deal = this.data.deal;
      stakeholdersComponent.instance.readOnly = !isNil(this.data.readOnly);
      stakeholdersComponent.instance.revisionId = this.data.revisionId;
      this.stakeholdersComponentRefContainer.insert(stakeholdersComponent.hostView);
    });
  };
  injectRelatedDealsComponent = () => {
    this.overviewActiveService.setSubjectValue(false);
    this.relatedDealsComponentRefContainer.detach();
    this.moduleLoadService.loadModule(RelatedDealsComponent).then(() => {
      const relatedDealsFactory = this.moduleLoadService.cfr.resolveComponentFactory(RelatedDealsComponent);
      const relatedDealsComponent =
        this.relatedDealsComponentRefContainer.createComponent(relatedDealsFactory); /* relatedDealsFactory
                .create(this.relatedDealsComponentRefContainer.parentInjector); */
      relatedDealsComponent.instance.deal = this.data.deal;
      relatedDealsComponent.instance.readOnly = this.data.readOnly;
      this.relatedDealsComponentRefContainer.insert(relatedDealsComponent.hostView);
    });
  };
  injectOverviewComponent = () => {
    this.overviewActiveService.setSubjectValue(true);
    this.overviewContainer.detach();
    const overviewFactory = this.componentFactoryResolver.resolveComponentFactory(this.component);
    const overviewComponent = overviewFactory.create(this.overviewContainer.parentInjector);
    if (this.data.readOnly == true) {
      this.data.deal = this.data.entity;
      console.log('this.entity');
      console.log(this.data.entity);
    }
    let data: any = { ...this.data, deal: this.data.deal };
    overviewComponent.instance.data = data;
    overviewComponent.instance.isCoInvForkStatus = this.data.isCoInvForkStatus;
    overviewComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    this.overviewContainer.insert(overviewComponent.hostView);
  };

  injectActivitiesMeetingComponent = () => {
    this.overviewActiveService.setSubjectValue(false);
    this.activitiesAndMeetingsContainer.detach();
    const activitiesMeetingsFactory =
      this.componentFactoryResolver.resolveComponentFactory(ActivitiesMeetingsComponent);
    const activitiesMeetingsComponent = activitiesMeetingsFactory.create(
      this.activitiesAndMeetingsContainer.parentInjector,
    );
    let data: any = {
      ...this.data,
      deal: this.data.deal,
      operationOrigin: this.data.operationOrigin,
    };
    activitiesMeetingsComponent.instance.data = data;
    activitiesMeetingsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    this.activitiesAndMeetingsContainer.insert(activitiesMeetingsComponent.hostView);
  };

  injectShareholdersComponent = () => {
    this.overviewActiveService.setSubjectValue(false);
    this.shareholdersContainerRef.detach();
    this.moduleLoadService.loadModule(ShareholdingGovernanceOverviewComponent).then(() => {
      const shareholdersFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        ShareholdingGovernanceOverviewComponent,
      );
      const shareholdersComponent = shareholdersFactory.create(this.shareholdersContainerRef.parentInjector);
      shareholdersComponent.instance.deal = this.data.deal;
      shareholdersComponent.instance.data = { ...this.data };
      shareholdersComponent.instance.disabledHeldHistorySection = !this.data.deal.inPortfolio;
      shareholdersComponent.instance.revisionId = this.data.revisionId;
      this.shareholdersContainerRef.insert(shareholdersComponent.hostView);
    });
  };

  injectCoInvestorComponent = () => {
    this.overviewActiveService.setSubjectValue(false);
    this.coInvestorsComponentRefContainer.detach();
    this.moduleLoadService.loadModule(CoInvestorsComponent).then(() => {
      const coInvestorsFactory = this.moduleLoadService.cfr.resolveComponentFactory(CoInvestorsComponent);
      const coInvestorsComponent = coInvestorsFactory.create(this.coInvestorsComponentRefContainer.parentInjector);
      coInvestorsComponent.instance.data = { ...this.data, deal: this.data.deal };
      coInvestorsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.coInvestorsComponentRefContainer.insert(coInvestorsComponent.hostView);
    });
  };

  injectPhaseHistoryComponent = () => {
    this.overviewActiveService.setSubjectValue(false);
    this.phaseHistoryComponentRefContainer.detach();
    const phaseHistoryFactory = this.componentFactoryResolver.resolveComponentFactory(PhaseHistoryComponent);
    const phaseHistoryComponent = phaseHistoryFactory.create(this.documentsComponentRefContainer.parentInjector);
    phaseHistoryComponent.instance.data = { ...this.data, dealId: this.data.deal.id };
    this.phaseHistoryComponentRefContainer.insert(phaseHistoryComponent.hostView);
  };

  injectDocumentComponent = () => {
    this.overviewActiveService.setSubjectValue(false);
    this.documentsComponentRefContainer.detach();
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      const documentsFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const documentsComponent = documentsFactory.create(this.documentsComponentRefContainer.parentInjector);
      documentsComponent.instance.africinvestEntity = this.data.deal.company;
      documentsComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.DEAL];
      documentsComponent.instance.dealId = this.data.deal.id;
      documentsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      documentsComponent.instance.readOnly = !isNil(this.data.readOnly);
      documentsComponent.instance.revisionId = this.data.revisionId;
      this.documentsComponentRefContainer.insert(documentsComponent.hostView);
    });
  };
}
