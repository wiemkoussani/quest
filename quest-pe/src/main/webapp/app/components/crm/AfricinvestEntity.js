app.factory('AfricinvestEntity',['CrmResources',function(CrmResources){
	function AfricinvestEntity(africinvestEntityData){
		if(africinvestEntityData){
			this.setData(africinvestEntityData);
		}
	};
	AfricinvestEntity.prototype ={
			setData : function(africinvestEntityData){
				angular.extend(this, africinvestEntityData);
			},
			getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds : function(word){
				return CrmResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompanies : function(word){
				return CrmResources.africinvestEntityInvestorsCompaniesOtherCompanies.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompaniesContactsUsers : function(word){
				return CrmResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
			getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers : function(word){
				return CrmResources.africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
			getFoundContactsUsers : function(word){
				return CrmResources.africinvestEntityContactsUsers.query({word:word}).$promise;
			},
			getAfricinvestEntity : function(word){
				return CrmResources.africinvestEntityContactsUsers.query({word:word}).$promise;
			},
			getContacts: function(word){
				return CrmResources.afEntityFoundContacts.query({word:word}).$promise;
			},
			getUsers : function(word){
				return CrmResources.afEntityFoundUsers.query({word:word}).$promise;
			},
			getFoundUsers : function(word){
				return CrmResources.africinvestEntityUsers.query({word:word}).$promise;
			},
	}
	
	return AfricinvestEntity;
	
}])