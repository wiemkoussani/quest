app.factory('Activity',['DealsResources',function(DealsResources){
	function Activity(activityData){
		if(activityData){
			this.setData(activityData);
		}
	};
	Activity.prototype ={
			setData : function(activityData){
				angular.extend(this, activityData);
			},
			getParameters: function() {
            	return DealsResources.activityParameters.get().$promise;
            },
            getActivityTypes: function() {
            	return DealsResources.activityType.query().$promise;
            },
	}
	
	return Activity;
	
}])