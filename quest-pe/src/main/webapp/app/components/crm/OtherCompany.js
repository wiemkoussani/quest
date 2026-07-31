app.factory('OtherCompany',['CrmResources',function(CrmResources){
	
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
                return CrmResources.otherCompany.get({id:'id'}).$promise;
            },
            save: function(otherCompany) {
            	return CrmResources.otherCompany.save(otherCompany).$promise;
            },
            getParameters: function() {
            	return CrmResources.otherCompanyParameters.get().$promise;
            },
    }
    return OtherCompany;
}])