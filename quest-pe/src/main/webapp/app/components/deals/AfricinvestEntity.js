app.factory('AfricinvestEntity',['DealsResources',function(DealsResources){
	function AfricinvestEntity(africinvestEntityData){
		if(africinvestEntityData){
			this.setData(africinvestEntityData);
		}
	};
	AfricinvestEntity.prototype ={
			setData : function(africinvestEntityData){
				angular.extend(this, africinvestEntityData);
			},
			getFoundInvestorsCompaniesOtherCompaniesContactsUsers : function(word){
				return DealsResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds : function(word){
				return DealsResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds.query({word:word}).$promise;
			}, 
			getFoundInvestorsContacts : function(word){
				return DealsResources.africinvestEntityInvestorsContacts.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompanies : function(word){
				return DealsResources.africinvestEntityInvestorsCompaniesOtherCompanies.query({word:word}).$promise;
			},
			getFoundCompaniesOtherCompaniesContacts : function(word){
				return DealsResources.africinvestEntityCompaniesOtherCompaniesContacts.query({word:word}).$promise;
			},
			getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers : function(word){
				return DealsResources.africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
			getFoundFunds : function(word){
				return DealsResources.africinvestEntityFunds.query({word:word}).$promise;
			},
			getFoundCompanies : function(word){
				return DealsResources.africinvestEntityCompanies.query({word:word}).$promise;
			},
			getContacts: function(word){
				return DealsResources.afEntityFoundContacts.query({word:word}).$promise;
			},
			getUsers : function(word){
				return DealsResources.afEntityFoundUsers.query({word:word}).$promise;
			},
			getFoundUsers : function(word){
				return DealsResources.africinvestEntityUsers.query({word:word}).$promise;
			},
			getFoundContactsUsers : function(word){
				return DealsResources.africinvestEntityContactsUsers.query({word:word}).$promise;
			},
	}
	
	return AfricinvestEntity;
	
}])