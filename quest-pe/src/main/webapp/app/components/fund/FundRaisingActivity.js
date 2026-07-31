app.factory('FundRaisingActivity',['FundResources',function(FundResources){
	
	function FundRaisingActivity(fundRaisingActivityData){
		if(fundRaisingActivityData){
			this.setData(fundRaisingActivityData);
		}
	};
	
	FundRaisingActivity.prototype ={
				getFundRaisingActivityParameters : function() {
					return FundResources.fundRaisingActivity.get({criteria:'parameters'}).$promise;
				},
	            getFundRaisingActivityByPage : function(page){
					return FundResources.fundRaisingActivity.get({page : page}).$promise;
				},
				saveFundRaisingActivity : function(fundRaisingActivity){
					if(fundRaisingActivity.introducedDate.getTime)
						fundRaisingActivity.introducedDate = fundRaisingActivity.introducedDate.getTime();
					return FundResources.fundRaisingActivity.save(fundRaisingActivity).$promise;
				},
				getFundRaisingActivity : function(fundRaisingActivityId){
					return FundResources.fundRaisingActivity.get({criteria : fundRaisingActivityId}).$promise;
				},
	            getFundRaisingActivityByFundId : function(fundId){
					return FundResources.fundRaisingActivity.query({criteria : 'fundId',id : fundId}).$promise;
				},
				
	}
	
	return FundRaisingActivity;
	
}])