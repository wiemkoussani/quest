app.factory('FundContact',['FundResources',function(FundResources){
	
	function FundContact(fundContactData){
		if(fundContactData){
			this.setData(fundContactData);
		}
	};
	
	FundContact.prototype ={
			 	getFundContactParameters : function() {
	                return FundResources.fundContacts.get({criteria:'parameters'}).$promise;
	            },
	            getFundContactByPage : function(page){
					return FundResources.fundContacts.get({page : page}).$promise;
				},
				saveFundContact : function(fundContact){
					return FundResources.fundContacts.save(fundContact).$promise;
				},
				getFundContact : function(fundContactId){
					return FundResources.fundContacts.get({criteria : fundContactId}).$promise;
				},
	            getFundContactByFundId : function(fundId,page){
					return FundResources.fundContacts.get({criteria : 'fundId',id : fundId,page : page}).$promise;
				},
	}
	
	return FundContact;
	
}])