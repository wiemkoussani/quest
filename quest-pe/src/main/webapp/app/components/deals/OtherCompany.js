app.factory('OtherCompany',['DealsResources',function(DealsResources){
	
    function OtherCompany(otherCompanyData) {
        if (otherCompanyData) {
            this.setData(otherCompanyData);
        }
    };
	
    OtherCompany.prototype ={
    		setData: function(otherCompanyData) {
    			angular.extend(this, otherCompanyData);
    		},
            save: function(otherCompany) {
            	return DealsResources.otherCompany.save(otherCompany).$promise;
            },
            getParameters: function() {
            	return DealsResources.otherCompanyParameters.get().$promise;
            },
    }
    return OtherCompany;
}])