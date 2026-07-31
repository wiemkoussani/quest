app.controller('addUserController',function($scope,$uibModalInstance,uibDateParser, User, userToEdit, Role, $window){
	roleFactory = new Role();
	$scope.rolesList=[];
	roleFactory.getRoleList().then(function(data){
		$scope.rolesList=angular.fromJson(data);
	});
	if(userToEdit){
		$scope.user	= userToEdit;
	}
	
	$scope.save = function(user){
		$uibModalInstance.close(user);
	}
	$scope.avoidSpace=function(event) {
	    var k = event ? event.which : $window.event.keyCode;
		var validateExp=false;
		validateExp = (k==45) ||( k==95) || (63 <k) &&( k<91 )|| (47<k)&& (k<58) || (k<123) && ( k>96);
	    if (!validateExp )
	    	$window.event.preventDefault();
	}
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss('cancel');
	};
	 
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	userFactory = new User();
	
	$scope.validateMail = function(){
		if($scope.user.email){
			userFactory.testMailValidation($scope.user.email).then(function(data){
				if(data['alreadyExists']==true){
					$scope.mailAlreadyExists=true;
				}
				else{
					$scope.mailAlreadyExists=false;
				}
		
			})
		}
	}
	
	$scope.validateUsername = function(){
		if($scope.user.login){
			userFactory.testUsernameValidation($scope.user.login).then(function(data){
				if(data['alreadyExists']==true){
					$scope.usernameAlreadyExists=true;
				}
				else{
					$scope.usernameAlreadyExists=false;
				}
		
			});
		}
	}
})