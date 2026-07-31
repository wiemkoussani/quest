app.controller('alertAddImpactController',function($scope,$uibModalInstance,message){
	$scope.message = message ;

	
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
	$scope.ok = function(){
		$uibModalInstance.close();
	} 
})