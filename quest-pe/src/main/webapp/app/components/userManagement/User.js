app.factory('User',['UserManagementResources',function(UserManagementResources){
	function User(UserData){
		if (UserData){
			this.setData(UserData);
		}
	}
	
	User.prototype={
			setData : function(UserData){
				angular.extend(this,UserData);
			},
			
			getUser : function(){
				return UserManagementResources.userManagement.get().$promise;
			},
			/** Profile **/ 
			getProfile : function(){
				return UserManagementResources.userManagement.get({criteria :'profile'}).$promise;
			},
			save : function(profileData){
				return UserManagementResources.userManagement.update({criteria:'updateProfile'},profileData).$promise;
			},
			resetPassword : function(password){
				return UserManagementResources.userManagement.update({criteria:'resetPassword'},password).$promise;
			},
			uploadImg : function(img){
				return UserManagementResources.files.create(img).$promise;
			},
			
			/** User List **/
			addUser : function (user){
				return UserManagementResources.userManagement.save({criteria:'newUser'},user).$promise;
			},
			lockUser : function (listToLock){
				return UserManagementResources.userManagement.update({criteria:'lockUser'},listToLock).$promise;
			},
			disableUser : function(listToDisable){
				return UserManagementResources.userManagement.update({criteria:'disable'},listToDisable).$promise;
			},
			
			getUserList : function(page,itemPerPage){
				return UserManagementResources.userManagement.get({criteria:'userList', page : page, itemPerPage : itemPerPage}).$promise;
			}, 
			
			/** User Role**/
			getUserRole : function(){
				return UserManagementResources.userManagement.query({criteria:'roles'}).$promise;
			},
			updateUserRole : function(usersToUpdate){
				return UserManagementResources.userManagement.update({criteria:'updateUserRole'},usersToUpdate).$promise;
			},
			
			/** User Params validation**/
			testMailValidation : function(email){
            	return UserManagementResources.mailValidation.save(email).$promise;
            },
        	testUsernameValidation : function(username){
            	return UserManagementResources.usernameValidation.save(username).$promise;
            },
            addInvestorPortal : function (user){
				return UserManagementResources.investorPortalUser.save(user).$promise;
			},
			getUsers : function(){
				return UserManagementResources.users.query().$promise;
			},
			getInvestorUsers : function(){
				return UserManagementResources.investorUsers.query().$promise;
			},
			getCompanyUsers : function(){
				return UserManagementResources.companyUsers.query().$promise;
			},
			addCompanyPortal : function (user){
				return UserManagementResources.companyPortalUser.save(user).$promise;
			},
			verifieUserExistence : function (userId){
				return UserManagementResources.verifieExistence.get({userId : userId}).$promise;
			},
			removeUser : function (userId){
				return UserManagementResources.deleteUser.remove({userId : userId}).$promise;
			},
			
	}
	return User;
}])