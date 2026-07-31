app.factory('Valuation',['FundResources',function(FundResources){
	
    function Valuation(valuationData) {
        if (valuationData) {
            this.setData(valuationData);
        }
    };
	
    Valuation.prototype ={
            getEvaluateFund : function(fundId, param) {
                return FundResources.fundValuation.save({fundId:fundId},param).$promise;
            },
            saveFundValuation : function(fundId,valuation) {
                return FundResources.fundValuationHistory.save({fundId:fundId},valuation).$promise;
            },
            getFundValuation : function(fundId,page,itemPerPage) {
                return FundResources.valuationHistoryByFund.get({fundId:fundId, page : page,itemPerPage :itemPerPage}).$promise;
            },
            getAllValuation : function(page,itemPerPage) {
                return FundResources.valuationHistory.get({page : page,itemPerPage :itemPerPage}).$promise;
            },
            
    }
    return Valuation;
}])