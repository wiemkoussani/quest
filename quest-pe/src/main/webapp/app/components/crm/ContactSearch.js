app.factory('ContactSearch',function(CrmResources){
	
	function ContactSearch(contactSearchData){
		if(contactSearchData){
			this.setData(contactSearchData);
		}
	};
	
	ContactSearch.prototype={
			getFirstNames: function() {
            	return CrmResources.contactSearch.get({criteria : 'firstName'}).$promise;
            },
	}
	return ContactSearch;
	
})