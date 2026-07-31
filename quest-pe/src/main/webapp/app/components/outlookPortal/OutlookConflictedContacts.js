app.factory('OutlookConflictedContacts',['OutlookPortalResources',function(OutlookPortalResources){
	function OutlookConflictedContacts(contactData){
		if(contactData){
			this.setData(contactData);
		}
	};
	OutlookConflictedContacts.prototype ={
			setData : function(contactData){
				angular.extend(this, contactData);
			},
			getConflictedContacts : function(page,itemPerPage){
				return OutlookPortalResources.conflictedContact.get({page : page, itemPerPage : itemPerPage}).$promise;
			},
			KeepFirst : function(conflictedContact){
				return OutlookPortalResources.keepFirst.get({contactId :conflictedContact }).$promise;
			},
			keepBoth : function(firstContactId,secondContactId){
				return OutlookPortalResources.keepBoth.get({firstContactId : firstContactId,secondContactId:secondContactId}).$promise;
			},
			discardFirst : function(firstContactId,secondContactId){
				return OutlookPortalResources.discardFirst.get({firstContactId : firstContactId,secondContactId:secondContactId}).$promise;
			},
			merge : function(firstContactId,secondContactId,mergedContact){
				return OutlookPortalResources.merge.save({firstContactId : firstContactId,secondContactId:secondContactId},mergedContact).$promise;
			},
			
	}
	
	return OutlookConflictedContacts;
	
}])