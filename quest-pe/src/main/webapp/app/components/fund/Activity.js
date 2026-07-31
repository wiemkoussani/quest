app.factory('Activity',['FundResources',function(FundResources){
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
            	return FundResources.activity.save(activity).$promise;
            },
			getParameters: function() {
            	return FundResources.activityParameters.get().$promise;
            },
            getActivitiesByPage : function(page, itemPerPage){
            	return FundResources.activity.get({page : page, itemPerPage : itemPerPage}).$promise;
            },
            getFundRaisingActivityByFund : function(page, itemPerPage,fundId){
            	return FundResources.activity.get({criteria : 'fundId', id : fundId,page : page, itemPerPage : itemPerPage}).$promise;
            },
            getFundRaisingActivities : function(page, itemPerPage){
            	return FundResources.activity.get({criteria : 'fundRaisingActivities',page : page, itemPerPage : itemPerPage}).$promise;
            },
			getActivityTypes: function() {
            	return FundResources.activityType.query().$promise;
            },
            removeFundRaisingActivity : function (activityId){
				return FundResources.deleteActivity.remove({activityId : activityId}).$promise;
			},
			getFilteredFundRaisingActivities : function(filter,page, itemPerPage){
            	return FundResources.filteredFundRaisingActivity.save({page : page, itemPerPage : itemPerPage},filter).$promise;
            },
	}
	
	return Activity;
	
}])