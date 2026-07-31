app.factory('InvestorPortalResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		/***	portfolio resources	***/
		allPortfolios :  $resource(ROOT+'rest/erp/deals/investorPortfolios',{page:"@page"},{date:"@date"},{fcy:"@fcy"}),
		dealDetails : $resource(ROOT+'rest/erp/deals/dealDetails',{id:"@id"}),
		dealById : $resource(ROOT+'rest/erp/deals/dealById/:id'),
		companyDetails :  $resource(ROOT+'rest/erp/dealCompany/companies/:dealId'),
		//shareholders list
		companyShareholder : $resource(ROOT+'rest/erp/companyShareholding/:id/shareholder'),
		//Governance && committee Member
		companyGovernance: $resource(ROOT+'rest/erp/dealCompany/:id/committeeMember'),
		//Affiliate
		companyAffiliate : $resource(ROOT+'rest/erp/dealCompany/:id/affiliate'),
		//Co-investor
		companyCoInvestor : $resource(ROOT+'rest/erp/dealCompany/:dealId/coInvestor'),
		//investments and cashflows
		dealCashflows : $resource(ROOT+'rest/erp/deals/fund/:fundId/company/:companyId'),
		//financials
		companyFinancial :  $resource(ROOT+'rest/erp/dealCompany/:id/:criteria'),
		//Fich esg
		ficheESG : $resource(ROOT+'rest/erp/dealCompany/:id/:criteria'),
		//Action plan
		companyESGActionPlan : $resource(ROOT+'rest/erp/dealCompany/:dealId/esgActionPlan'), 
		//Impacts
		companyImpact :  $resource(ROOT+'rest/erp/dealCompany/:id/:criteria'),
		//Fund resource
		fundsByInvestor: $resource(ROOT+'rest/erp/funds/investorFund',{page:"@page"},{date:"@date"}),
		//deal by fund
		portfolioByFund : $resource(ROOT+'rest/erp/funds/portfolio/fund/:id',{date:"@date"},{fcy:"@fcy"}),
		fund : $resource(ROOT+'rest/erp/funds/:criteria'),
		//fund contacts
		fundContacts : $resource(ROOT+'rest/erp/fundContacts/:criteria/:id'),
		//capital call and dists
		capitalCallAndDist : $resource(ROOT+'rest/erp/capitalCallAndDists/:criteria/:id'),
		//fund shareholding
		fundShareholding : $resource(ROOT+'rest/erp/fundShareholding/:criteria/:id'),
		fundShareholdingByDate : $resource(ROOT+'rest/erp/fundShareholding/fundId/:id',{date:"@date"}),
		//valuation by fund
		valuationHistoryByFund : $resource(ROOT+'rest/erp/valuation/:fundId'),
		valuationHistory : $resource(ROOT+'rest/erp/valuation'),
		//fund cashflow
		fundCashflow : $resource(ROOT+'rest/erp/fundCashflows/:criteria/:id'),
		fundAndCompany : $resource(ROOT+'rest/erp/fundCashflows/validation/fund/:fundId/company/:companyId'),
		//fund portfolio
		portfolioByFund : $resource(ROOT+'rest/erp/funds/portfolio/fund/:id',{date:"@date"},{fcy:"@fcy"}),
		portfolio : $resource(ROOT+'rest/erp/funds/portfolio',{page:"@page"},{date:"@date"},{fcy:"@fcy"}),
		//valuation by investor
		valuationHistoryByInvestor : $resource(ROOT+'rest/erp/valuation/valuationByInvestor',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		//fundCashflow by investor
		fundCashflowByInvestor : $resource(ROOT+'rest/erp/fundCashflows/cashflowByInvestor',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		//financials by investor
		financialByInvestor : $resource(ROOT+'rest/erp/financials/financialByInvestor',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		//impact data by investor
		impactDataByInvestor : $resource(ROOT+'rest/erp/impacts/impactByInvestor',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		//financial by company
		financialByCompany : $resource(ROOT+'rest/erp/financials/financialsByCompany/:id',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		//impact data by company
		impactByCompany : $resource(ROOT+'rest/erp/impacts/impactsByCompany/:companyId',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		
		
				
	}
}])