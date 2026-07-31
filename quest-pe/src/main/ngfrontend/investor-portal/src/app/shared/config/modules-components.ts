export class ModulesComponentsMap {
  public static get MODULESCOMPONENTSMAP(): any {
    return {
      ComparatorModule: ['ComparatorComponent', 'ConfigurationListComponent'],
      CoreModule: ['LoginComponent', 'ProfileComponent', 'ActiveInvestorComponent', 'ActiveInvestorSelectionComponent'],
      DashboardModule: ['DashboardWindowComponent'],
      DocumentsModule: ['DocumentWindowComponent'],
      FinancialComparatorModule: ['FinancialComparatorComponent'],
      FundModule: [
        'FundWindowComponent',
        'CapitalcallsComponent',
        'CashflowsComponent',
        'FundOverviewComponent',
        'FundPortfolioComponent',
        'FundProfileComponent',
        'ShareholdingComponent',
        'FundListComponent',
      ],
      ImpactDataComparatorModule: ['ImpactDataComparatorComponent'],
      PortfolioModule: [
        'PortfolioCompanyWindowComponent',
        'DealComponent',
        'CompanyComponent',
        'EsgComponent',
        'InvestmentCashflowsComponent',
        'OverviewComponent',
        'CompanyListComponent',
        'MetricComponent',
        'CompanyMetricsComponent',
        'ExcelLikeMetricsEditOnlyComponent',
      ],
      SharedModule: [
        'CustomTreeComponent',
        'DropdownTreeComponent',
        'MailComponent',
        'PhoneComponent',
        'TextEditorComponent',
        'MultipleValuesGridColumnComponent',
      ],
      RealTimeChatModule: [
        'AddMemberComponent',
        'ConversationComponent',
        'GroupDetailsComponent',
        'MessageDocumentsComponent',
        'MessagesComponent',
        'NewConversationComponent',
      ],
    };
  }
}
