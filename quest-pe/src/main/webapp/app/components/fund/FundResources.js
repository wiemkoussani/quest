app.factory('FundResources', ['$resource', 'ROOT', function($resource,ROOT){
	return {
		/**Fund resource **/
		fund : $resource(ROOT+'rest/erp/funds/:criteria'),
		allFunds : $resource(ROOT+'rest/erp/funds',{page:"@page"},{date:"@date"}),
		portfolioByFund : $resource(ROOT+'rest/erp/funds/portfolio/fund/:id',{date:"@date"},{fcy:"@fcy"}),
		portfolio : $resource(ROOT+'rest/erp/funds/portfolio',{page:"@page"},{date:"@date"},{fcy:"@fcy"}),
		filteredPortfolio : $resource(ROOT+'rest/erp/funds/filteredDealPortfolios',{page:"@page"},{date:"@date"},{fcy:"@fcy"}),
		exportFilteredPortfolios : $resource(ROOT+'rest/erp/funds/exportFilteredPortfolio',{filter:"@filter"}),
		exportAllPortfolios : $resource(ROOT+'rest/erp/funds/exportAllPortfolios',{dateAndFcyAndFilter:"@dateAndFcyAndFilter"}),
		
		/**CapitalCallAndDist resource **/
		capitalCallAndDist : $resource(ROOT+'rest/erp/capitalCallAndDists/:criteria/:id'),
		deleteCapitalCallAndDist : $resource(ROOT+'rest/erp/capitalCallAndDists/remove/:capitalCallAndDistId'),
		filteredCapitalCallAndDist: $resource(ROOT+'rest/erp/capitalCallAndDists/filtredCapitalCallAndDists'),
		exportAllCapitalCallAndDists : $resource(ROOT+'rest/erp/capitalCallAndDists/exportAllCapitalCallAndDists'),
		exportFilteredCapitalCallAndDists : $resource(ROOT+'rest/erp/capitalCallAndDists/exportFilteredCapitalCallAndDists'),
		
		/**Fund Contacts resource **/
		fundContacts : $resource(ROOT+'rest/erp/fundContacts/:criteria/:id',{page:"@page"}),
		
		/**Fund Cashflow resource **/
		fundCashflow : $resource(ROOT+'rest/erp/fundCashflows/:criteria/:id'),
		fundAndCompany : $resource(ROOT+'rest/erp/fundCashflows/validation/fund/:fundId/company/:companyId'),
		fundCashflowFiltered : $resource(ROOT+'rest/erp/fundCashflows/filteredFundCashflow',{page:"@page"}),
		deleteFundCashflow : $resource(ROOT+'rest/erp/fundCashflows/remove/:fundCashflowId'),
		exportAllFundCashflow : $resource(ROOT+'rest/erp/fundCashflows/exportAllCashflows'),
		exportFilteredFundCashflow : $resource(ROOT+'rest/erp/fundCashflows/exportFilteredCashflows'),
		
		/**Fund Shareholding resource **/
		fundShareholding : $resource(ROOT+'rest/erp/fundShareholding/:criteria/:id'),
		fundShareholdingByDate : $resource(ROOT+'rest/erp/fundShareholding/fundId/:id',{date:"@date"},{page:"@page"}),
		deleteFundShareholding : $resource(ROOT+'rest/erp/fundShareholding/remove/:fundShareholdingId'),
		
		/**Fund Raising resource **/
		fundRaising : $resource(ROOT+'rest/erp/fundRaisings/:criteria/:id',{page:"@page"}),
		event : $resource(ROOT+'rest/erp/fundRaisings/events',{page:"@page"}),
		deleteEvent : $resource(ROOT+'rest/erp/fundRaisings/removeEvent/:eventId'),
		calendar : $resource(ROOT+'rest/erp/fundRaisings/events/calendar',{startDate:"@startDate"},{endDate:"@endDate"}),
		fundRaisingFiltered : $resource(ROOT+'rest/erp/fundRaisings/filteredFundRaisings',{page:"@page"}),
		fundRaisingActivityFiltered : $resource(ROOT+'rest/erp/fundRaisings/filteredFundRaisingActivity'),
		exportAllFundRaising : $resource(ROOT+'rest/erp/fundRaisings/exportAllFundRaising'),
		exportFilteredFundRaising : $resource(ROOT+'rest/erp/fundRaisings/exportFilteredFundRaising'),
		
		/**Fund Raising Activities resource **/
		fundRaisingActivity : $resource(ROOT+'rest/erp/fundRaisingActivities/:criteria/:id'),
		deleteActivity : $resource(ROOT+'rest/erp/activities/remove/:activityId'),
		filteredFundRaisingActivity : $resource(ROOT+'rest/erp/activities/filteredFundRaisingActivities'),
		
		/**Fund Valuation resource **/
		fundValuation : $resource(ROOT+'rest/erp/valuation/evaluateFund/:fundId'),
		fundValuationHistory : $resource(ROOT+'rest/erp/valuation/valuationHistory/:fundId'),
		valuationHistoryByFund : $resource(ROOT+'rest/erp/valuation/:fundId'),
		valuationHistory : $resource(ROOT+'rest/erp/valuation'),
		
		/**Other company resources **/
		otherCompany : $resource(ROOT+'rest/erp/otherCompanies/:id') ,
		otherCompanyParameters :  $resource(ROOT+'rest/erp/otherCompanies/parameters/'),
		
		/**	Activity resources **/
		activity : $resource(ROOT+'rest/erp/activities/:criteria/:id'), 
		activityParameters  : $resource(ROOT+'rest/erp/activities/parameters'), 
		activityType  : $resource(ROOT+'rest/erp/activities/activityType'), 
		
		/**	Contact resources 	**/
		contact : $resource(ROOT+'rest/erp/contacts/:id'), 
		contactOperation : $resource(ROOT+'rest/erp/contacts/:criteria/:id'), 
		contactParameters : $resource(ROOT+'rest/erp/contacts/parameters'), 
		contactRelationParameters   : $resource(ROOT+'rest/erp/contacts/relations/parameters'), 
		mailValidation   : $resource(ROOT+'rest/erp/contacts/testMailValidation'), 
		contactFilteredParameters : $resource(ROOT+'rest/erp/contacts/filteredContacts' ),
		verifieExistence : $resource(ROOT+'rest/erp/funds/verifieExistence/:fundId'),
		deleteFund : $resource(ROOT+'rest/erp/funds/remove/:fundId'),
		
		/**	Africinvest resource	**/
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsTagsFunds',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompaniesContactsFunds : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompaniesContactsFunds',{word:"@word"}),
		africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/investorsFundsCompaniesOtherCompaniesContactsUsers',{word:"@word"}),
		africinvestEntityFunds : $resource(ROOT+'rest/erp/africinvestEntity/funds',{word:"@word"}),
		africinvestEntityCompanies : $resource(ROOT+'rest/erp/africinvestEntity/companies',{word:"@word"}),
		africinvestEntityInPortfolioCompanies : $resource(ROOT+'rest/erp/africinvestEntity/inPortfolioCompanies',{word:"@word"}),
		africinvestEntityInvestors : $resource(ROOT+'rest/erp/africinvestEntity/investors',{word:"@word"}),
		africinvestEntityUsers : $resource(ROOT+'rest/erp/africinvestEntity/users',{word:"@word"}),
		afEntityContacts : $resource(ROOT+'rest/erp/africinvestEntity/foundContacts',{word:"@word"}),
		afEntityFoundUsers : $resource(ROOT+'rest/erp/africinvestEntity/foundUsers',{word:"@word"}),
		afEntityInvestors : $resource(ROOT+'rest/erp/africinvestEntity/foundInvestors',{word:"@word"}),
		africinvestEntityInvestorsCompaniesOtherCompanies : $resource(ROOT+'rest/erp/africinvestEntity/investorsCompaniesOtherCompanies',{word:"@word"}),
		africinvestEntityContactsUsers : $resource(ROOT+'rest/erp/africinvestEntity/contactsUsers',{word:"@word"}),
		africinvestEntityOtherCompaniesContacts : $resource(ROOT+'rest/erp/africinvestEntity/otherCompaniesContacts',{word:"@word"}),

		/** research **/
		filterParameter : $resource(ROOT+'rest/erp/deals/filterParameters'),
		filterFundRaisingParameter : $resource(ROOT+'rest/erp/fundRaisings/filterParameters'),
		filterInvestmentCashflowTypeParameter : $resource(ROOT+'rest/erp/fundCashflows/filterParameters'),


	}
}])