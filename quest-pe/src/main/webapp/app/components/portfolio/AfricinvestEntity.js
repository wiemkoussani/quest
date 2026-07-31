app.factory('AfricinvestEntity',['PortfolioResources',function(PortfolioResources){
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
				return PortfolioResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds : function(word){
				return PortfolioResources.africinvestEntityInvestorsCompaniesOtherCompaniesContactsTagsFunds.query({word:word}).$promise;
			}, 
			getFoundInvestorsContacts : function(word){
				return PortfolioResources.africinvestEntityInvestorsContacts.query({word:word}).$promise;
			},
			getFoundInvestorsCompaniesOtherCompanies : function(word){
				return PortfolioResources.africinvestEntityInvestorsCompaniesOtherCompanies.query({word:word}).$promise;
			},
			getFoundCompaniesOtherCompaniesContacts : function(word){
				return PortfolioResources.africinvestEntityCompaniesOtherCompaniesContacts.query({word:word}).$promise;
			},
			getFoundInPortfolioCompanies : function(word){
				return PortfolioResources.africinvestEntityInPortfolioCompanies.query({word:word}).$promise;
			},
			getFoundCompanies : function(word){
				return PortfolioResources.africinvestEntityCompanies.query({word:word}).$promise;
			},
			getFoundFunds : function(word){
				return PortfolioResources.africinvestEntityFunds.query({word:word}).$promise;
			},
			getFoundContactsUsers : function(word){
				return PortfolioResources.africinvestEntityContactsUsers.query({word:word}).$promise;
			},
			getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers : function(word){
				return PortfolioResources.africinvestEntityInvestorsFundsCompaniesOtherCompaniesContactsUsers.query({word:word}).$promise;
			},
	}
	
	return AfricinvestEntity;
	
}])