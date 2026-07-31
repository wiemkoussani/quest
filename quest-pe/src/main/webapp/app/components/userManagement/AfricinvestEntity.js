app.factory('AfricinvestEntity',['UserManagementResources',function(UserManagementResources){
	function AfricinvestEntity(africinvestEntityData){
		if(africinvestEntityData){
			this.setData(africinvestEntityData);
		}
	};
	AfricinvestEntity.prototype ={
			setData : function(africinvestEntityData){
				angular.extend(this, africinvestEntityData);
			},
			getInvestors : function(word){
				return UserManagementResources.afEntityInvestors.query({word:word}).$promise;
			},
			getFoundCompanies : function(word){
				return UserManagementResources.africinvestEntityCompanies.query({word:word}).$promise;
			},
	}
	
	return AfricinvestEntity;
	
}])