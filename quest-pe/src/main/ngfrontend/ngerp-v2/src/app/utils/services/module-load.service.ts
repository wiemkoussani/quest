import { Injectable, Injector, NgModuleRef, ComponentFactoryResolver, Compiler } from '@angular/core';
import { LazyModulesMap } from 'src/app/utils/config/Lazy-Modules-Map';
import { ModulesComponentsMap } from 'src/app/utils/config/modules-components';
import { ModuleLoadServiceInterface } from './module-load-service-interface';
import { ModulesComponentsSelectorsMap } from '../config/modules-components-selectors';
import { FundLiberationModule } from '../../fund-liberation/fund-liberation.module';

@Injectable({
  providedIn: 'root',
})
export class ModuleLoadService implements ModuleLoadServiceInterface {
  // Deprecated
  modulesMap: any = LazyModulesMap.LAZYMODULESMAP;
  // Deprecated
  componentsMap: any = ModulesComponentsMap.MODULESCOMPONENTSMAP;
  componentsSelectorsMap: any = ModulesComponentsSelectorsMap.MODULESCOMPONENTSSELECTORSMAP;
  moduleRef: NgModuleRef<any>;
  cfr: ComponentFactoryResolver;
  private loadedModules: Map<string, any> = new Map();
  originModule: string = '';

  constructor(private injector: Injector, private compiler: Compiler, private resolver: ComponentFactoryResolver) {}

  async loadModule(component: any): Promise<void> {
    const factory = this.resolver.resolveComponentFactory(component);
    let moduleName =
      this.originModule.length != 0 ? this.originModule : this.getModuleByComponentSelector(factory.selector);
    if (!this.loadedModules.has(moduleName)) {
      await this.loadAndCompileModule(moduleName);
    }
    const moduleRef = this.loadedModules.get(moduleName);
    if (moduleRef != null) {
      this.cfr = moduleRef.componentFactoryResolver;
    }
    this.originModule = '';
  }

  async loadAndCompileModule(moduleName: string): Promise<void> {
    let moduleImport;
    switch (moduleName) {
      case 'ActionsStepsModule':
        moduleImport = import('src/app/actions-steps/actions-steps.module').then((m) => m.ActionsStepsModule);
        break;
      case 'AlertsModule':
        moduleImport = import('src/app/alerts/alerts.module').then((m) => m.AlertsModule);
        break;
      case 'CapitalCallsDistributionsModule':
        moduleImport = import('src/app/capital-calls-distributions/capital-calls-distributions.module').then(
          (m) => m.CapitalCallsDistributionsModule,
        );
        break;
      case 'ChecklistsModule':
        moduleImport = import('src/app/checklists/checklists.module').then((m) => m.ChecklistsModule);
        break;
      case 'CoInvestorsModule':
        moduleImport = import('src/app/co-investors/co-investor.module').then((m) => m.CoInvestorModule);
        break;
      case 'ContactsModule':
        moduleImport = import('src/app/contacts/contacts.module').then((m) => m.ContactsModule);
        break;
      case 'CrmActivityModule':
        moduleImport = import('src/app/crm-activity/crm-activity.module').then((m) => m.CrmActivityModule);
        break;
      case 'CrmContactModule':
        moduleImport = import('src/app/crm-contact/crm-contact.module').then((m) => m.CrmContactModule);
        break;
      case 'DashboardModule':
        moduleImport = import('src/app/dashboard/dashboard.module').then((m) => m.DashboardModule);
        break;
      case 'DealModule':
        moduleImport = import('src/app/deal/deal.module').then((m) => m.DealModule);
        break;
      case 'DocumentsModule':
        moduleImport = import('src/app/documents/documents.module').then((m) => m.DocumentsModule);
        break;
      case 'EsgModule':
        moduleImport = import('src/app/esg/esg.module').then((m) => m.EsgModule);
        break;
      case 'EventsModule':
        moduleImport = import('src/app/events/events.module').then((m) => m.EventsModule);
        break;
      case 'ExitModule':
        moduleImport = import('src/app/exit/exit.module').then((m) => m.ExitModule);
        break;
      case 'FinancialsModule':
        moduleImport = import('src/app/financials/financials.module').then((m) => m.FinancialsModule);
        break;
      case 'FundModule':
        moduleImport = import('src/app/fund/fund.module').then((m) => m.FundModule);
        break;
      case 'fundRaisingOpportunityModule':
        moduleImport = import('src/app/fund-raising-opportunity/fund-raising-opportunity.module').then(
          (m) => m.FundRaisingOpportunityModule,
        );
        break;
      case 'FundShareholderModule':
        moduleImport = import('src/app/fund-shareholder/fund-shareholder.module').then((m) => m.FundShareholderModule);
        break;
      case 'FundLiberationModule':
        moduleImport = import('src/app/fund-liberation/fund-liberation.module').then((m) => m.FundLiberationModule);
        break;
      case 'ShareholdingModule':
        moduleImport = import('src/app/shareholding/shareholding.module').then((m) => m.ShareholdingModule);
        break;
      case 'InvestmentCashflowsModule':
        moduleImport = import('src/app/investment-cashflows/investment-cashflows.module').then(
          (m) => m.InvestmentCashflowsModule,
        );
        break;
      case 'InvestorsModule':
        moduleImport = import('src/app/investors/investors.module').then((m) => m.InvestorsModule);
        break;
      case 'ParametersModule':
        moduleImport = import('src/app/parameters/parameters.module').then((m) => m.ParametersModule);
        break;
      case 'PipelineModule':
        moduleImport = import('src/app/pipeline/pipeline.module').then((m) => m.PipelineModule);
        break;
      case 'PortfolioModule':
        moduleImport = import('src/app/portfolio/portfolio.module').then((m) => m.PortfolioModule);
        break;
      case 'PortfolioCompanyModule':
        moduleImport = import('src/app/portfolio-company/portfolio-company.module').then(
          (m) => m.PortfolioCompanyModule,
        );
        break;
      case 'ReceivablesModule':
        moduleImport = import('src/app/receivables/receivables.module').then((m) => m.ReceivablesModule);
        break;
      case 'ShareholdersAndGovernanceModule':
        moduleImport = import('src/app/shareholders-and-governance/shareholders-and-governance.module').then(
          (m) => m.ShareholdersAndGovernanceModule,
        );
        break;
      case 'TasksModule':
        moduleImport = import('src/app/tasks/tasks.module').then((m) => m.TasksModule);
        break;
      case 'TeamModule':
        moduleImport = import('src/app/team/team.module').then((m) => m.TeamModule);
        break;
      case 'UserManagementModule':
        moduleImport = import('src/app/user-management/user-management.module').then((m) => m.UserManagementModule);
        break;
      case 'ValuationModule':
        moduleImport = import('src/app/valuation/valuation.module').then((m) => m.ValuationModule);
        break;
      case 'UtilsModule':
        moduleImport = import('src/app/utils/utils.module').then((m) => m.UtilsModule);
        break;
      case 'CalendarModule':
        moduleImport = import('src/app/calendar/quest-calendar.module').then((m) => m.QuestCalendarModule);
        break;
      case 'CompanyModule':
        moduleImport = import('src/app/company/company.module').then((m) => m.CompanyModule);
        break;
      case 'OutlookModule':
        moduleImport = import('src/app/outlook/outlook.module').then((m) => m.OutlookModule);
        break;
      case 'FundMeetingModule':
        moduleImport = import('src/app/fund-meeting/fund-meeting.module').then((m) => m.FundMeetingModule);
        break;
      case 'FeesModule':
        moduleImport = import('src/app/fees/fees.module').then((m) => m.FeesModule);
        break;
      case 'DeliverablesModule':
        moduleImport = import('src/app/deliverables/deliverables.module').then((m) => m.DeliverablesModule);
        break;
      case 'ProfileModule':
        moduleImport = import('src/app/profile/profile.module').then((m) => m.ProfileModule);
        break;
      case 'ConfigHistoryModule':
        moduleImport = import('src/app/config-history/config-history.module').then((m) => m.ConfigHistoryModule);
        break;
      case 'StatusModuleModule':
        moduleImport = import('src/app/status/status.module').then((m) => m.StatusModule);
        break;
      case 'WorkflowModuleModule':
        moduleImport = import('src/app/workflow/workfow.module').then((m) => m.WorkflowModule);
        break;
      case 'CustomChecklistBuilderModuleModule':
        moduleImport = import('src/app/custom-checklist-builder/custom-checklist-builder.module').then(
          (m) => m.CustomChecklistBuilderModule,
        );
        break;
      case 'AffinityPluginModuleModule':
        moduleImport = import('src/app/affinity-plugin/affinity-plugin.module').then((m) => m.AffinityPluginModule);
        break;
      case 'TimeSheetModuleModule':
        moduleImport = import('src/app/time-sheet/time-sheet.module').then((m) => m.TimeSheetModule);
        break;
      case 'CommitteeMeetingModuleModule':
        moduleImport = import('src/app/committee-meeting/committee-meeting.module').then(
          (m) => m.CommitteeMeetingModule,
        );
        break;
      case 'ReportingModule':
        moduleImport = import('src/app/reporting-dashboard/reporting.module').then((m) => m.ReportingModule);
        break;
      case 'ProcessBuilderModule':
        moduleImport = import('src/app/process-builder/process-builder.module').then((m) => m.ProcessBuilderModule);
        break;
      case 'LoansModule':
        moduleImport = import('src/app/loans/loans.module').then((m) => m.LoansModule);
        break;
      case 'NoticesModule':
        moduleImport = import('src/app/notices/notices.module').then((m) => m.NoticesModule);
        break;
      case 'InvestorCfScheduleModule':
        moduleImport = import('src/app/investor-cashflow-schedule/investor-cashflow-schedule.module').then(
          (m) => m.InvestorCashflowScheduleModule,
        );
        break;
      case 'ChatModuleModule':
        moduleImport = import('src/app/chat/chat.module').then((m) => m.ChatModule);
        break;
      case 'RoleAccessManagementModule':
        moduleImport = import('src/app/role-access-management/role-access-management.module').then(
          (m) => m.RoleAccessManagementModule,
        );
        break;
      case 'MetricsMonitoringModule':
        moduleImport = import('src/app/metrics-monitoring/metrics-monitoring.module').then(
          (m) => m.MetricsMonitoringModule,
        );
        break;
      case 'ForumModule':
        moduleImport = import('src/app/forum/forum.module').then((m) => m.ForumModule);
        break;
      case 'CustomRuleModule':
        moduleImport = import('src/app/custom-rule/custom-rule.module').then((m) => m.CustomRuleModule);
        break;
      case 'ComplianceAlertModule':
        moduleImport = import('src/app/compliance-alert/compliance-alert.module').then((m) => m.ComplianceAlertModule);
        break;
      case 'MissionRequestModule':
        moduleImport = import('src/app/mission-request/mission-request.module').then((m) => m.MissionRequestModule);
        break;
      case 'CrmMailingModule':
        moduleImport = import('src/app/crm-mailing/crm-mailing.module').then((m) => m.CrmMailingModule);
        break;
      case 'BidirectionalRelationModule':
        moduleImport = import('src/app/bidirectional-relations/bidirectional-relations.module').then(
          (m) => m.BidirectionalRelationsModule,
        );
        break;
      case 'GrantManagementModule':
        moduleImport = import('src/app/grant-management/grant-management.module').then((m) => m.GrantManagementModule);
        break;
      case 'RealTimeChatModule':
        moduleImport = import('chat-lib').then((m) => m.RealTimeChatModule);
        break;
      case 'InstrumentsModule':
        moduleImport = import('src/app/instruments/instruments.module').then((m) => m.InstrumentsModule);
        break;
      case 'ReportingLibModule':
        moduleImport = await import('reporting-lib').then((m) => m.DashboardModule);
        break;
      case 'FormBuilderLibModule':
        moduleImport = await import('form-builder-lib').then((m) => m.CustomFormModule);
        break;
      case 'ExternalCalendarsModule':
        moduleImport = import('src/app/external-calendars/external-calendars.module').then(
          (m) => m.ExternalCalendarsModule,
        );
        break;
      case 'FollowUpModule':
        moduleImport = import('src/app/follow-up/follow-up.module').then((m) => m.FollowUpModule);
        break;
      case 'IaChatModule':
        moduleImport = import('src/app/ia-chat/ia-chat.module').then((m) => m.IaChatModule);
        break;


        // default:
      //   throw new Error(`Unknown module: ${moduleName}`);
    }
    const module = await moduleImport;
    if (module != null) {
      const moduleFactory = await this.compiler.compileModuleAsync(module);
      const moduleRef = moduleFactory.create(this.injector);
      this.loadedModules.set(moduleName, moduleRef);
    }
  }

  /**
   * I have changed the module selection logic to use component selectors instead of component names
   * because, in the production build, 'component.name' will no longer be viable as the component names
   * will be shortened. However, the component selectors will not be shortened.
   *
   * Therefore, please ensure that component selectors are unique throughout the application
   * and add them to their respective modules in `MODULESCOMPONENTSSELECTORSMAP`.
   *
   * Author: thabet
   */
  getModuleByComponentSelector(componentSelector: string): string {
    let moduleName: string = '';
    Object.keys(this.componentsSelectorsMap).map((entry) => {
      if (this.componentsSelectorsMap[entry].includes(componentSelector)) {
        moduleName = entry;
      }
    });
    return moduleName;
  }

  getModule(component: string): string {
    let moduleName: string = '';
    Object.keys(this.componentsMap).map((entry) => {
      if (this.componentsMap[entry].includes(component)) {
        moduleName = entry;
      }
    });
    return moduleName;
  }

  getCfr(): ComponentFactoryResolver {
    return this.cfr;
  }
}
