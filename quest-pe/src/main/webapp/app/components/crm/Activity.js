app.factory('Activity',['CrmResources',function(CrmResources){
	function Activity(activityData){
		if(activityData){
			this.setData(activityData);
		}
	};
	Activity.prototype ={
			setData : function(activityData){
				angular.extend(this, activityData);
			},
			save: function(activity) {
				if(activity.introducedDate.getTime)
					activity.introducedDate = activity.introducedDate.getTime();
            	return CrmResources.activity.save(activity).$promise;
            },
			getParameters: function() {
            	return CrmResources.activityParameters.get().$promise;
            },
            getActivitiesByPage : function(page,itemPerPage,displayActivitiesParam){
            	return CrmResources.activity.get({page : page, itemPerPage : itemPerPage, displayActivitiesParam:displayActivitiesParam}).$promise;
            },
            getActivityTypes: function() {
            	return CrmResources.activityType.query().$promise;
            },
            removeActivity : function (activityId){
				return CrmResources.deleteActivity.remove({activityId : activityId}).$promise;
			},
	}
	
	return Activity;
	
}])