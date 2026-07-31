app.factory('Role',['UserManagementResources',function(UserManagementResources){
	function Role(RoleData){
		if (RoleData){
			this.setData(RoleData);
		}
	}
	
	Role.prototype={
			setData : function(RoleData){
				angular.extend(this,RoleData);
			},
			
			/**RoleList**/
			getRoleList : function (){
				return UserManagementResources.roles.query().$promise;
			},
			getOperations : function(){
				return UserManagementResources.roles.get({criteria:'operations'}).$promise;
			},
			saveNewRole : function(role){
				return UserManagementResources.roles.save(role).$promise;
			},
			updateRole : function(role){
				return UserManagementResources.roles.update(role).$promise;
			}, 
			getRole : function(id){
				return UserManagementResources.roles.get({criteria:id}).$promise;
			},
			disableRoles : function(listToDisable){
				return UserManagementResources.roles.update({criteria:'disable'},listToDisable).$promise;
			},
			testRoleValidation : function(roleName){
            	return UserManagementResources.roleValidation.save(roleName).$promise;
            },
	}
	return Role;
}])