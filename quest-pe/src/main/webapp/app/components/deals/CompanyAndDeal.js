app.factory('CompanyAndDeal',['DealsResources',function(DealsResources){
	
	function CompanyAndDeal(CompanyAndDealData){
		if(CompanyAndDealData){
			this.setData(CompanyAndDealData);
		}
	};
	scope = this;
	CompanyAndDeal.prototype={
			setData : function(CompanyAndDealData){
				angular.extend(this, CompanyAndDealData);
			},
			getParameters: function() {
            	return DealsResources.companyAndDealParameters.get().$promise;
            },
            getCountryList: function(word) {
            	return DealsResources.countryList.query({word:word}).$promise;
            },
			save: function(dealAndCompany) {
				if(dealAndCompany.company.identificationDate.getTime)
					dealAndCompany.company.identificationDate = dealAndCompany.company.identificationDate.getTime();
            	return DealsResources.companyAndDeal.save(dealAndCompany).$promise;
            },
            
	}
	return CompanyAndDeal ; 
}])