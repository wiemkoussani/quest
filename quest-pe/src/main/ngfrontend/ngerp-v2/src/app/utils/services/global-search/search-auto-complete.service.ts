import { Injectable } from '@angular/core';
import { CompanyDetailsComponent } from '../../../company/components/company-details/company-details/company-details.component';
import { COMPANY_DEAL_CONFIG } from '../../../pipeline/pipeline.config';
import { InvestorDetailsComponent } from '../../../investors/components/investor-details/investor-details.component';
import { LARGE } from 'utils-lib';

import { DealVisibility } from 'models-lib';
import { DealDetailsComponent } from '../../../pipeline/components/deal-details/deal-details.component';
import { FundDetailsComponent } from '../../../fund/components/fund-details/fund-details.component';
import { FUND_DETAILS_CONFIG } from '../../../fund/fund.config';
import { FUND_RAISING_OPPORTUNITY_CONFIG } from '../../../fund-raising-opportunity/fund-raising-opportunity.config';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  INTRO_CONFIG_PORTFOLIO,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { FundRaisingOverviewComponent } from '../../../fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { SPV_DETAILS_CONFIG } from '../../../portfolio/portfolio.config';
import { SpvDetailsComponent } from '../../../portfolio/components/spv/spv-details/spv-details.component';
import { ContactDetailsComponent } from '../../../crm-contact/components/contact-details/contact-details.component';
import { FundRaisingOpportunityService } from '../../../fund-raising-opportunity/services/fund-raising-opportunity.service';
import { PipelineService } from '../../../pipeline/services/pipeline.service';
import { DealCompanyOverviewService } from '../../../pipeline/services/deal-company-overview.service';
import { SpvService } from '../../../portfolio/services/spv.service';
import { CompanyService } from '../../../company/services/company.service';
import { INVESTOR_DETAILS_CONFIG } from 'src/app/investors/investors.config';

@Injectable({
  providedIn: 'root',
})
export class SearchAutoCompleteService {
  constructor(
    private windowService: WindowService,
    private fundRaisingOpportunityService: FundRaisingOpportunityService,
    private pipelineService: PipelineService,
    private windowConfigService: WindowConfigService,
    private overviewService: DealCompanyOverviewService,
    private confirmationDialogService: ConfirmationDialogService,
    private spvService: SpvService,
    private companyService: CompanyService,
  ) {}

  async openWindow(selectedItem) {
    let selectedComponent = selectedItem.type ?? selectedItem.category;
    switch (selectedComponent) {
      case 'COMPANY': {
        this.companyService.getCompany(selectedItem.id).subscribe((company) => {
          this.windowService.openWindowDeprecated(
            CompanyDetailsComponent,
            company,
            this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, company.shortName),
          );
        });
        break;
      }
      case 'INVESTOR': {
        if (selectedItem.subType == 'VEHICLE') {
          let windowConf = { ...INVESTOR_DETAILS_CONFIG };
          windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.editInvestor;
          this.windowService.openWindowDeprecated(
            InvestorDetailsComponent,
            { isInvestorVehicle: true, investorVehicle: selectedItem, ...selectedItem },
            this.windowConfigService.createConfig(windowConf, selectedItem.name),
          );
        } else {
          this.windowService.openWindowDeprecated(
            InvestorDetailsComponent,
            selectedItem,
            this.windowConfigService.createConfig(LARGE, selectedItem.name),
          );
        }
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
          this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to view details');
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
      case 'FUNDRAISING': {
        let windowConf = { ...FUND_RAISING_OPPORTUNITY_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.addFROpportunity;
        this.fundRaisingOpportunityService.getFundRaisingById(selectedItem.id).subscribe((fr) => {
          fr.fundRaisingRelated = true;
          fr.fundRelated = true;
          fr.editMode = true;
          this.windowService.openWindowDeprecated(
            FundRaisingOverviewComponent,
            fr,
            this.windowConfigService.createConfig(windowConf, fr.fundName.name),
          );
        });
        break;
      }
      case 'SPV': {
        let windowConf = { ...SPV_DETAILS_CONFIG };
        windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.editSPV;
        this.spvService.getSvpDetails(selectedItem.id).subscribe((spv) => {
          this.windowService.openWindowDeprecated(
            SpvDetailsComponent,
            spv,
            this.windowConfigService.createConfig(windowConf, spv.shortName),
          );
        });
        break;
      }
      case 'CONTACT': {
        this.pipelineService.getContactById(selectedItem.id).subscribe((crm) => {
          this.windowService.openWindowDeprecated(
            ContactDetailsComponent,
            crm,
            this.windowConfigService.createConfig(LARGE, `${crm?.firstName} ${crm?.lastName}`),
          );
        });
        break;
      }
    }
  }
}
