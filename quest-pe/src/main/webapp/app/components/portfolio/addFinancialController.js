app.controller('addFinancialController', function ($scope, $uibModalInstance,$timeout,name){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.value = '';
	if(name)
		$scope.value = name;
	$scope.ok = function () {
        $uibModalInstance.close($scope.value);
        $scope.value = '';
      };

      $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
      }; 
})