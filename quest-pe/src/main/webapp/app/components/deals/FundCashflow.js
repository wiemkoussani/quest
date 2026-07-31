app.factory('FundCashflow',['DealsResources',function(DealsResources){
	
	function FundCashflow(fundCashflowData){
		if(fundCashflowData){
			this.setData(fundCashflowData);
		}
	};
	
	FundCashflow.prototype ={
			 	getFundCashflowParameters : function() {
	                return DealsResources.fundCashflow.get({criteria:'parameters'}).$promise;
	            },
	            getFundCashflowByPage : function(page){
					return DealsResources.fundCashflow.get({page : page}).$promise;
				},
				saveFundCashflow : function(fundCashflow){
					if(fundCashflow.date.getTime)
						fundCashflow.date = fundCashflow.date.getTime();
					return DealsResources.fundCashflow.save(fundCashflow).$promise;
				},
				getFundCashflow : function(fundCashflowId){
					return DealsResources.fundCashflow.get({criteria : fundCashflowId}).$promise;
				},
	            getFundCashflowByFundId : function(fundId){
					return DealsResources.fundCashflow.query({criteria : 'fundId',id : fundId}).$promise;
				},
				removeFundCashflow : function (fundCashflowId){
					return DealsResources.deleteFundCashflow.remove({fundCashflowId : fundCashflowId}).$promise;
				},
	}
	
	return FundCashflow;
	
}])