app.factory('CompaniesPortalResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		//all portfolios
		allPortfolios :  $resource(ROOT+'rest/erp/deals/companyPortfolios',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		dealsGrid :  $resource(ROOT+'rest/erp/deals',{page:"@page"}) ,
		dealParameters : $resource(ROOT+'rest/erp/deals/parameters'),
		//financial by company
		financialByCompany : $resource(ROOT+'rest/erp/financials/financialsByCompany/:dealId',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		//impact data by company
		impactByCompany : $resource(ROOT+'rest/erp/impacts/impactsByCompany/:dealId',{page:"@page"},{itemPerPage:"@itemPerPage"}),
		//Financial And Impact save
		companyFinancial :  $resource(ROOT+'rest/erp/dealCompany/:id/:criteria'),
		companyImpact :  $resource(ROOT+'rest/erp/dealCompany/:id/:criteria'),
		financialAndImpactParameters :  $resource(ROOT+'rest/erp/dealCompany/financialAndImpact/parameters'),
		/** financial resources **/
		financial : $resource(ROOT+'rest/erp/financials/:id'),
		//financial banking
		financialBanking : $resource(ROOT+'rest/erp/financials/financialBanking/:id'),
		//financialInsurance
		financialInsurance : $resource(ROOT+'rest/erp/financials/financialInsurance/:id'),
		//financial Classic
		financialClassic : $resource(ROOT+'rest/erp/financials/financialClassic/:id'),
		/*** Impact  resources ***/
		impact : $resource(ROOT+'rest/erp/impacts/:id'),
		//impact classic
		impactClassic : $resource(ROOT+'rest/erp/impacts/impactClassic/:id'),
		// impact banking 
		impactBanking : $resource(ROOT+'rest/erp/impacts/impactBanking/:id'),
		// impact insurance 
		impactInsurance : $resource(ROOT+'rest/erp/impacts/impactInsurance/:id'),
		dealCompanyName: $resource(ROOT+'rest/erp/deals/:id/companyName'),
	
	}
}])