app.factory('OutlookPortalResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		/**	Conflicted Contact resources 	**/
		conflictedContact : $resource(ROOT+'rest/erp/outlookContactConflictResolver/getContacts'), 
		keepFirst :  $resource(ROOT+'rest/erp/outlookContactConflictResolver/keepFirst/:contactId'),
		keepBoth :  $resource(ROOT+'rest/erp/outlookContactConflictResolver/keepBoth/:firstContactId/:secondContactId'),
		discardFirst :  $resource(ROOT+'rest/erp/outlookContactConflictResolver/discardFirst/:firstContactId/:secondContactId'),
		merge :  $resource(ROOT+'rest/erp/outlookContactConflictResolver/merge/:firstContactId/:secondContactId'),
		
		/**	Contact resources 	**/
		contact : $resource(ROOT+'rest/erp/contacts/:id'), 
	}
}])
