app.factory('FundCashflow',['FundResources',function(FundResources){
	
	function FundCashflow(fundCashflowData){
		if(fundCashflowData){
			this.setData(fundCashflowData);
		}
	};
	
	FundCashflow.prototype ={
			 	getFundCashflowParameters : function() {
	                return FundResources.fundCashflow.get({criteria:'parameters'}).$promise;
	            },
	            getFundCashflowByPage : function(page,itemPerPage){
					return FundResources.fundCashflow.get({page : page,itemPerPage :itemPerPage}).$promise;
				},
				saveFundCashflow : function(fundCashflow){
					if(fundCashflow.date.getTime)
						fundCashflow.date = fundCashflow.date.getTime();
					return FundResources.fundCashflow.save(fundCashflow).$promise;
				},
				getFundCashflow : function(fundCashflowId){
					return FundResources.fundCashflow.get({criteria : fundCashflowId}).$promise;
				},
	            getFundCashflowByFundId : function(fundId,page,itemPerPage){
					return FundResources.fundCashflow.get({criteria : 'fund',id : fundId,page : page,itemPerPage:itemPerPage}).$promise;
				},
				fundAndCompanyValidation : function(fId,cId){
					return FundResources.fundAndCompany.get({fundId : fId ,companyId  : cId}).$promise;
				},
				getFilterParameters : function(){
		            return FundResources.filterInvestmentCashflowTypeParameter.get().$promise ;
		        },
		        getFilteredFundCashflow : function(filter,page,itemsPerPage){
		            return FundResources.fundCashflowFiltered.save({page : page,itemsPerPage :itemsPerPage},filter).$promise ;
		        },
		        removeFundCashflow : function (fundCashflowId){
					return FundResources.deleteFundCashflow.remove({fundCashflowId : fundCashflowId}).$promise;
				},
				exportFilteredFundCashflow : function(filter){
		            return FundResources.exportFilteredFundCashflow.save(filter).$promise ;
		        },
		        exportAllFundCashflow : function(){
		            return FundResources.exportAllFundCashflow.save().$promise ;
		        },
	}
	
	return FundCashflow;
	
}])