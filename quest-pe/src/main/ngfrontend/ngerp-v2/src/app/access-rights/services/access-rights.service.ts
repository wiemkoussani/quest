import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { ARModule } from '../models/module';
import { SharingRule } from '../models/SharingRule';
import { TableConfig } from '../components/access-rights.config';
import { PageQuery } from 'models-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { Privilege } from '../models/privilege';
import { AccessRightsModuleEnum, ModuleKeyToEnumMap } from '../models/module.enum';

@Injectable({
  providedIn: 'root',
})
export class AccessRightsService extends BaseHttpService {
  visiblityMap: Map<String, boolean> = new Map<String, boolean>();

  constructor(private http: HttpClient, public featureToggleService: FeatureToggleService) {
    super('');
    this.getViewEditSetVisibilityMap();
  }

  getModules(): Observable<any> {
    let uri = `${this.baseResourceURI}/modules`;
    let options = { ...this.options, withCredentials: true };
    return this.http.get(uri, options);
  }

  saveModule(module: ARModule): Observable<any> {
    let uri = `${this.baseResourceURI}/modules`;
    let options = { ...this.options, withCredentials: true };
    return this.http.post(uri, module, options);
  }

  getSubModuleEnum(moduleName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/modules/sub-modules/${moduleName}`;
    let options = { ...this.options, withCredentials: true };
    return this.http.get(uri, options);
  }

  getPrivilegeSetByModuleNameAndId(module: string, id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-right/set/${module}/${id}`;
    let options = { ...this.options, withCredentials: true };
    return this.http.get(uri, options);
  }

  loadSharingRules = (requestedPage: PageQuery, moduleName: string): Observable<any> => {
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (requestedPage.searchTerm) {
      params.searchTerm = requestedPage.searchTerm;
    }
    let uri = `${this.baseResourceURI}/sharing-rule/page`;
    options.params = params;
    if (moduleName !== null) {
      params.moduleName = moduleName;
    }
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };
  getSharingRuleById = (ruleId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/sharing-rule/${ruleId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

  getSharingRuleByIdAtSpecificRevision = (ruleId: number, revisionId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/sharing-rule/${ruleId}/revision${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

  saveSharingRule(sharingRule: SharingRule) {
    let uri = `${this.baseResourceURI}/sharing-rule`;
    let options = { ...this.options, withCredentials: true };
    return this.http.post(uri, sharingRule, options);
  }

  deleteSharingRule(id: number) {
    let uri = `${this.baseResourceURI}/sharing-rule/${id}`;
    let options = { ...this.options, withCredentials: true };
    return this.http.delete(uri, options);
  }

  getSharingRuleTableColumn = () => {
    return TableConfig.getSharingRuleTableColumns();
  };

  getPrivilegeFund(fundId: number, subModuleName: string, level: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-right/fund/${fundId}/subModule/${subModuleName}/level/${level}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  canAccessLoan(loanId: number, level: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-right/loan/${loanId}/level/${level}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  canAccessFundCashFlow(fundCashFlowId: number, level: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-right/fundCashFlow/${fundCashFlowId}/level/${level}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  canAccessFundRaising(fundRaisingId: number, level: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-right/fundRaising/${fundRaisingId}/level/${level}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  getDealHistoryPrivilegeLevel(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/access-right/deal-history/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  getFeatureToggleMap(): Map<string, string> {
    const featureToggleMap = new Map<string, string>();

    featureToggleMap.set('CONTACT_PROFILE', 'CONTACTS.NEW_PROFILE');
    featureToggleMap.set('CONTACT_ACTIVITIES', 'CONTACTS.CONTACTS_ITEMS.ACTIVITIES');
    featureToggleMap.set('CONTACT_ALERTS', 'CONTACTS.CONTACTS_ITEMS.ALERTS_AND_REMINDERS');
    featureToggleMap.set('CONTACT_DOCUMENTS', 'CONTACTS.CONTACTS_ITEMS.DOCUMENTS');
    featureToggleMap.set('CONTACT_KYC', 'CONTACTS.CONTACTS_ITEMS.KYC');
    featureToggleMap.set('CONTACT_RELATIONS', 'CONTACTS.CONTACTS_ITEMS.RELATIONS');
    featureToggleMap.set('CONTACT_LINKS', 'CONTACTS.CONTACTS_ITEMS.LINKS');
    featureToggleMap.set('CONTACT_FOLLOW_UP', 'CONTACTS.CONTACTS_ITEMS.CONTACT_FOLLOW_UP');

    featureToggleMap.set('COMPANY_PROFILE', 'COMPANY.COMPANY_ITEMS.PROFILE');
    featureToggleMap.set('COMPANY_ALERTS', 'COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES');
    featureToggleMap.set('COMPANY_FINANCIAL', 'COMPANY.COMPANY_ITEMS.FINANCIALS');
    featureToggleMap.set('COMPANY_ESG', 'COMPANY.COMPANY_ITEMS.ESG');
    featureToggleMap.set('COMPANY_ACCESS_RIGHTS', 'COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS');
    featureToggleMap.set('COMPANY_COMMITTEE', 'COMPANY.COMPANY_ITEMS.COMMITTEE');
    featureToggleMap.set('COMPANY_RELATIONS', 'COMPANY.COMPANY_ITEMS.RELATIONS');
    featureToggleMap.set('COMPANY_FOLLOW_UP', 'COMPANY.COMPANY_ITEMS.FOLLOW_UP');

    featureToggleMap.set('PIPELINE_PROFILE', 'DEAL.DEAL_ITEMS.PROFILE');
    featureToggleMap.set('PIPELINE_TEAM', 'DEAL.DEAL_ITEMS.TEAM');
    featureToggleMap.set('PIPELINE_ALERTS', 'DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES');
    featureToggleMap.set('PIPELINE_PROCESS', 'DEAL.DEAL_ITEMS.PROCESS');
    featureToggleMap.set('PIPELINE_FEES', 'DEAL.DEAL_ITEMS.FEES');
    featureToggleMap.set('PIPELINE_INSTRUMENTS', 'DEAL.DEAL_ITEMS.INSTRUMENTS');
    featureToggleMap.set('PIPELINE_INVESTMENT_CASHFLOW', 'DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW');
    featureToggleMap.set('PIPELINE_POSITION', 'DEAL.DEAL_ITEMS.POSITION');
    featureToggleMap.set('PIPELINE_VALUATION', 'DEAL.DEAL_ITEMS.VALUATION');
    featureToggleMap.set('PIPELINE_COMMITTEE', 'DEAL.DEAL_ITEMS.COMMITTEE');
    featureToggleMap.set('PIPELINE_LOANS', 'DEAL.DEAL_ITEMS.LOANS');
    featureToggleMap.set('PIPELINE_FINANCIALS', 'DEAL.DEAL_ITEMS.FINANCIALS');
    featureToggleMap.set('PIPELINE_METRICS', 'DEAL.DEAL_ITEMS.METRICS');
    featureToggleMap.set('PIPELINE_ESG', 'DEAL.DEAL_ITEMS.ESG');
    featureToggleMap.set('PIPELINE_VALUE_CREATION_PLAN', 'DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN');
    featureToggleMap.set('PIPELINE_CHECKLIST', 'DEAL.DEAL_ITEMS.CHECKLIST');
    featureToggleMap.set('PIPELINE_EXIT', 'DEAL.DEAL_ITEMS.EXIT');
    featureToggleMap.set('PIPELINE_ACCESS_RIGHTS', 'DEAL.DEAL_ITEMS.ACCESS_RIGHTS');
    featureToggleMap.set('PIPELINE_HISTORY', 'AUDIT.VIEW_HISTORY');
    featureToggleMap.set('PIPELINE_FORUM', 'DEAL.DEAL_ITEMS.FORUM');
    featureToggleMap.set('PIPELINE_MONITORING', 'DEAL.DEAL_ITEMS.MONITORING');
    featureToggleMap.set('PIPELINE_FOLLOW_UP', 'DEAL.DEAL_ITEMS.FOLLOW_UP');

    featureToggleMap.set('INVESTOR_PROFILE', 'INVESTORS.PROFILE');
    featureToggleMap.set('INVESTOR_ALERTS', 'INVESTORS.ALERTS_AND_REMINDERS');
    featureToggleMap.set('INVESTOR_FUNDS', 'INVESTORS.FUNDS');
    featureToggleMap.set('INVESTOR_BANK_ACCOUNT', 'INVESTORS.BANK_ACCOUNTS');
    featureToggleMap.set('INVESTOR_VEHICLES', 'INVESTORS.VEHICLES');
    featureToggleMap.set('INVESTOR_FUND_RAISING', 'INVESTORS.FUND_RAISING');
    featureToggleMap.set('INVESTOR_CONTACTS', 'DEAL.DEAL_ITEMS.KEY_CONTACT');
    featureToggleMap.set('INVESTOR_ACTIVITIES', 'INVESTORS.ACTIVITIES');
    featureToggleMap.set('INVESTOR_RELATIONS', 'INVESTORS.RELATIONS');
    featureToggleMap.set('INVESTOR_ROLE_ACCESS_MANAGEMENT', 'INVESTORS.ACCESS_RIGHTS');
    featureToggleMap.set('INVESTOR_CHAT', 'INVESTORS.CHAT');
    featureToggleMap.set('INVESTOR_FOLLOW_UP', 'INVESTORS.FOLLOW_UP');

    featureToggleMap.set('COMMITTEE_PROFILE', 'COMMITTEE.DETAILS');
    featureToggleMap.set('COMMITTEE_FOLLOW_UP', 'COMMITTEE.FOLLOW_UP');
    featureToggleMap.set('COMMITTEE_SIGNATURE', 'COMMITTEE.SIGNATURE');
    featureToggleMap.set('COMMITTEE_PRESENCE_FORM', 'COMMITTEE.PRESENCE_FORM');

    featureToggleMap.set('FUND_PROFILE', 'FUND.FUND_ITEMS.PROFILE');
    featureToggleMap.set('FUND_TEAM', 'FUND.FUND_ITEMS.TEAM');
    featureToggleMap.set('FUND_INVESTORS', 'FUND.FUND_ITEMS.INVESTORS');
    featureToggleMap.set('FUND_VALUATION', 'FUND.FUND_ITEMS.VALUATION');
    featureToggleMap.set('FUND_PORTFOLIO_MANAGEMENT', 'FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT');
    featureToggleMap.set('FUND_FUND_RAISING_AND_ACTIVITIES', 'FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES');
    featureToggleMap.set('FUND_DOCUMENTS', 'FUND.DOCUMENTS');
    featureToggleMap.set('FUND_ACCESS_RIGHTS', 'FUND.FUND_ITEMS.ACCESS_RIGHTS');
    featureToggleMap.set('FUND_FINANCIAL_STATEMENTS', 'FUND.FUND_ITEMS.FINANCIAL_STATEMENTS');
    featureToggleMap.set('FUND_ALERTS', 'CONTACTS.ALERTS');
    featureToggleMap.set('FUND_COMMITTEE', 'FUND.COMMITTEE');
    featureToggleMap.set('FUND_RELATIONS', 'FUND.FUND.RELATIONS');
    featureToggleMap.set('FUND_FORUM', 'FUND.FUND_ITEMS.FORUM');
    featureToggleMap.set('FUND_FOLLOW_UP', 'FUND.FOLLOW_UP');

    featureToggleMap.set('VEHICLE_PROFILE', 'INVESTORS.PROFILE');
    featureToggleMap.set('VEHICLE_ALERTS', 'INVESTORS.ALERTS_AND_REMINDERS');
    featureToggleMap.set('VEHICLE_FUNDS', 'INVESTORS.FUNDS');
    featureToggleMap.set('VEHICLE_BANK_ACCOUNT', 'INVESTORS.BANK_ACCOUNTS');
    featureToggleMap.set('VEHICLE_FUND_RAISING', 'INVESTORS.FUND_RAISING');
    featureToggleMap.set('VEHICLE_CONTACTS', 'DEAL.DEAL_ITEMS.KEY_CONTACT');
    featureToggleMap.set('VEHICLE_ACTIVITIES', 'INVESTORS.ACTIVITIES');
    featureToggleMap.set('VEHICLE_CHAT', 'INVESTORS.CHAT');
    featureToggleMap.set('VEHICLE_FOLLOW_UP', 'INVESTORS.FOLLOW_UP');

    return featureToggleMap;
  }

  getViewEditSetVisibilityMap(): void {
    this.visiblityMap = new Map<string, boolean>();
    const featureToggleMap = this.getFeatureToggleMap();
    featureToggleMap.forEach((_, featureKey) => {
      let isVisible = this.isFeatureVisible(featureKey);
      this.visiblityMap.set(featureKey, isVisible);
    });
  }

  isFeatureVisible(featureKey: string): boolean {
    const featureToggleMap = this.getFeatureToggleMap();
    const togglePath = featureToggleMap.get(featureKey);

    if (togglePath) {
      return this.featureToggleService.isVisible(togglePath);
    }

    return false;
  }

  filterSet(moduleSet: any[]) {
    return moduleSet.filter((module) => this.visiblityMap.get(module.toString()) !== false);
  }

  filterViewEditSetVisibilityModule(module: ARModule) {
    this.filterPrivilegeSets(module.ownerPrivilege);
    this.filterPrivilegeSets(module.fundTeamPrivilege);
    this.filterPrivilegeSets(module.dealTeamPrivilege);
    this.filterPrivilegeSets(module.publicPrivilege);
    module.subModuleSet = this.filterSet(module.subModuleSet);
  }

  filterPrivilegeSets(privilege: Privilege) {
    privilege.viewSet = this.filterSet(privilege.viewSet);
    privilege.editSet = this.filterSet(privilege.editSet);
  }

  isModuleValid(module: ARModule): boolean {
    if (ModuleKeyToEnumMap[module.name] == AccessRightsModuleEnum.ACTIVITY) {
      return true;
    }
    return (
      this.isValidPrivilege(module.ownerPrivilege) &&
      this.isValidPrivilege(module.fundTeamPrivilege) &&
      this.isValidPrivilege(module.dealTeamPrivilege) &&
      this.isValidPrivilege(module.publicPrivilege)
    );
  }

  isValidPrivilege(privilege: Privilege): boolean {
    if (privilege.editSet.length == 0 && privilege.level > 2) {
      return false;
    } else if (privilege.viewSet.length == 0 && privilege.level > 1) {
      return false;
    }
    return true;
  }
}
