app.controller('deleteParameterController',function($scope,$uibModalInstance, messageToShow,popupType){
	$scope.messageToShow = messageToShow ;
	$scope.popupType = popupType;
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;	
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);

	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/**	deal status	***/
	$scope.changeStatus = function(){
		$uibModalInstance.close(true);
	} 
})