app.controller('addValueController', function ($scope, $uibModalInstance,$timeout){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.value = '';
	$scope.ok = function () {
        $uibModalInstance.close($scope.value);
        $scope.value = '';
      };

      $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
      }; 
})