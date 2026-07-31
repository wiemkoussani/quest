app.factory('Contact',['PortfolioResources',function(PortfolioResources){
	function Contact(contactData){
		if(contactData){
			this.setData(contactData);
		}
	};
	scope = this;
	Contact.prototype={
			setData : function(contactData){
				angular.extend(this, contactData);
			},
			save: function(contact) {
            	return PortfolioResources.contact.save(contact).$promise;
            },
			getParameters: function() {
            	return PortfolioResources.contactParameters.get().$promise;
            },
            testMailValidation : function(email){
            	return PortfolioResources.mailValidation.save(email).$promise;
            },
	};
	return Contact ; 
	
	
}]);

