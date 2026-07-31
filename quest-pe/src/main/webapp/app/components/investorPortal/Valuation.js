app.factory('Valuation',['InvestorPortalResources',function(InvestorPortalResources){
	
    function Valuation(valuationData) {
        if (valuationData) {
            this.setData(valuationData);
        }
    };
	
    Valuation.prototype ={
    		//valuation by investor
			getValuationByInvestor : function(page,itemPerPage){
				return InvestorPortalResources.valuationHistoryByInvestor.get({page : page,itemPerPage :itemPerPage}).$promise;
			},
    }
    return Valuation;
}])
    