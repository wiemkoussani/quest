app.controller('addInvestementCashflowTypeController', function ($scope, $uibModalInstance, $timeout,item){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.signs = [-1,0,1];
	$scope.instruments = ["EQUITY","DEBT"];
	$scope.types = ["INVESTMENT","CURRENT_PROCEEDS","DIVESTMENT","VALUATION"];
	$scope.element = item ;
	$scope.ok = function () {
        $uibModalInstance.close($scope.element);
    };

    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
})