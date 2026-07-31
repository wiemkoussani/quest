import { ImportTemplateService } from '../services/import-template.service';
import { Injectable } from '@angular/core';

@Injectable()
export class ImportTemplateMap {
  public static TEMPLATE_MAP(service: ImportTemplateService, data?: any): Map<string, any> {
    return new Map([
      ['Contacts', service.exportTemplate('contacts')],
      ['Investors', service.exportTemplate('investors')],
      ['Deals', service.exportTemplate('deals')],
      ['Companies', service.exportTemplate('companies')],
      ['Funds', service.exportTemplate('funds')],
      ['PortfolioCashFlows', service.exportTemplate('fund-cashflows')],
      ['PortfolioValuations', service.exportTemplate('valuations')],
      ['PortfolioLoans', service.exportLoanTemplate(true)],
      ['InvestorLoans', service.exportLoanTemplate(false)],
      ['CapitalCallsAndDist', service.exportTemplate('capital-calls-and-dists')],
      ['Notice', service.exportNoticeTemplate(data)],
      ['CapTables', service.exportTemplate('shareholders')],
      ['DealsAndCompanies', service.exportDealAndCompanyTemplate()],
      ['FinancialClassic', service.exportFinancialTemplate('classic')],
      ['FinancialBanking', service.exportFinancialTemplate('banking')],
      ['FinancialInsurance', service.exportFinancialTemplate('insurance')],
      ['ImpactClassic', service.exportImpactTemplate('classic')],
      ['ImpactBanking', service.exportImpactTemplate('banking')],
      ['ImpactInsurance', service.exportImpactTemplate('insurance')],
    ]);
  }
}
