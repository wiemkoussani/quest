app.controller('addShareholdingSPVStatsController',function($scope,$uibModalInstance,shareholdingStatsToEdit,spvId,SPV){
	
	var spvFactory = new SPV() ;
	$scope.shareholdingStats=shareholdingStatsToEdit;
	$scope.save = function(){
		spvFactory.saveShareholdingStats(spvId,$scope.shareholdingStats).then(function(data){
			$uibModalInstance.close(data);
		});
	}
	
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
});
