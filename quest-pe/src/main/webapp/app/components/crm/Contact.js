app.factory('Contact',['CrmResources',function(CrmResources){
	function Contact(contactData){
		if(contactData){
			this.setData(contactData);
		}
	};
	scope = this;
	Contact.prototype={
			getRoles: function() {
            	return CrmResources.currentRoles.query().$promise;
            },
			setData : function(contactData){
				angular.extend(this, contactData);
			},
			getContact: function(id) {
				scope = this;
				var promise = CrmResources.contact.get({'id' : id}).$promise;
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
            	return CrmResources.contactOperation.save(contact).$promise;
            },
			getParameters: function() {
            	return CrmResources.contactParameters.get().$promise;
            },
            getContactsByPage : function(page,itemPerPage){
            	return CrmResources.contactOperation.get({page : page , itemPerPage : itemPerPage}).$promise;
            },
            getInvestorsByPage : function(page,itemPerPage){
            	return CrmResources.contactOperation.get({criteria : 'investors', page : page, itemPerPage : itemPerPage}).$promise;
            },
            getProspectsByPage : function(page,itemPerPage){
            	return CrmResources.contactOperation.get({criteria : 'prospects', page : page, itemPerPage : itemPerPage}).$promise;
            },
            getPortfolioCompaniesByPage : function(page,itemPerPage){
            	return CrmResources.contactOperation.get({criteria : 'portfolioCompanies', page : page, itemPerPage : itemPerPage}).$promise;
            },
            testMailValidation : function(email){
            	return CrmResources.mailValidation.save(email).$promise;
            },
            getContactFilterParmaeters : function(){
            	return CrmResources.contactFilterParameters.get().$promise;
            },
            getFilteredContacts : function(filter,page, itemsPerPage){
            	return CrmResources.contactFiltered.save({page : page, itemsPerPage : itemsPerPage},filter ).$promise;
            },
            addContactsFromCSVFile:function(documentId){
            	return CrmResources.contactCSV.get({'documentId':documentId}).$promise ;
            },
            verifieContactExistence : function (contactId){
				return CrmResources.verifieExistence.get({contactId : contactId}).$promise;
			},
			removeContact : function (contactId){
				return CrmResources.deleteContact.remove({contactId : contactId}).$promise;
			},
			exportFilteredContacts : function(filter){
            	return CrmResources.exportFilteredContacts.save(filter).$promise;
            },
            exportAllContacts : function(){
            	return CrmResources.exportAllContacts.save().$promise;
            },
            getContactByFirstLetter : function (page,itemPerPage,letter){
				return CrmResources.contactsByFirstLetter.get({ page : page, itemPerPage : itemPerPage,letter:letter}).$promise;
			},
	};
	return Contact ; 
	
	
}]);

