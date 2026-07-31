app.controller('addInvestmentCashflowsController',function($scope,$uibModalInstance,$timeout){
	/** Initialization **/
	$scope.dateOptions = {
			showWeeks:false
	};
	
	$scope.typeInvestements  = ['Cross-Investement','Initial Investement','Co-Investement','Follow-On'];
	$scope.investementCashflows = {date : (new Date()).setHours(0,0,0,0)} ;
	/**	date picker**/
	$scope.changeModelInvestmentCashflows = function (date) {
		$scope.investementCashflows.date = date ;
	}
	
	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
});