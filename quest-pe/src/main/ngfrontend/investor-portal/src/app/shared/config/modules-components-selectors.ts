// Deprecated
export class ModulesComponentsSelectorsMap {
  public static get MODULESCOMPONENTSSELECTORSMAP(): any {
    return {
      ComparatorModule: ['app-comparator', 'app-configuration-list'],
      CoreModule: ['login-page', 'app-profile', 'app-active-investor', 'app-active-investor-selection'],
      DashboardModule: ['dashboard-window'],
      DocumentsModule: ['app-document-window'],
      FinancialComparatorModule: ['app-financial-comparator'],
      FundModule: [
        'app-fund-window',
        'app-capitalcalls',
        'app-cashflows',
        'app-fundoverview',
        'app-fundportfolio',
        'app-fundprofile',
        'app-shareholding',
        'fund-list',
      ],
      ImpactDataComparatorModule: ['app-impact-data-comparator'],
      PortfolioModule: [
        'app-portfolio-company-window',
        'app-deal',
        'app-company',
        'app-esg',
        'app-investment-cashflows',
        'app-overview',
        'app-company-list',
        'app-metric',
        'app-company-metrics',
        'app-excel-like-metrics-edit-only',
      ],
      SharedModule: [
        'app-custom-tree',
        'app-dropdown-tree',
        'app-mail',
        'app-phone',
        'app-text-editor',
        'app-multiple-values-grid-column',
      ],
      RealTimeChatModule: [
        'app-add-member',
        'app-conversation',
        'app-group-details',
        'app-message-documents',
        'app-messages',
        'app-new-conversation',
      ],
    };
  }
}
