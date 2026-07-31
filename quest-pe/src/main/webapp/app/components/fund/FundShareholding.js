app.factory('FundShareholding',['FundResources',function(FundResources){
	
	function FundShareholding(fundShareholdingData){
		if(fundShareholdingData){
			this.setData(fundShareholdingData);
		}
	};
	
	FundShareholding.prototype ={
			 	getFundShareholdingParameters : function() {
	                return FundResources.fundShareholding.get({criteria:'parameters'}).$promise;
	            },
	            getFundShareholdingByPage : function(page,itemPerPage){
					return FundResources.fundShareholding.get({page : page,itemPerPage :itemPerPage}).$promise;
				},
				saveFundShareholding : function(fundShareholding){
					if(fundShareholding.closingDate.getTime)
						fundShareholding.closingDate = fundShareholding.closingDate.getTime();
					return FundResources.fundShareholding.save(fundShareholding).$promise;
				},
				getFundShareholding : function(fundShareholdingId){
					return FundResources.fundShareholding.get({criteria : fundShareholdingId}).$promise;
				},
	            getFundShareholdingByFundId : function(fundId,date,page){
					return FundResources.fundShareholdingByDate.get({id : fundId,date : date,page : page}).$promise;
				},
				removeFundShareholding : function (fundShareholdingId){
					return FundResources.deleteFundShareholding.remove({fundShareholdingId : fundShareholdingId}).$promise;
				},
	}
	
	return FundShareholding;
	
}])