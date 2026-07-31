app.factory('AfricinvestEntity',['InvestorsResources',function(InvestorsResources){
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
				return InvestorsResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompanies : function(word){
				return InvestorsResources.africinvestEntityInvestorsCompaniesOtherCompanies.query({word:word}).$promise;
			},
			getFoundContacts : function(word){
				return InvestorsResources.africinvestEntityContacts.query({word:word}).$promise;
			},
			getFoundFunds : function(word){
				return InvestorsResources.africinvestEntityFunds.query({word:word}).$promise;
			},
			getAfricinvestEntity : function(id){
				return InvestorsResources.africinvestEntity.get({'id' : id}).$promise ;
			},
			getContacts : function(word){
				return InvestorsResources.afEntityContacts.query({word:word}).$promise;
			},
			getInvestors : function(word){
				return InvestorsResources.afEntityInvestors.query({word:word}).$promise;
			},
			getFunds : function(word){
				return InvestorsResources.afEntityFunds.query({word:word}).$promise;
			},
			getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers : function(word){
				return InvestorsResources.africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
			getUsers : function(word){
				return InvestorsResources.afEntityFoundUsers.query({word:word}).$promise;
			},
			getFoundUsers : function(word){
				return InvestorsResources.africinvestEntityUsers.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompaniesContactsFunds : function(word){
				return InvestorsResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsFunds.query({word:word}).$promise;
			},
			getFoundInvestors : function(word){
				return InvestorsResources.africinvestEntityInvestors.query({word:word}).$promise;
			},
			getFoundOtherCompaniesContacts : function(word){
				return InvestorsResources.africinvestEntityOtherCompaniesContacts.query({word:word}).$promise;
			},
	}
	
	return AfricinvestEntity;
	
}])