app.factory('Dashboard',['CrmResources',function(CrmResources){
	function Dashboard(dashboardData){
		if(dashboardData){
			this.setData(dashboardData);
		}
	};
	Dashboard.prototype ={
			getDashboard: function() {
            	return CrmResources.dashboard.get().$promise;
            },
	}
	return Dashboard;

}])