app.controller('userListController',function($scope,$uibModal,$window,User,NotificationMsg){
	/**	initialization and refresh	**/
	$scope.loaderPage = true;
	$scope.itemPerPage = 20;
	var userFactory = new User();
	var listToLock=[];
	var listToDisable=[];
	var listUsers=[];
	$scope.data=[];
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.showGrid=false;
	$scope.refresh = function(page,itemsPerPage){
		$scope.loaderPage = true;
		userFactory.getUserList(page,itemsPerPage).then (function(data){
			  listUsers=data.results;
			  for(var i=0;i<listUsers.length;i++){
				  listUsers[i].name=listUsers[i].firstName + ' ' + listUsers[i].lastName;
				  //listUsers[i].enabled=!listUsers[i].enabled;
			  }
			  $scope.data = listUsers.slice();
			  $scope.paginationOptions = {
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							$scope.currentPage = newPage;
							$scope.refresh(newPage,$scope.paginationOptions.itemsPerPage); 
						},
						itemsPerPage : itemsPerPage
				};
			  $scope.showGrid=true;
			  $scope.loaderPage = false;
		})
	}
	
	$scope.HasAddUserPermission = false;
	$scope.HasRemoveUserPermission = false;
	$scope.HasUpdateProfilePermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addUser"){
			$scope.HasAddUserPermission=true;
		}
		if($scope.roles[i]=="removeUser"){
			$scope.HasRemoveUserPermission=true;
		}
		if($scope.roles[i]=="updateProfile"){
			$scope.HasUpdateProfilePermission=true;
		}
	}
	
	$scope.refresh(1,$scope.itemPerPage);
	
	/***	Grid definition	**/
	$scope.columnDefs=[
		{
			field: 'user',
			headerCellLabel : 'User',
			cellTemplate:"<img width=\"32\" height=\"32\" class=\"user-img\" ng-src=\"{{grid.appScope.imageSrc(row)}}\" >",
			type: 'image',
			minWidth: '100',
			columnFunctions : { imageSrc :function (row){
				if (row.entity.imageDto != null){
					var src ="../../files/"+ row.entity.imageDto.uniqueName;
				}
				else src="../../files/matureman1.png";
				return src;
				}
			}
		},
		{
			field: 'name',
			headerCellLabel : 'Name',
			minWidth: '100',
			type:"string"
		},
		{
			field: 'login',
			headerCellLabel : 'UserName',
			minWidth: '150',
			type:"string"
		},
		{
			field: 'email',
			headerCellLabel : 'Email',
			minWidth: '150',
			type:"string"
		},
		{
			field: 'enabled',
			headerCellLabel : 'Enabled',
			type: 'boolean',
			cellTemplate: '<input type="checkbox" class="tgl tgl-light" id="check_{{row.entity.id}}" ng-model="row.entity.enabled" ng-change="grid.appScope.updateRow(row)"><label class="tgl-btn toggle" for="check_{{row.entity.id}}"></label>',
			minWidth: '120',
			columnFunctions : { 
				updateRow :function (row){
				row.entity.enabled = !row.entity.enabled;
				var message="";
				var popupType = popupTypesEnum.CONFIRMATION;
				if(row.entity.enabled){
					message="Do you really want to lock this user?"
				}
				else{
					message="Do you really want to unlock this user?"
				}
				var modalInstance = $uibModal.open({
					templateUrl: 'alertUserList.html',
		    		backdrop : false,
		    		windowClass: 'modal-1',
		    		controller : 'alertUserListController',
		    		resolve :{
		    			message:function(){
		    				return message;
		    			},
    					popupType: function(){
    						return popupType;
    					},
		    		}
		    	});
		    	modalInstance.result.then(function(){
		    		row.entity.enabled = !row.entity.enabled;
		    		var exist=0;
		    		for (var i=0;i<listToLock.length;i++){
		    			if (listToLock[i].id == row.entity.id){
		    				exist=1;
		    				listToLock.splice(i,1);
		    				break;
		    			}
		    		}
		    		if (exist==0){
		    			var userToLock={};
		    			userToLock.id=row.entity.id;
		    			userToLock.email=row.entity.email;
		    			listToLock.push(userToLock);
		    			userFactory.lockUser(listToLock).then(function(){
		    	    		listToLock=[];
		    	    		NotificationMsg.successMsg('Success','Changes have been saved');
		    	    	})
		    		}
		    	});
				}
			}
			}		
		];
	
    $scope.options = { 
    		remove : function(row){
    			userFactory.verifieUserExistence(row.id).then(function(data){
    				console.log(!data.exist);
				if(!data.exist){
					
					if($scope.HasRemoveUserPermission){
						var message="Do you really want to delete this user ?";
						var popupType = popupTypesEnum.CONFIRMATION;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertUserList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertUserListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
		    			modalInstance.result.then(function(){
		    				userFactory.removeUser(row.id).then(function(data){
		    				console.log("deleted")
		    				$scope.refresh($scope.currentPage,$scope.itemPerPage);
		    				})
		    			})
					}else{
						 var message="you don't have permission to delete User";
		 					var popupType = popupTypesEnum.WARNING;
		 	    			var modalInstance = $uibModal.open({
		 	    				templateUrl: 'alertUserList.html',
		 	    				backdrop : false,
		 	    				windowClass: 'modal-1',
		 	    				controller : 'alertUserListController',
		 	    				resolve :{
		 	    					message:function(){
		 	    						return message;
		 	    					},
		 	    					popupType: function(){
		 	    						return popupType;
		 	    					},
		 	    				}
		 	    			}); 
		    			 
					}
					
					}else{
						var message="This user can not be deleted!";
						var popupType = popupTypesEnum.WARNING;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertUserList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertUserListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
					}
    			})
    		},
    		add : function () {
    			 $scope.addUser();
    		},
    		edit : function(entity) {
    			 if($scope.HasUpdateProfilePermission){
    				 $scope.addUser(entity)
    			 }else{
    				 var message="you don't have permission to update User";
 					var popupType = popupTypesEnum.WARNING;
 	    			var modalInstance = $uibModal.open({
 	    				templateUrl: 'alertUserList.html',
 	    				backdrop : false,
 	    				windowClass: 'modal-1',
 	    				controller : 'alertUserListController',
 	    				resolve :{
 	    					message:function(){
 	    						return message;
 	    					},
 	    					popupType: function(){
 	    						return popupType;
 	    					},
 	    				}
 	    			}); 
    			 }
			},
    		scrollable:true,
    		title : "users",
    		content: "user",
    	   	withFixedHeader: true
    }
	  
    /**	 Add user	**/
    $scope.addUser = function(userToEdit){
    	var modalInstance = $uibModal.open({
    		templateUrl: 'addUser.html',
    		backdrop : false,
    		windowClass: 'modal-1',
    		controller : 'addUserController',
    		resolve :{
    			userToEdit : function(){
					return userToEdit;
				},
			}
    	});
    	modalInstance.result.then(function(user){
    		console.log("user==>",user);
    		if(user.id != null){
    			userFactory.save(user).then(function(data){
    				$scope.refresh(1,$scope.itemPerPage);
    			});
    		}else{
    			userFactory.addUser(user).then(function(data){
    				console.log("data==>",data);
    				data.name=data.firstName + ' ' + data.lastName;
    				//data.locked= ! data.locked;
    				data.enabled=true;
    				$scope.data.unshift(data);
    				NotificationMsg.successMsg('Success','User saved');
    			});
    		}
    	})
    }
	
    /**	save	**/
    $scope.saveChanges = function(){
    	userFactory.lockUser(listToLock).then(function(){
    		listToLock=[];
    		NotificationMsg.successMsg('Success','Changes have been saved');
    	})
    }
	               
	
	/**	Cancel **/
    $scope.cancel=function(){
    	if(listToLock.length > 0 || listToDisable.length > 0){
    		listToLock=[];
    		listToDisable=[];
    		$scope.refresh(1,$scope.itemPerPage);
    	}
    }
})