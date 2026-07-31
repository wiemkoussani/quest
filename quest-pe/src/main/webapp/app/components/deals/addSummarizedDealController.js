app.controller('addSummarizedDealController',function($scope,$uibModalInstance,$timeout, Deal,companyId){
	
	/***	initialization	***/
	$scope.deal={investmentType : undefined,investingEntity : undefined, sourceType : undefined, totalDealSize : 0} ;
	$scope.investmentTypes = {CROSSINV: 'Cross Investment' };
	$scope.investmentTypesKeys = Object.keys($scope.investmentTypes);
	var dealFactory = new Deal() ;
	dealFactory.getSummarizedDealParameters(companyId).then(function(data){
		$scope.dealParameters = data ;
	});
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
	
	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/***	Save	***/
	$scope.save = function(){
		$uibModalInstance.close($scope.deal) ;
	}
});