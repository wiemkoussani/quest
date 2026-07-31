app.controller('editRateController', function ($scope, $uibModalInstance,$timeout,item){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.item=item;
	$scope.ok = function () {
			$uibModalInstance.close($scope.item);
	        $scope.item={};
      };

      $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
      }; 
})