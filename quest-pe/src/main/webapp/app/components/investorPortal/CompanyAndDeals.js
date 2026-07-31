app.factory('CompanyAndDeals',['InvestorPortalResources',function(InvestorPortalResources){
	function CompanyAndDeals(companyAndDealsData){
		if(companyAndDealsData){
			this.setData(companyAndDealsData);
		}
	};
	CompanyAndDeals.prototype = {
			getDealById : function(id){
	            return InvestorPortalResources.dealById.get({id:id}).$promise ;
	        }, 
			//shareholders
            getCompanyShareholders : function(id){
            	return InvestorPortalResources.companyShareholder.query({id:id}).$promise ;
            },
            //Affiliate
            getAffiliatesList: function (dealId){
				return InvestorPortalResources.companyAffiliate.query({id : dealId}).$promise;
			},
			//Governance
			getGovernanceMembersList : function (dealId){
				return InvestorPortalResources.companyGovernance.get({id:dealId}).$promise;
			},
			//coInvestors
			getCoInvestorList : function(dealId){
				return InvestorPortalResources.companyCoInvestor.query({dealId:dealId}).$promise ; 
			},
			//investments and cashflows
			getDealInvestementsAndCashflows : function(fId,cId){
            	return InvestorPortalResources.dealCashflows.query({fundId : fId, companyId : cId}).$promise ;
            },
            //financials
            getDealCompanyFinancials : function(dealId){
				return InvestorPortalResources.companyFinancial.query({criteria : 'financials',id : dealId}).$promise; 
			},
			//fiche ESG
			getFicheESG : function(dealId){
				return InvestorPortalResources.ficheESG.get({id : dealId, criteria : 'ficheESG'}).$promise;
			},
			getFicheESGParam : function(dealId){
				return InvestorPortalResources.ficheESG.get({id : dealId, criteria : "ficheParameters"}).$promise;
			},
			//Action plan
			getESGActionPlanList : function(dealId){
				return InvestorPortalResources.companyESGActionPlan.query({dealId:dealId}).$promise;
			},
			//Impacts
			getDealCompanyImpacts : function(dealId){
				return InvestorPortalResources.companyImpact.query({criteria : 'impacts',id : dealId}).$promise; 
			},
			
			//financials by investor
			getFinancialByInvestor : function(page,itemPerPage){
				return InvestorPortalResources.financialByInvestor.get({page : page,itemPerPage :itemPerPage}).$promise; 
			},
			
			//impact data by investor
			getImpactDataByInvestor : function(page,itemPerPage){
				return InvestorPortalResources.impactDataByInvestor.get({page : page,itemPerPage :itemPerPage}).$promise; 
			},
			//financial by company
			getFinancialsByCompany : function(companyId,page,itemPerPage){
				return InvestorPortalResources.financialByCompany.get({id : companyId, page : page, itemPerPage :itemPerPage}).$promise; 
			},
			//impacts by company
			getImpactsByCompany : function(companyId,page,itemPerPage){
				return InvestorPortalResources.impactByCompany.get({companyId : companyId,page : page,itemPerPage :itemPerPage}).$promise; 
			},
			
	}
	return CompanyAndDeals;
}])