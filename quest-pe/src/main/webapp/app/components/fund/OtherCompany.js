app.factory('OtherCompany',['FundResources',function(FundResources){
	
    function OtherCompany(otherCompanyData) {
        if (otherCompanyData) {
            this.setData(otherCompanyData);
        }
    };
	
    OtherCompany.prototype ={
    		setData: function(otherCompanyData) {
    			angular.extend(this, otherCompanyData);
    		},
            getById: function(id) {
                return FundResources.otherCompany.get({id:'id'}).$promise;
            },
            save: function(otherCompany) {
            	return FundResources.otherCompany.save(otherCompany).$promise;
            },
            getParameters: function() {
            	return FundResources.otherCompanyParameters.get().$promise;
            },
    }
    return OtherCompany;
}])