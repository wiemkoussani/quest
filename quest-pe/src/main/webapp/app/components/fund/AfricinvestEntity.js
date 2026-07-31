app.factory('AfricinvestEntity',['FundResources',function(FundResources){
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
				return FundResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds.query({word:word}).$promise;
			}, 
			getFoundFunds : function(word){
				return FundResources.africinvestEntityFunds.query({word:word}).$promise;
			},
			getFoundInvestors : function(word){
				return FundResources.africinvestEntityInvestors.query({word:word}).$promise;
			},
			getFoundCompanies : function(word){
				return FundResources.africinvestEntityCompanies.query({word:word}).$promise;
			},
			getFoundInPortfolioCompanies : function(word){
				return FundResources.africinvestEntityInPortfolioCompanies.query({word:word}).$promise;
			},
			getFoundUsers : function(word){
				return FundResources.africinvestEntityUsers.query({word:word}).$promise;
			},
			getContacts : function(word){
				return FundResources.afEntityContacts.query({word:word}).$promise;
			},
			getInvestors : function(word){
				return FundResources.afEntityInvestors.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompanies : function(word){
				return FundResources.africinvestEntityInvestorsCompaniesOtherCompanies.query({word:word}).$promise;
			},
			getUsers : function(word){
				return FundResources.afEntityFoundUsers.query({word:word}).$promise;
			},
			getFoundContactsUsers : function(word){
				return FundResources.africinvestEntityContactsUsers.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompaniesContactsFunds : function(word){
				return FundResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsFunds.query({word:word}).$promise;
			},
			getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers : function(word){
				return FundResources.africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
			getFoundOtherCompaniesContacts : function(word){
				return FundResources.africinvestEntityOtherCompaniesContacts.query({word:word}).$promise;
			},
	}
	
	return AfricinvestEntity;
	
}])