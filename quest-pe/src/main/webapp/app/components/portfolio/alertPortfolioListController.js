app.controller('alertPortfolioListController',function($scope,$uibModalInstance,uibDateParser,message,popupType){
	
	$scope.message=message;
	$scope.popupType = popupType;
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