app.controller('notificationsController',function($scope,$timeout,Notification,$location,RedirectionFactory){
	
	/** Get word Url Params**/
	$scope.getId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	/** Notification **/
	$scope.today = new Date();
	
	
	var notificationFactory = new Notification();
	$scope.id = $scope.getId();
	
	notificationFactory.getNotifications($scope.id).then(function(data){
		$scope.results = data;
	})
	
	$scope.deleteNotification = function(notif){
		for(var i=0;i<$scope.results.length;i++){
			if($scope.results[i].id == notif.id)
			$scope.results.splice(i,1);
		}
		notificationFactory.deleteNotification(notif.id).then(function(data){
				
		})
	}
		
});
