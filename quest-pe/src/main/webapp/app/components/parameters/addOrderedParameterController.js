app.controller('addOrderedParameterController', function ($scope, $uibModalInstance,$timeout,item){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.element = item;
	console.log("item==>",item);
	$scope.ok = function () {
        $uibModalInstance.close($scope.element);
        $scope.value = '';
      };

      $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
      }; 
})