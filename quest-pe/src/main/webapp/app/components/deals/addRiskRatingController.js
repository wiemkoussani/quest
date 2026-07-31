app.controller('addRiskRatingController',function($scope,$uibModalInstance,riskRatingToEdit,uibDateParser,Company){
	
	/** Initialization **/
	
	$scope.riskRating = {};
	
	if(riskRatingToEdit){
		$scope.title = "Edit risk rating";
		$scope.riskRating = riskRatingToEdit;
	}
	else{
		$scope.title = "Add risk rating";
	}
	
	var companyFactory = new Company() ;
	companyFactory.getRiskRatingParameters().then(function(data){
		$scope.riskRatingParameters = data ; 
	})
	
	/**	To enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	$scope.save = function(){
		$uibModalInstance.close($scope.riskRating);
	}
})