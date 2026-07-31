app.controller('alertDeleteInvestorController',function($scope,$uibModalInstance,uibDateParser,message){
	
	$scope.message=message;
	$scope.save = function(){
		$uibModalInstance.close();
	}
	
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss('cancel');
	};
	 
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
})