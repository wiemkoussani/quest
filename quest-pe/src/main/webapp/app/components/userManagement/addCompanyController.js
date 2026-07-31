app.controller('addCompanyController',function($scope,$timeout,AfricinvestEntity,$uibModalInstance,uibDateParser, User){
	
	$scope.save = function(user){
		$uibModalInstance.close(user);
	}
	var africinvestFactory = new AfricinvestEntity();
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss('cancel');
	};
	 
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	var userFactory = new User();
	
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
	
	/***	refresh companies 	****/
	$scope.refreshCompaniesParameters = function(word){
		if(word){
			$scope.companies =[];
			$scope.showCompanySpinner = true ;
			africinvestFactory.getFoundCompanies(word).then(function(data){
				$scope.companies = data;
				$timeout(function(){
					$scope.showCompanySpinner = false ;
				},700);
			})
		}
	} 
})