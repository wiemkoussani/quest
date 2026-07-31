app.factory('Deal',['InvestorPortalResources', function(InvestorPortalResources){
	function Deal (dealData){
		if(dealData){
			this.setData(dealData);
		}
	};
	scope = this;
	Deal.prototype = {
			setData : function(dealData){
				angular.extend(this, dealData);
			},
            getDealDetails : function(id){
            	return InvestorPortalResources.dealDetails.get({id:id}).$promise ;
            },
           
            
	}
	return Deal ;
}] )