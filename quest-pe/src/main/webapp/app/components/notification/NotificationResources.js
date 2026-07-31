app.factory('NotificationResources',['$resource', 'ROOT',function($resource,ROOT){
	return {
		/** notification **/ 
		notification : $resource(ROOT+'/rest/erp/notifications/:criteria'),
		notificationToDelete : $resource(ROOT+'/rest/erp/notifications/:criteria/:idNotif'),
	}
}])