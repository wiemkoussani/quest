app.controller('addCurrencyRateController', function ($scope, $uibModalInstance, $timeout,item){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.value = '';
	$scope.item = item ;
	$scope.ok = function () {
		$scope.item.data = $scope.value;
        $uibModalInstance.close($scope.item);
        $scope.value = '';
    };

    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
})