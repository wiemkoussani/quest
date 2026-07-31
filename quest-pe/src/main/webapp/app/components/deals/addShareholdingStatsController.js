app.controller('addShareholdingStatsController',function($scope,$uibModalInstance,shareholdingStatsToEdit,dealId,Company){
	
	var companyFactory = new Company() ;
	$scope.shareholdingStats=shareholdingStatsToEdit;
	$scope.save = function(){
		companyFactory.saveShareholdingStats(dealId,$scope.shareholdingStats).then(function(data){
			$uibModalInstance.close(data);
		});
	}
	
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
});
