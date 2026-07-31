app.factory('Contact',['InvestorsResources',function(InvestorsResources){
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
				var promise = InvestorsResources.contact.get({'id' : id}).$promise;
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
            	return InvestorsResources.contactOperation.save(contact).$promise;
            },
			getParameters: function() {
            	return InvestorsResources.summarizedContactParameters .get().$promise;
            },
            testMailValidation : function(email){
            	return InvestorsResources.mailValidation.save(email).$promise;
            },

	};
	return Contact ; 
	
	
}]);

