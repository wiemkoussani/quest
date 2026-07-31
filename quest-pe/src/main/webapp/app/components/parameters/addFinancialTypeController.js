app.controller('addFinancialTypeController', function ($scope, $uibModalInstance,$timeout,item){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.element = item ;
	$scope.ok = function () {
        $uibModalInstance.close($scope.element);
    };

    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
})