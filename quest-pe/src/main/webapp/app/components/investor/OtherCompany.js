app.factory('OtherCompany',['InvestorsResources',function(InvestorsResources){
	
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
                return InvestorsResources.otherCompany.get({id:'id'}).$promise;
            },
            save: function(otherCompany) {
            	return InvestorsResources.otherCompany.save(otherCompany).$promise;
            },
            getParameters: function() {
            	return InvestorsResources.otherCompanyParameters.get().$promise;
            },
    }
    return OtherCompany;
}])