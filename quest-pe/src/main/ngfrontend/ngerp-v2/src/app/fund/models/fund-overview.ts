import { FundRaisingOverviewComponent } from '../../fund-raising-opportunity/components/fund-raising-overview/fund-raising-overview.component';
import { CashflowsListComponent } from '../../investment-cashflows/components/cashflows-list/cashflows-list.component';
import { ValuationsListComponent } from '../../valuation/components/valuations-list/valuations-list.component';
import { PortfolioListComponent } from '../../portfolio-company/components/portfolio-list/portfolio-list.component';
import { CapitalCallsDistributionsComponent } from '../../capital-calls-distributions/components/capital-calls-distributions/capital-calls-distributions.component';
import { FundShareholderListComponent } from '../../fund-shareholder/components/fund-shareholder-list/fund-shareholder-list.component';
import { ContactsListComponent } from '../../contacts/components/contacts-list/contacts-list.component';
import { FundProfileComponent } from '../components/fund-profile/fund-profile.component';
import { FundRaisingListComponent } from '../../fund-raising-opportunity/components/fund-raising-list/fund-raising-list.component';
import { DocumentsListComponent } from '../../documents/components/documents-list/documents-list.component';
import { NoticesListComponent } from 'src/app/notices/components/notices-list/notices-list.component';
import { GlobalNoticeDrawdownComponent } from 'src/app/notices/components/global-notice-drawdown/global-notice-drawdown.component';
import { InvestorCashflowScheduleComponent } from 'src/app/investor-cashflow-schedule/components/investor-cashflow-schedule/investor-cashflow-schedule.component';
import { FundActivitiesComponent } from 'src/app/crm-activity/components/fund-activities/fund-activities.component';

export class FundOverview {
  fundRaisingComponent: FundRaisingOverviewComponent;
  cashflowsComponent: CashflowsListComponent;
  valuationComponent: ValuationsListComponent;
  portfolioComponent: PortfolioListComponent;
  capitalCallsDistComponent: CapitalCallsDistributionsComponent;
  shareholdingComponent: FundShareholderListComponent;
  contactComponent: ContactsListComponent;
  fundProfileComponent: FundProfileComponent;
  fundRaisingOpportunitiesComponent: FundRaisingListComponent;
  documentsInputComponent: DocumentsListComponent;
  fundActivitiesComponent: FundActivitiesComponent;
  noticesComponent: NoticesListComponent;
  globalNoticesComponent: GlobalNoticeDrawdownComponent;
  investorCfScheduleComponent: InvestorCashflowScheduleComponent;

  constructor() {}
}
