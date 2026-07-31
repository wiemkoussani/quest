app.factory('PortfolioResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		/***	portfolio resources	***/
		portfolio :  $resource(ROOT+'rest/erp/portfolios/:criteria',{page:"@page"}, {
		    save: {
		        method: 'POST',
		        isArray: true
		    }}) ,
		portfolioFund : $resource(ROOT+'rest/erp/funds/portfolio',{page:"@page"},{date:"@date"},{fcy:"@fcy"}),
		fundAndCompanyValidation : $resource(ROOT+'rest/erp/portfolios/validation/fund/:fundId/company/:companyId'),
		financialComparator : $resource(ROOT+'rest/erp/portfolios/:criteria/:comparatorId'),
		//Alert
		companyAlertParameters : $resource(ROOT+'rest/erp/parameters/alert'),
		companyAlert : $resource(ROOT+'rest/erp/dealCompany/:dealId/alert'),
		portfolioAlert : $resource(ROOT+'rest/erp/portfolios/alert'),
		deleteAlert : $resource(ROOT+'rest/erp/portfolios/removeAlert/:alertId'),
		//Esg action plan
		companyESGActionPlanParameters : $resource(ROOT+'rest/erp/parameters/esgActionPlan'), 
		portfolioESGActionPlan :  $resource(ROOT+'rest/erp/portfolios/actionPlan'),
		companyESGActionPlan : $resource(ROOT+'rest/erp/dealCompany/:dealId/esgActionPlan'), 
		deleteActionPlan : $resource(ROOT+'rest/erp/portfolios/removeActionPlan/:actionPlanId'),
		exportAllActionPlan : $resource(ROOT+'rest/erp/portfolios/exportAllActionPlans'),
		filteredActionPlan : $resource(ROOT+'rest/erp/portfolios/filteredActionPlan'),
		actionPlanParameters : $resource(ROOT+'rest/erp/portfolios/actionPlanParameters'),
		//Receivable
		companyReceivableParameters : $resource(ROOT+'rest/erp/parameters/receivable'),
		companyReceivable : $resource(ROOT+'rest/erp/dealCompany/:dealId/receivable'),
		portfolioReceivable : $resource(ROOT+'rest/erp/portfolios/receivable'),
		deleteReceivable : $resource(ROOT+'rest/erp/portfolios/removeReceivable/:receivableId'),
		/***	AfricinvestEntity	***/
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsUsers',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsTagsFunds',{word:"@word"}),
		africinvestEntityInvestorsContacts : $resource(ROOT+'rest/erp/africinvestEntity/investorsContacts',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompanies : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompanies',{word:"@word"}),
		africinvestEntityInPortfolioCompanies : $resource(ROOT+'rest/erp/africinvestEntity/inPortfolioCompanies',{word:"@word"}),
		africinvestEntityCompaniesOtherCompaniesContacts : $resource(ROOT+'rest/erp/africinvestEntity/companiesOtherCompaniesContacts',{word:"@word"}),
		africinvestEntityCompanies : $resource(ROOT+'rest/erp/africinvestEntity/companies',{word:"@word"}),
		africinvestEntityFunds : $resource(ROOT+'rest/erp/africinvestEntity/funds',{word:"@word"}),
		africinvestEntityContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/contactsUsers',{word:"@word"}),
		africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsFundsCompaniesOtherCompaniesContactsUsers',{word:"@word"}),

		/***	contact		***/
		contactParameters : $resource(ROOT+'rest/erp/contacts/parameters'), 
		mailValidation   : $resource(ROOT+'rest/erp/contacts/testMailValidation'), 
		contact : $resource(ROOT+'rest/erp/contacts/:id'), 
		/**** Impact ***/
		deleteImpact : $resource(ROOT+'rest/erp/impacts/removeImpact/:impactId'),
		/*** Imppact  ***/
		impact : $resource(ROOT+'rest/erp/impacts/:id') ,
		//impact classic
		impactClassic : $resource(ROOT+'rest/erp/impacts/impactClassic/:id') ,
		// impact banking 
		impactBanking : $resource(ROOT+'rest/erp/impacts/impactBanking/:id') ,
		// impact insurance 
		impactInsurance : $resource(ROOT+'rest/erp/impacts/impactInsurance/:id') ,
		
		impactIndicators : $resource(ROOT+'rest/erp/impacts/companyIndicators/:dealId') ,
		impactFilterParmeters : $resource(ROOT+'rest/erp/impacts/impactsParameter'),
		impactFiltered : $resource(ROOT+'rest/erp/impacts/filtredImpacts'),
		alertFilterParameters : $resource(ROOT+'rest/erp/alert/alertFilterParameters'),
		filteredAlerts : $resource(ROOT+'rest/erp/alert/filtredAlerts'),
		filteredReceivables : $resource(ROOT+'rest/erp/receivable/filtredReceivables'),
		receivableFilterParameters : $resource(ROOT+'rest/erp/receivable/receivableFilterParameters'),
		
		//Shareholder
		companyShareholder : $resource(ROOT+'rest/erp/companyShareholding/:id/shareholder'),
		companyShareholderParameters :$resource(ROOT+'rest/erp/parameters/shareholder'),
		shareholding :  $resource(ROOT+'rest/erp/dealCompany/companyShareholding/:shareholdingId'),
		deleteShareholding : $resource(ROOT+'rest/erp/companyShareholding/removeShareholding/:shareholdingId'),
		
		
		//SPV
		spv: $resource(ROOT+'rest/erp/spv/:criteria'),
		allSPV : $resource(ROOT+'rest/erp/spv',{page:"@page"}),
		spvParameters : $resource(ROOT+'rest/erp/spv/parameters'),
		spvDetails : $resource(ROOT+'rest/erp/spv/spvDetails',{id:"@id"}),
		deleteSpv : $resource(ROOT+'rest/erp/spv/removeSpv/:spvId'),
		verifieSpvDealExistence : $resource(ROOT+'rest/erp/spv/verifieSpvDealExistence/:spvId'),
		
		//ShareholderSPV
		spvShareholder : $resource(ROOT+'rest/erp/spv/:id/shareholder'),
		deleteShareholding : $resource(ROOT+'rest/erp/spv/removeShareholding/:shareholdingId'),
		
		//ShareholdingSPVStats
		spvShareholdingStats : $resource(ROOT+'rest/erp/spv/:id/shareholdingStats'),
		
		//BankAccountSPV
		spvBankAccounts : $resource(ROOT+'rest/erp/spv/:id/bankAccount'),
		spvBankAccount : $resource(ROOT+'rest/erp/spv/bankAccount'),
		deleteBankAccount : $resource(ROOT+'rest/erp/spv/removeBankAccount/:bankAccountId'),
		
		//FinancialSPV
		 spvFinancial : $resource(ROOT+'rest/erp/spv/:id/financial'),
		 spvFinancialById : $resource(ROOT+'rest/erp/spv/financial/:id'),
		 deleteFinancial : $resource(ROOT+'rest/erp/spv/removeFinancial/:financialId'),
		 
		 //kyc document
		 deleteDocument : $resource(ROOT+'rest/erp/spv/removeDocument/:documentId'),
		
		 //search
		filterParameter : $resource(ROOT+'rest/erp/deals/filterParameters'),
		filteredPortfolio : $resource(ROOT+'rest/erp/funds/filteredDealPortfolios',{page:"@page"},{date:"@date"},{fcy:"@fcy"}),
		exportFilteredPortfolios : $resource(ROOT+'rest/erp/funds/exportFilteredPortfolio',{filter:"@filter"}),
		exportAllPortfolios : $resource(ROOT+'rest/erp/funds/exportAllPortfolios',{dateAndFcyAndFilter:"@dateAndFcyAndFilter"}),

	}
}])