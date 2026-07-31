app.factory('Contact',['OutlookPortalResources',function(OutlookPortalResources){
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
				var promise = OutlookPortalResources.contact.get({'id' : id}).$promise;
            	promise.then(function(data){
            		scope.setData(data);
            	});
				return promise ;
            },
	};
	return Contact ; 
	
	
}]);

