app.factory('Notification',['NotificationResources', function(NotificationResources){
	function Notification(notificationData){
		if(notificationData){
			this.setData(notificationData);
		}
	};
	Notification.prototype = {
			getNotifications : function(){
            	return NotificationResources.notification.query().$promise;
            }, 
            getPartialNotifications : function(){
            	return NotificationResources.notification.query({ criteria : 'partial'}).$promise;
            }, 
            getNotificationNumber : function(){
            	return NotificationResources.notification.get({ criteria : 'size'}).$promise;
            }, 
            getNotificationByOpenedFalse : function(){
            	return NotificationResources.notification.query({ criteria : 'notOpened'}).$promise;
            },
            deleteNotification : function(id){
            	return NotificationResources.notificationToDelete.remove({criteria : 'delete', idNotif: id}).$promise;
            },
	}
	return Notification ;
}] )