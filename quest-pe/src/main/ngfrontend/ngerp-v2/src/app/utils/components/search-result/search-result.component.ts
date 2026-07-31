import { Component, OnInit } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { WindowService, WindowConfigService, Window, ConfirmationDialogService } from 'window-lib';
import { InvestorDetailsComponent } from '../../../investors/components/investor-details/investor-details.component';
import { LARGE } from 'utils-lib';

import { DealDetailsComponent } from '../../../pipeline/components/deal-details/deal-details.component';
import { FUND_DETAILS_CONFIG } from '../../../fund/fund.config';
import { FUND_RAISING_OPPORTUNITY_CONFIG } from '../../../fund-raising-opportunity/fund-raising-opportunity.config';
import { FundRaisingOverviewComponent } from '../../../fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { PipelineService } from '../../../pipeline/services/pipeline.service';
import { FundRaisingOpportunityService } from 'src/app/fund-raising-opportunity/services/fund-raising-opportunity.service';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../services/feature-toggle.service';
import { DealVisibility } from 'models-lib';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { TranslateService } from '@ngx-translate/core';
import { ContactDetailsComponent } from 'src/app/crm-contact/components/contact-details/contact-details.component';
import { SpvService } from 'src/app/portfolio/services/spv.service';
import { SpvDetailsComponent } from 'src/app/portfolio/components/spv/spv-details/spv-details.component';
import { SPV_DETAILS_CONFIG } from 'src/app/portfolio/portfolio.config';
import { CompanyService } from 'src/app/company/services/company.service';
import { CompanyDetailsComponent } from 'src/app/company/components/company-details/company-details/company-details.component';
import { COMPANY_DEAL_CONFIG } from 'src/app/pipeline/pipeline.config';
import { FundDetailsComponent } from '../../../fund/components/fund-details/fund-details.component';

@Component({
  selector: 'app-search-result',
  templateUrl: './search-result.component.html',
  styleUrls: ['./search-result.component.css'],
})
export class SearchResultComponent extends Window implements OnInit {
  initialSuggestions: any[] = [''];
  filteredContacts: any[] = [''];
  filteredInvestors: any[] = [''];
  filteredFunds: any[] = [''];
  filteredFundRaisings: any[] = [''];
  filteredDeals: any[] = [''];
  filteredOtherCompanies: any[] = [''];
  filteredSpv: any[] = [''];
  filteredCompanies: any[] = [''];
  results: any[] = [];

  checkedAll: boolean = true;
  checkedContacts: boolean;
  checkedInvestors: boolean;
  checkedFunds: boolean;
  checkedFundRaising: boolean;
  checkedDeals: boolean;
  checkedOthersCompany: boolean;
  checkedSpv: boolean;
  checkedCompany: boolean;

  selectedEntitiesCount: number = 0;
  searchResultCount: number = 0;
  maxEntities: number = 0;
  details: any;

  constructor(
    private searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private pipelineService: PipelineService,
    private featureToggleService: FeatureToggleService,
    private overviewService: DealCompanyOverviewService,
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
    private spvService: SpvService,
    private companyService: CompanyService,
  ) {
    super();
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  ngOnInit() {
    this.searchService.getGlobalSearchResults(this.data, false).subscribe((searchResult) => {
      this.results = searchResult;
      this.initialSuggestions = [];
      this.filteredContacts = [];
      this.filteredInvestors = [];
      this.filteredFunds = [];
      this.filteredFundRaisings = [];
      this.filteredDeals = [];
      this.filteredOtherCompanies = [];
      this.filteredSpv = [];
      this.filteredCompanies = [];

      this.initialSuggestions.push('');

      if (!isNil(searchResult.CONTACT) && searchResult.CONTACT.length != 0) {
        this.maxEntities++;
        this.searchResultCount += searchResult.CONTACT.length;
        this.filteredContacts = searchResult.CONTACT;
      } else this.filteredContacts = [];

      if (!isNil(searchResult.DEAL) && searchResult.DEAL.length != 0) {
        this.maxEntities++;
        this.searchResultCount += searchResult.DEAL.length;
        searchResult.DEAL.map((deal) => {
          deal.type = 'DEAL';
          this.filteredDeals.push(deal);
        });
      } else this.filteredDeals = [];

      if (!isNil(searchResult.INVESTOR) && searchResult.INVESTOR.length != 0) {
        this.maxEntities++;
        this.searchResultCount += searchResult.INVESTOR.length;
        this.filteredInvestors = searchResult.INVESTOR;
      } else this.filteredInvestors = [];

      if (!isNil(searchResult.FUND) && searchResult.FUND.length != 0) {
        this.maxEntities++;
        this.searchResultCount += searchResult.FUND.length;
        this.filteredFunds = searchResult.FUND;
      } else this.filteredFunds = [];

      if (!isNil(searchResult.FUNDRAISING) && searchResult.FUNDRAISING.length != 0) {
        this.maxEntities++;
        this.searchResultCount = this.searchResultCount + searchResult.FUNDRAISING.length;
        this.filteredFundRaisings = searchResult.FUNDRAISING;
      } else this.filteredFundRaisings = [];

      if (!isNil(searchResult.OTHER_COMPANY) && searchResult.OTHER_COMPANY.length != 0) {
        this.maxEntities++;
        this.searchResultCount += searchResult.OTHER_COMPANY.length;
        this.filteredOtherCompanies = searchResult.OTHER_COMPANY;
      } else this.filteredOtherCompanies = [];

      if (!isNil(searchResult.SPV) && searchResult.SPV.length != 0) {
        this.maxEntities++;
        this.searchResultCount += searchResult.SPV.length;
        this.filteredSpv = searchResult.SPV;
      } else this.filteredSpv = [];

      if (!isNil(searchResult.COMPANY) && searchResult.COMPANY.length != 0) {
        this.maxEntities++;
        this.searchResultCount += searchResult.COMPANY.length;
        this.filteredCompanies = searchResult.COMPANY;
      } else this.filteredCompanies = [];
    });
  }

  async showSearchItem(selectedItem) {
    let selectedComponentType = selectedItem.category ?? selectedItem.type;
    switch (selectedComponentType) {
      case 'OTHER': {
        /*  this.companyService.getCompany(selectedItem.id).subscribe(
          (company) => { */
        this.windowService.openWindowDeprecated(
          CompanyDetailsComponent,
          selectedItem,
          this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, selectedItem.name),
        );
        /* }); */
        break;
      }
      case 'INVESTOR': {
        this.windowService.openWindowDeprecated(
          InvestorDetailsComponent,
          selectedItem,
          this.windowConfigService.createConfig(LARGE, selectedItem.name),
        );
        break;
      }
      case 'DEAL': {
        let title: string = `${selectedItem.companyName}_${selectedItem.fundShortName}`;
        selectedItem.operation = 'profile';
        await this.overviewService
          .checkDealVisibility(selectedItem.id)
          .toPromise()
          .then((res) => {
            selectedItem.visibility = res.visibility;
          });
        if (selectedItem.visibility == DealVisibility.NONE) {
          this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_VIEW_DETAILS);
          return;
        }
        this.windowService.openWindowDeprecated(
          DealDetailsComponent,
          selectedItem,
          this.windowConfigService.createConfig(LARGE, title),
        );
        break;
      }
      case 'FUND': {
        this.windowService.openWindowDeprecated(
          FundDetailsComponent,
          { fund: selectedItem },
          this.windowConfigService.createConfig(FUND_DETAILS_CONFIG, selectedItem.name),
        );
        break;
      }
      case 'CONTACT': {
        this.pipelineService.getContactById(selectedItem.id).subscribe((crm) => {
          this.windowService.openWindowDeprecated(
            ContactDetailsComponent,
            crm,
            this.windowConfigService.createConfig(LARGE, `${crm.firstName} ${crm.lastName}`),
          );
        });
        break;
      }
      case 'FUNDRAISING': {
        this.fundRaisingOpportunityService.getFundRaisingById(selectedItem.id).subscribe((fr) => {
          fr.fundRaisingRelated = true;
          fr.fundRelated = true;
          fr.editMode = true;
          this.windowService.openWindowDeprecated(
            FundRaisingOverviewComponent,
            fr,
            this.windowConfigService.createConfig(FUND_RAISING_OPPORTUNITY_CONFIG, fr.fundName.name),
          );
        });
        break;
      }
      case 'SPV': {
        this.spvService.getSvpDetails(selectedItem.id).subscribe((spv) => {
          this.windowService.openWindowDeprecated(
            SpvDetailsComponent,
            spv,
            this.windowConfigService.createConfig(SPV_DETAILS_CONFIG, spv.shortName),
          );
        });
        break;
      }
      case 'COMPANY': {
        /* this.comp.getSvpDetails(selectedItem.id).subscribe(
          (spv) => {
            this.windowService.openWindowDeprecated(SpvDetailsComponent, spv,
              this.windowConfigService.createConfig(SPV_DETAILS_CONFIG, spv.shortName));
          }); */
        break;
      }

      default: {
        break;
      }
    }
  }

  selectAll(isChecked) {
    this.checkedContacts = false;
    this.checkedDeals = false;
    this.checkedFundRaising = false;
    this.checkedFunds = false;
    this.checkedInvestors = false;
    this.checkedOthersCompany = false;
    this.selectedEntitiesCount = 0;
  }

  onCheck(isChecked: boolean) {
    if (isChecked) {
      this.selectedEntitiesCount++;
      if (this.selectedEntitiesCount == this.maxEntities) {
        this.checkedAll = true;
        setTimeout(() => {
          this.selectAll(true);
        }, 100);
      } else {
        this.checkedAll = false;
      }
    } else {
      this.selectedEntitiesCount--;
      this.checkedAll = false;
    }
  }
}
