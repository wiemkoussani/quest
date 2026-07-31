app.factory('Companies',['CompaniesPortalResources',function(CompaniesPortalResources){
	function Companies(companyData){
		if(companyData){
			this.setData(companyData);
		}
	};
	Companies.prototype = {
			//all portfolios
			getAllPortfolios : function(page,itemPerPage){
            	return CompaniesPortalResources.allPortfolios.get({page : page,itemPerPage :itemPerPage}).$promise;
            },
			//financial by company
			getFinancialsByCompany : function(dealId,page,itemPerPage){
				return CompaniesPortalResources.financialByCompany.get({dealId: dealId, page : page,itemPerPage :itemPerPage}).$promise; 
			},
			//impacts by company
			getImpactsByCompany : function(dealId,page,itemPerPage){
				return CompaniesPortalResources.impactByCompany.get({dealId : dealId,page : page,itemPerPage :itemPerPage}).$promise; 
			},
			//save
			saveFinancialClassic : function(dealId,financial){
				return CompaniesPortalResources.companyFinancial.save({id : dealId,criteria : 'financialClassics'},financial).$promise; 
			},
			saveFinancialInsurance : function(dealId,financial){
				return CompaniesPortalResources.companyFinancial.save({id : dealId,criteria : 'financialInsurances'},financial).$promise; 
			},
			saveFinancialBanking : function(dealId,financial){
				return CompaniesPortalResources.companyFinancial.save({id : dealId,criteria : 'financialBankings'},financial).$promise; 
			},
			saveImpactBanking : function(impact){
				return CompaniesPortalResources.companyImpact.save({criteria : 'impactBankings'},impact).$promise; 
			},
			saveImpactInsurance : function(impact){
				return CompaniesPortalResources.companyImpact.save({criteria : 'impactInsurances'},impact).$promise; 
			},
			saveImpactClassic : function(impact){
				return CompaniesPortalResources.companyImpact.save({criteria : 'impactClassics'},impact).$promise; 
			},
			//financials
			getFinancialAndImpactParameters : function(){
				return CompaniesPortalResources.financialAndImpactParameters.get().$promise ; 
			}, 
			getFinancialsByPage : function(page){
            	return CompaniesPortalResources.financial.get({page : page}).$promise;
            }, 
            getFinancialById : function(financialId){
            	return CompaniesPortalResources.financial.get({id : financialId}).$promise ;
            },
            getFinancialClassicById : function(financialId){
            	return CompaniesPortalResources.financialClassic.get({id : financialId}).$promise ;
            },
            getFinancialBankingById : function(financialId){
            	return CompaniesPortalResources.financialBanking.get({id : financialId}).$promise ;
            },
            getFinancialInsuranceById : function(financialId){
            	return CompaniesPortalResources.financialInsurance.get({id : financialId}).$promise ;
            },
            //impacts
            getImpactsByPage : function(page,itemPerPage){
            	return CompaniesPortalResources.impact.get({page : page,itemPerPage :itemPerPage}).$promise;
            },
            getImpactById : function(impactId){
            	return CompaniesPortalResources.impact.get({id : impactId}).$promise ;
            },
            getImpactInsuranceById : function(impactId){
            	return CompaniesPortalResources.impactInsurance.get({id : impactId}).$promise ;
            }, 
            getImpactClassicById : function(impactId){
            	return CompaniesPortalResources.impactClassic.get({id : impactId}).$promise ;
            }, 
            getImpactBankingById : function(impactId){
            	return CompaniesPortalResources.impactBanking.get({id : impactId}).$promise ;
            },
            getCompanyName : function(dealId){
            	return CompaniesPortalResources.dealCompanyName.get({id:dealId}).$promise ;
            },
            getDealsByPage : function(page,itemPerPage){
            	return DealsResources.dealsGrid.get({page : page, itemPerPage : itemPerPage}).$promise;
            }, 
            getDealParameters : function(){
            	return DealsResources.dealParameters.get().$promise ;
            }, 
            
			
	}
	
	return Companies;
}])