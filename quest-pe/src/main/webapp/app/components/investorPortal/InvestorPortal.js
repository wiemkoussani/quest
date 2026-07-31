app.factory('InvestorPortal',['InvestorPortalResources', function(InvestorPortalResources){
	function InvestorPortal (investorPortalData){
		if(investorPortalData){
			this.setData(investorPortalData);
		}
	};
	InvestorPortal.prototype = {
			getAllPortfolios : function(page){
            	return InvestorPortalResources.allPortfolios.get({'page' : page}).$promise;
            },
            getCompanyDetails : function(id){
            	return InvestorPortalResources.companyDetails.get({dealId:id}).$promise ;
            },
          
	}
	return InvestorPortal ;
}] )