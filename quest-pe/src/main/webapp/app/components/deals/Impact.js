app.factory('Impact',['DealsResources', function(DealsResources){
	function Impact (impactData){
		if(impactData){
			this.setData(impactData);
		}
	}
	scope = this;
	Impact.prototype = {
			getImpactsByPage : function(page,itemPerPage){
            	return DealsResources.impact.get({page : page,itemPerPage :itemPerPage}).$promise;
            },
            getImpactById : function(impactId){
            	return DealsResources.impact.get({id : impactId}).$promise ;
            },
            getImpactInsuranceById : function(impactId){
            	return DealsResources.impactInsurance.get({id : impactId}).$promise ;
            }, 
            getImpactClassicById : function(impactId){
            	return DealsResources.impactClassic.get({id : impactId}).$promise ;
            }, 
            getImpactBankingById : function(impactId){
            	return DealsResources.impactBanking.get({id : impactId}).$promise ;
            },
            getImpactIndicatorsByCompanyAndSector : function(dealId,impactSector){
            	return DealsResources.impactIndicators.query({dealId : dealId,impactSector : impactSector}).$promise ;
            },
            getimpactFilterParmeters : function(){
            	return DealsResources.impactFilterParmeters.get().$promise ;
            },
            getFilteredImpacts : function(filter,page, itemsPerPage){
            	return DealsResources.impactFiltered.save({page : page, itemsPerPage : itemsPerPage},filter ).$promise;
            },
            checkIfImpactExist : function(dId, y){
            	return DealsResources.impactExistenceCheck.get({dealId: dId, year: y}).$promise;
            }
	}
	return Impact ;
}] )