app.controller('profileController',function($scope,$window,$timeout,User,NotificationMsg){

	/** To open the suitable edit field	**/
	$scope.sections = [false,false,false,false,false];
	$scope.pred = -1;
	$scope.toggleSection = function(idx){
		$scope.hideSections();
		if($scope.pred !== idx){			
			$timeout(function(){				
				$scope.sections[idx] = !$scope.sections[idx];
				$scope.pred = idx;
			},100);
		}
		else {			
			$scope.pred = -1;
		}
	}
	
	$scope.hideSections = function(){
		$scope.sections = $scope.sections.filter(function(item,i){
			item = false ;
		});
	}

	/**	  Load Image 	**/
	$scope.imageUpload = function(event){
        var file = event.target.files[0]; //FileList object
        if (file !=null && file.type.indexOf("image/") !== -1){
	        var fd = new FormData();
	        fd.append('file', file);
	        fd.append('data', 'string');
	        userFactory.uploadImg(fd).then(function(data){
	        	$scope.user.imageDto=data;
	        	$scope.user.imageDto.path="../../files/"+ $scope.user.imageDto.uniqueName ;
	        	$scope.saveProfile();
	        	$scope.$emit('image changed',$scope.user.imageDto.path);
	        });
        }
        else(console.log('error the file uploaded is not an image'))
	}
    
	
	$scope.HasUpdateProfilePermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="updateProfile"){
			$scope.HasUpdateProfilePermission=true;
		}
	}
	/**		initialization 	**/
	$scope.header={};
	$scope.password={};
	$scope.user={};
	var userFactory=new User();
	var refresh=function(){
		userFactory.getProfile().then(function(data){
			$scope.user=data;
			$scope.header.name=$scope.user.firstName + ' ' + $scope.user.lastName;
			$scope.header.username=$scope.user.login;
			$scope.header.email=$scope.user.email;
			if($scope.user.imageDto != null){
				$scope.user.imageDto.path="../../files/"+ $scope.user.imageDto.uniqueName;
			}
		})
	}
	refresh();
	
	$scope.saveProfile=function(){
		userFactory.save($scope.user).then(function(data){
			$scope.header.name=$scope.user.firstName + ' ' + $scope.user.lastName;
			$scope.header.username=$scope.user.login;
			$scope.header.email=$scope.user.email;
			NotificationMsg.successMsg('Notification','Profile saved');
		})
		  .catch(function(fallback) {
			  refresh();
		  	});
		$scope.hideSections();
	}
	$scope.cancel=function(){
		refresh();
		
		$scope.hideSections();
	}
	/** main password **/
	$scope.passwordReset=true;
	$scope.resetPassword = function(){
		userFactory.resetPassword({"currentPassword":$scope.password.currentPassword, 
			"newPassword":$scope.password.newPassword}).then(function(data){
				$scope.hideSections();
				$scope.password={};
				$scope.passwordReset=true;
				$scope.passwordForm.currentPassword.$pristine=true;
				$scope.passwordForm.newPassword.$pristine=true;
				$scope.passwordForm.confirmPassword.$pristine=true;
				NotificationMsg.successMsg('Notification','Password saved');
			})
			.catch(function(error){
				$scope.passwordReset=false;
				NotificationMsg.dangerMsg('Notification','Invalid current password');
				
			});
		}
	$scope.cancelPassword=function(){
		$scope.hideSections();
		$scope.password={};
		$scope.password.newPassword="";
		$scope.passwordForm.currentPassword.$pristine=true;
		$scope.passwordForm.newPassword.$pristine=true;
		$scope.passwordForm.confirmPassword.$pristine=true;
	}
	
})