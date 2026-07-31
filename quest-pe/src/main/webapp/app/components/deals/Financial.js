app.factory('Financial',['DealsResources', function(DealsResources){
	function Financial (financialData){
		if(financialData){
			this.setData(financialData);
		}
	};
	Financial.prototype = {
			getFinancialsByPage : function(page){
            	return DealsResources.financial.get({page : page}).$promise;
            }, 
            getFinancialById : function(financialId){
            	return DealsResources.financial.get({id : financialId}).$promise ;
            },
            getFinancialClassicById : function(financialId){
            	return DealsResources.financialClassic.get({id : financialId}).$promise ;
            },
            getFinancialBankingById : function(financialId){
            	return DealsResources.financialBanking.get({id : financialId}).$promise ;
            },
            getFinancialInsuranceById : function(financialId){
            	return DealsResources.financialInsurance.get({id : financialId}).$promise ;
            },
            checkIfFinancialExist: function(dId, typeId,y){
            	return DealsResources.financialExixtenceCheck.get({dealId: dId, financialTypeId: typeId, year: y}).$promise;
            }
	}
	return Financial ;
}] )