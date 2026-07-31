app.controller('roleListController',function($scope,$uibModal,$window,Role,NotificationMsg){
	
	/***	initialization	***/
	var roleFactory = new Role();
	
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.data=[];
	
	$scope.refresh = function(){
		roleFactory.getRoleList().then(function(data){
			$scope.data=angular.fromJson(data);
			console.log($scope.data);

		})
	}
	
	$scope.refresh();
	
	$scope.HasAddRolePermission = false;
	$scope.HasEditRolePermission = false;
	$scope.HasRemoveRolePermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addRole"){
			$scope.HasAddRolePermission=true;
		}
		if($scope.roles[i]=="editRole"){
			$scope.HasEditRolePermission=true;
		}
		if($scope.roles[i]=="removeRole"){
			$scope.HasRemoveRolePermission=true;
		}
	}
	var listToDisable=[];
	
	/**	 grid initialization	**/
	$scope.columnDefs=[
	{
		field: 'roleDto',
		headerCellLabel : 'Name',
		
	}
//	{
//		field: 'edit',
//		headerCellLabel : 'Edit',
//		cellTemplate: '<a href="#/updateRole/{{row.entity.id}}"> <button class="btn btn-default btn-action"><i class="fa fa-pencil" aria-hidden="true"></i></button></a>'
//	}
	];
	  
	$scope.options = { 
			edit : function(entity){
				    if($scope.HasEditRolePermission){
				    	  link = "userManagementIndex.html#/updateRole/"+entity.id;
						   $window.open(link);
				    }else{
				    	var message="you do not have permission to edit roles";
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

			remove : function(row){
				if($scope.HasRemoveRolePermission){
					var message="Do you really want to delete this Role ?";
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
		    			for(var i=0; i<$scope.data.length;i++){
		    				if($scope.data[i].id==row.id){
		    					$scope.data[i].disabled= true;
		    					listToDisable.push($scope.data[i]);
		    					$scope.data.splice(i,1);
		    					break;
		    				}
		    			}
			    	});
				}else{
					var message="you do not have permission to delete roles";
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
			add : function () {
				
			},
			title : "roles",
			content : "role"
	  };
	  
	/**	add role	**/  
	$scope.addNewRole = function(){
		var modalInstance = $uibModal.open({
			templateUrl: 'addRole.html',
			backdrop : false,
			size:'lg',
			windowClass: 'modal-1',
			controller : 'addRoleController'
		});
		modalInstance.result.then(function(newRole){
			roleFactory.saveNewRole(newRole).then(function(data){
				$scope.data.unshift(data);
			});
			
		})
	}
	
	/** save changes**/
    $scope.saveChanges = function(){
    	if(listToDisable.length>0){
	    	roleFactory.disableRoles(listToDisable).then(function(){
	    		listToDisable=[];
	    	})
	    	NotificationMsg.successMsg('Notification','Roles removed');
    	}
    }
    
	/**	Cancel **/
    $scope.cancel=function(){
    	if (listToDisable.length>0){
	    	roleFactory.getRoleList().then(function(data){
	    		$scope.data=angular.fromJson(data);
	    	})
	    	listToDisable=[];
	    }
    }
})