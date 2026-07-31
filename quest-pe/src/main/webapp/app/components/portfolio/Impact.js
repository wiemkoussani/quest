app.factory('Impact',['PortfolioResources', function(PortfolioResources){
	function Impact (impactData){
		if(impactData){
			this.setData(impactData);
		}
	}
	scope = this;
	Impact.prototype = {
			getImpactsByPage : function(page,itemPerPage){
            	return PortfolioResources.impact.get({page : page,itemPerPage :itemPerPage}).$promise;
            },
            getImpactById : function(impactId){
            	return PortfolioResources.impact.get({id : impactId}).$promise ;
            },
            getImpactInsuranceById : function(impactId){
            	return PortfolioResources.impactInsurance.get({id : impactId}).$promise ;
            }, 
            getImpactClassicById : function(impactId){
            	return PortfolioResources.impactClassic.get({id : impactId}).$promise ;
            }, 
            getImpactBankingById : function(impactId){
            	return PortfolioResources.impactBanking.get({id : impactId}).$promise ;
            },
            getImpactIndicatorsByCompanyAndSector : function(dealId,impactSector){
            	return PortfolioResources.impactIndicators.query({dealId : dealId,impactSector : impactSector}).$promise ;
            },
            getimpactFilterParmeters : function(){
            	return PortfolioResources.impactFilterParmeters.get().$promise ;
            },
            getFilteredImpacts : function(filter,page, itemsPerPage){
            	return PortfolioResources.impactFiltered.save({page : page, itemsPerPage : itemsPerPage},filter ).$promise;
            },
	}
	return Impact ;
}] )