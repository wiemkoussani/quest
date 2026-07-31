
app.controller('successRedirectionController',function($scope,$uibModalInstance,RedirectionFactory){
	
	$scope.redirectToLoginPage = function(){
		
		RedirectionFactory.redirectFromResetDefaultPasswordToLoginPage();
		
		$uibModalInstance.close();
	}
	
	
})

	