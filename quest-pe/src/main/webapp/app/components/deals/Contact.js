app.factory('Contact',['DealsResources',function(DealsResources){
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
            	return DealsResources.contact.save(contact).$promise;
            },
			getParameters: function() {
            	return DealsResources.contactParameters.get().$promise;
            },
            testMailValidation : function(email){
            	return DealsResources.mailValidation.save(email).$promise;
            },
	};
	return Contact ; 
	
	
}]);

