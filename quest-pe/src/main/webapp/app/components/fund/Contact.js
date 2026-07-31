app.factory('Contact',['FundResources',function(FundResources){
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
			getContact: function(id) {
				scope = this;
				var promise = FundResources.contact.get({'id' : id}).$promise;
            	promise.then(function(data){
            		scope.setData(data);
            	});
				return promise ;
            },
			save: function(contact) {
				if(contact.introducedDate && contact.introducedDate.getTime)
					contact.introducedDate=contact.introducedDate.getTime(); 
				if(contact.activities){
					if(contact.activities.length>0){
						for(var i=0;i<contact.activities.length;i++)
							if(contact.activities[i].introducedDate.getTime)
								contact.activities[i].introducedDate= contact.activities[i].introducedDate.getTime();
					}

				}
            	return FundResources.contactOperation.save(contact).$promise;
            },
			getParameters: function() {
            	return FundResources.contactParameters.get().$promise;
            },
            getContactsByPage : function(page){
            	return FundResources.contactOperation.get({page : page}).$promise;
            },
            getInvestorsByPage : function(page){
            	return FundResources.contactOperation.get({criteria : 'investors', page : page}).$promise;
            },
            getProspectsByPage : function(page){
            	return FundResources.contactOperation.get({criteria : 'prospects', page : page}).$promise;
            },
            getPortfolioCompaniesByPage : function(page){
            	return FundResources.contactOperation.get({criteria : 'portfolioCompanies', page : page}).$promise;
            },
            testMailValidation : function(email){
            	return FundResources.mailValidation.save(email).$promise;
            },
            getFilteredContacts : function(filter,page){
            	return FundResources.contactFilteredParameters.save( {page : page},filter ).$promise;
            },
	};
	return Contact ; 
	
	
}]);

