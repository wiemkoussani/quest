app.controller('alertController',function($scope,$uibModalInstance){
	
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
	$scope.yes = function(){
		$uibModalInstance.close(true);
	} 
})