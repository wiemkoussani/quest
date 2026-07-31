app.controller('companyPortalListController',function($scope,$window,$uibModal,User,NotificationMsg){
	
	
	/**	initialization and refresh	**/
	$scope.loaderPage = true;
	var userFactory= new User();
	var listToLock=[];
	var listToDisable=[];
	var listUsers=[];
	$scope.data=[];
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};

	$scope.refresh = function(){
		userFactory.getCompanyUsers().then (function(data){
			  listUsers=angular.fromJson(data);
			  for(var i=0;i<listUsers.length;i++){
				  listUsers[i].name=listUsers[i].firstName + ' ' + listUsers[i].lastName;
				  listUsers[i].locked=!listUsers[i].locked;
			  }
			  $scope.data = listUsers.slice();
			  $scope.showGrid=true;
			  $scope.loaderPage = false;
		})
	}
	
	$scope.refresh();
	
	$scope.HasAddPortalCompanyPermission = false;
	$scope.HasRemovePortalCompanyPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addPortalCompany"){
			$scope.HasAddPortalCompanyPermission=true;
		}
		if($scope.roles[i]=="removeUser"){
			$scope.HasRemovePortalCompanyPermission=true;
		}
	}
	
	/***	Grid definition	**/
	$scope.columnDefs=[
		{
			field: 'user',
			headerCellLabel : 'User',
			cellTemplate:"<img width=\"32\" height=\"32\" class=\"user-img\" ng-src=\"{{grid.appScope.imageSrc(row)}}\" >",
			type: 'image',
			minWidth:'120',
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
			type:"string",
			minWidth:'130'
		},
		{
			field: 'email',
			headerCellLabel : 'Email',
			type:"string",
			minWidth:'150'
		},
		{
			field: 'company.name',
			headerCellLabel : 'Company',
			type:"string",
			minWidth:'130'
		},
		{
			field: 'locked',
			headerCellLabel : 'Enabled',
			type: 'boolean',
			cellTemplate: '<input type="checkbox" class="tgl tgl-light" id="check_{{row.entity.id}}" ng-model="row.entity.locked" ng-change="grid.appScope.updateRow(row)"><label class="tgl-btn toggle" for="check_{{row.entity.id}}"></label>',
			minWidth:'110',
			columnFunctions : { updateRow :function (row){
				row.entity.locked = !row.entity.locked;
				var message="";
				if(row.entity.locked){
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
		    			}
		    		}
		    	});
		    	modalInstance.result.then(function(){
		    		row.entity.locked = !row.entity.locked;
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
		    		}
		    	})
			}
			}
		}		
		];
	
    $scope.options = { 
    		remove : function(row){
    			userFactory.verifieUserExistence(row.id).then(function(data){
    				console.log(data)
				if(!data.exist){
					if($scope.HasRemovePortalCompanyPermission){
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
		    				$scope.refresh();
		    				})
		    			})
					}else{
						var message="you do not have permission to delete portal company";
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
    		scrollable:true,
    		add : function () {
    			 $scope.addInvestor();
    		},
    		title : "company portal",
    		content: "company portal"
    }
	  
    /**	 Add user	**/
    $scope.addInvestor = function(){
    	var modalInstance = $uibModal.open({
    		templateUrl: 'addCompany.html',
    		backdrop : false,
    		windowClass: 'modal-1',
    		controller : 'addCompanyController'
    	});
    	modalInstance.result.then(function(user){
    		userFactory.addCompanyPortal(user).then(function(data){
    			data.name=data.firstName + ' ' + data.lastName;
    			data.locked= ! data.locked;
    			$scope.data.unshift(data);
    			NotificationMsg.successMsg('Success','User saved');
    		});
    	})
    }
	
    /**	save	**/
    $scope.saveChanges = function(){
    	userFactory.lockUser(listToLock).then(function(){
    		listToLock=[];
    	})
    	for(var i=0; i< $scope.data.length;i++){
    		if ($scope.data[i].disabled){
    			listToDisable.push($scope.data[i]);
    		}
    	}
    	userFactory.disableUser(listToDisable).then(function(){
    		listToDisable=[];
    		NotificationMsg.successMsg('Success','Changes have been saved');
    	})
    }
	               
	
	/**	Cancel **/
    $scope.cancel=function(){
    	if(listToLock.length > 0 || listToDisable.length > 0){
    		listToLock=[];
    		listToDisable=[];
    		$scope.refresh();
    	}
    }
})