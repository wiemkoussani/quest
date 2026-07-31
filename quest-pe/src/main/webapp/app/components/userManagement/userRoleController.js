app.controller("userRoleController",function($scope,User,Role,$timeout,NotificationMsg){

	/***	initialization	***/
	var roles=[];
	$scope.rolesColumnDefs=[];
	$scope.usersRole=[];
	var usersToUpdate=[];
	
	var userFactory=new User();
	var roleFactory=new Role();
	
	$scope.showGrid=false ;
	$scope.loaderPage = true;
	
	var refresh=function(){
		$scope.loaderPage = true ;
		$scope.showGrid=false ;
		$timeout(function(){
			/**		get roles to defines columns **/
			roleFactory.getRoleList().then(function(data){
				roles=data;
			    
				$scope.rolesColumnDefs.push(          
						{
							field: 'name',
							headerCellLabel : 'Name',
							columnFunctions :{
								updateRole : function(row,newValue){
									alert(row.entity.name+" is updated to "+newValue);
								}
							}
						});
				
				$scope.options = {
						add : function () {
							
						},
						title : "roles",
						content : "role",
						scrollable: true,
						withFixedHeader : true
				}
				
				var ID=[];
				for(var i=0;i<roles.length;i++){
				    var field={};
					field.field=roles[i].roleDto;
					field.headerCellLabel=roles[i].roleDto;
					field.cellTemplate=' <input id="check_{{row.entity.id}}_{{col.name}}" class="checkbox"  type="checkbox" ng-click="grid.appScope.updateRow(row )" ng-model="row.entity.rolesMap[col.name]" /><label class="checkbox-label user-check" for="check_{{row.entity.id}}_{{col.name}}"></label>',
					field.columnFunctions={
							updateRow : function(row){
								var exist=0;
								for(var j=0;j<usersToUpdate.length;j++){
									if(usersToUpdate[j].id==row.entity.id){
										exist=1;
										break;
									}
								}
								if(exist==0){
									usersToUpdate.push(row.entity);
								}
							}
					}
					
					$scope.rolesColumnDefs.push(field);
				}
				
				/***	get users with their role	***/
				userFactory.getUserRole().then(function(data){
					var users=data;
					for(var i=0;i<users.length;i++){
						users[i].name=users[i].firstName +" "+ users[i].lastName;
						var userRoleMap = new Map();
						
						for(var j=0;j<roles.length;j++){
								userRoleMap[(roles[j].roleDto)]=false;
						}
						for(var k=0;k<users[i].roles.length;k++){
							userRoleMap[users[i].roles[k].roleDto]=true;
						}
						users[i].rolesMap=userRoleMap;
					}
				    
					$scope.usersRole=users;
					$scope.showGrid=true ;
					$scope.loaderPage = false;
				})
				
			})
		})
	}
	refresh();
	

	
	/***	save	***/
	$scope.save=function(){
		if(usersToUpdate.length>0){
			$scope.loaderPage = true ;
			for(var i=0;i<usersToUpdate.length;i++){
				usersToUpdate[i].roles=[];
				for(var j=0; j<roles.length;j++){
					if(usersToUpdate[i].rolesMap[roles[j].roleDto]){
						usersToUpdate[i].roles.push(roles[j]);
					}
				}
			}
			userFactory.updateUserRole(usersToUpdate).then(function(){
				NotificationMsg.successMsg('Notification','Changes have been saved');
				$scope.loaderPage = false ;
			});
		}
	}
	
	/***	cancel 	***/
	$scope.cancel=function(){
		if(usersToUpdate.length>0){
			usersToUpdate=[];
			/***	get users with their role	***/
			userFactory.getUserRole().then(function(data){
				var users=data;
				for(var i=0;i<users.length;i++){
					users[i].name=users[i].firstName +" "+ users[i].lastName;
					var userRoleMap = new Map();
					
					for(var j=0;j<roles.length;j++){
							userRoleMap[(roles[j].roleDto)]=false;
					}
					for(var k=0;k<users[i].roles.length;k++){
						userRoleMap[users[i].roles[k].roleDto]=true;
					}
					users[i].rolesMap=userRoleMap;
				}
			    
				$scope.usersRole=users;
			})
		}
	}
})