app.controller("addFundValuationController",function($scope,$timeout,$uibModalInstance,Valuation,entity,id){
	
	/** Draggable Modal **/
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	
	var now = new Date();
	var calculationDate = new Date(now.getFullYear(),now.getMonth(),now.getDate()).getTime();
	$scope.param = {"calculationDate" : calculationDate};
	$scope.valuation = {};
	$scope.valuationWrapper = {"valuationParameter" : undefined , "fundPerformance" : undefined};
	var valuationFactory = new Valuation();
	
	if(entity){
		$scope.title = "Edit fund valuation";
		$scope.param.calculationDate = entity.calculationDate;
		$scope.param.otherAssets = entity.otherAssets;
		$scope.param.otherLiabilities = entity.otherLiabilities;
		$scope.param.netIrrAfterCarried= entity.netIrrAfterCarried;
		$scope.valuationWrapper.id = entity.id;
	}else{
		$scope.title = "Add new fund valuation";
	}
	
	$scope.run = function(){
			valuationFactory.getEvaluateFund(entity?entity.fund.id : id,$scope.param).then(function(data){
				$scope.valuation = data;
				})
	}
	
	$scope.ok = function(){
		$scope.valuationWrapper.valuationParameter = $scope.param;
		$scope.valuationWrapper.fundPerformance = $scope.valuation;
			valuationFactory.saveFundValuation(entity?entity.fund.id : id,$scope.valuationWrapper).then(function(data){
				$uibModalInstance.close(data);
			},function(error){
					console.log(error);
			})
	}
	
	
	/** cancel **/
    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
});