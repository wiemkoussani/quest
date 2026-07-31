import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CustomSearchEntityEnum, SearchableEntityEnum } from 'utils-lib';
import { SelectItemGroup } from 'primeng/api';
import { isNil } from 'lodash';

@Injectable()
export class SearchService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getGlobalSearchResults(searchWord: string, isPartial: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/global-searches`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<Observable<any>>(`${uri}?isPartial=${isPartial}&word=${searchWord}`, options);
  }

  searchBeneficiaryOwnerNames = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-funds-companies-other-companies-contacts-users`;

    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchFunds = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchFundsRelatedToDealCompany = (word: string, companyId): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/related-to-company/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (!isNil(word)) {
      params.word = word;
    }
    if (!isNil(companyId)) {
      params.companyId = companyId;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchFundsRelatedToNoticeImport = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/notice/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchInvestorsCompaniesOtherCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchInPortfolioCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/in-portfolio-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchDealCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies/deal-category`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchSicarCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/sicar/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchCompaniesOtherCategoriesDealCategories = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies/other-category-deal-category`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    let observable = this.httpClient.get<any>(uri, options);
    observable.subscribe((res) => {
      console.log(res);
    });
    return observable;
  };

  public getInvestorSearchResults = (word: string, parent?: boolean): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-investors-names`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    if (parent) {
      params.parent = parent;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public getParentInvestorSearchResults = (word: string, parent?: boolean): Observable<any> => {
    return this.getInvestorSearchResults(word, true);
  };

  public searchInvestors = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public searchInvestorsShareholders = (word: string, fundId, isDebtFilterEnabled): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors/shareholders`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    if (fundId != null) {
      params.fundId = fundId;
    }
    if (isDebtFilterEnabled != null) {
      params.isDebtFilterEnabled = isDebtFilterEnabled;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchInvestorsDebt = (d): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors/debt`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public getContactsSearchResults = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchFoundFunds = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchGlobalEntity = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-funds-companies-other-companies-contacts-users-spv`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchContactUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/contacts-users`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public foundInvestorsCompaniesOtherCompaniesContactsTagsFunds = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies-contacts-tags-funds`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };
  public foundInvestorsVehiclesCompaniesOtherCompaniesContactsTagsFunds = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-vehicles-companies-other-companies-contacts-tags-funds`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };
  public foundContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/contacts-users`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public foundUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-users`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public getCompaniesOtherCompaniesContacts = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies-other-companies-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public getContacts = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public foundInvestorsCompaniesOtherCompaniesContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies-contacts-users`;
    let options = { ...this.options };

    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public getFoundInvestorsCompaniesOtherCompaniesContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies-contacts-users`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchByWordAndEntitiesNoAccessRights = (word: string, types: CustomSearchEntityEnum[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/types`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    params.includeAccessRights = false;
    options.params = params;
    return this.httpClient.post<any>(uri, types, options);
  };

  public searchByWordAndEntities = (word: string, types: CustomSearchEntityEnum[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/types`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.post<any>(uri, types, options);
  };

  public searchByWordAndEntitiesAndDeal = (word: string, types: CustomSearchEntityEnum[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/types-deals`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.post<any>(uri, types, options);
  };
  public getSearchHistory = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/search/history`;
    let options = { ...this.options };
    return this.httpClient.get(uri, options);
  };

  public saveNewSearch = (entityId: number, entityType: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/search/history`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.entityId = entityId;
    params.entityType = entityType;
    options.params = params;
    return this.httpClient.post<any>(uri, {}, options);
  };
  public searchByWordAndEntitiesAndDealNoAccessRights = (
    word: string,
    types: CustomSearchEntityEnum[],
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/types-deals`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    params.includeAccessRights = false;
    options.params = params;
    return this.httpClient.post<any>(uri, types, options);
  };

  public searchContactsOtherCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/other-companies-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public searchContactsInvetorCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investor-companies-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public searchInvestorsFundsContactsCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-funds-contacts-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  public searchAlertRelatedToEntities = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/alert-relatedTo`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  public searchInvestorsContacts = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  public foundInvestorsContacts = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-contacts/all`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  public foundOtherCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  public foundMessageReceivers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/chat-receivers`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };
  public foundFundsInvestorsOtherCompaniesContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds-investors-other-companies-contacts-users`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public foundTags = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/tags`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public getUsersFundsTeamDealsTeam = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/users-funds-teams-deals-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  public searchEntitiesByTypesAndName = (word: string, types: SearchableEntityEnum[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/mixed-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.post<any>(uri, types, options);
  };

  public getEntitiesByIds = (ids: number[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/ids`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, ids, options);
  };

  public getAfricinvestEntitySummaryById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri + id, options);
  }

  public getMissionsByWord = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/missions/search`;
    let params: any = {};
    params.word = word;
    let options = { ...this.options };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public getCompanyListCashflowValidated = (fundId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies-cashflow/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, fundId, options);
  };

  public getCompanyListLoanValidated = (fundId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies-loan/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, fundId, options);
  };

  public groupResults(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    const groups = {
      [SearchableEntityEnum.USER]: { label: SearchableEntityEnum.USER, items: [] },
      [SearchableEntityEnum.CONTACT]: { label: SearchableEntityEnum.CONTACT, items: [] },
      [SearchableEntityEnum.INVESTOR]: { label: SearchableEntityEnum.INVESTOR, items: [] },
      [SearchableEntityEnum.FUND]: { label: SearchableEntityEnum.FUND, items: [] },
      [SearchableEntityEnum.COMPANY]: { label: SearchableEntityEnum.COMPANY, items: [] },
      [SearchableEntityEnum.TAG]: { label: SearchableEntityEnum.TAG, items: [] },
      ['DEAL_TEAM']: {
        label: 'Deal Teams',
        items: [],
      },
      ['FUND_TEAM']: {
        label: 'Fund Teams',
        items: [],
      },
    };

    for (let entity of serchResults) {
      if (entity.type) {
        switch (entity.type) {
          case 'USER':
            groups[SearchableEntityEnum.USER].items.push(entity);
            break;
          case 'CONTACT':
            groups[SearchableEntityEnum.CONTACT].items.push(entity);
            break;
          case 'INVESTOR':
            groups[SearchableEntityEnum.INVESTOR].items.push(entity);
            break;
          case 'FUND':
            groups[SearchableEntityEnum.FUND].items.push(entity);
            break;
          case 'COMPANY':
            groups[SearchableEntityEnum.COMPANY].items.push(entity);
            break;
          case 'TAG':
            groups[SearchableEntityEnum.TAG].items.push(entity);
            break;
          case 'DEAL_TEAM':
            groups.DEAL_TEAM.items.push(entity);
            break;
          case 'FUND_TEAM':
            groups.FUND_TEAM.items.push(entity);
            break;
        }
      }
    }
    for (const groupKey in groups) {
      if (groups[groupKey].items.length > 0) {
        selectedItemGroups.push(groups[groupKey]);
      }
    }
    return selectedItemGroups;
  }

  public groupUsers(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    let itemGroup: SelectItemGroup = {
      label: SearchableEntityEnum.USER,
      items: [],
    };
    for (let entity of serchResults) {
      itemGroup.items.push(entity);
    }
    selectedItemGroups.push(itemGroup);
    return selectedItemGroups;
  }
  groupTags(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    let itemGroup: SelectItemGroup = {
      label: SearchableEntityEnum.TAG,
      items: [],
    };
    for (let entity of serchResults) {
      itemGroup.items.push(entity);
    }
    selectedItemGroups.push(itemGroup);
    return selectedItemGroups;
  }
  groupCompanies(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    let itemGroup: SelectItemGroup = {
      label: SearchableEntityEnum.COMPANY,
      items: [],
    };
    for (let entity of serchResults) {
      itemGroup.items.push(entity);
    }
    selectedItemGroups.push(itemGroup);
    return selectedItemGroups;
  }
  groupInvestors(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    let itemGroup: SelectItemGroup = {
      label: SearchableEntityEnum.INVESTOR,
      items: [],
    };
    for (let entity of serchResults) {
      itemGroup.items.push(entity);
    }
    if (itemGroup.items.length > 0) selectedItemGroups.push(itemGroup);
    return selectedItemGroups;
  }

  public searchDeals = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/deals`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchRelatedToFundDeals = (word: string, fundId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/related-to-fund/deals`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    if (fundId != null) {
      params.fundId = fundId;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
}
