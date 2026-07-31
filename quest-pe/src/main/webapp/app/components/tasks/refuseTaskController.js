app.controller('refuseTaskController', function($scope,$uibModalInstance,DealProcess,requestId){
	
	var dealProcessFactory = new DealProcess() ; 
	console.log(requestId);
	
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
	$scope.refuseTask = function(){
		dealProcessFactory.rejectRequest(requestId, $scope.comment).then(function(data){
			$uibModalInstance.close();
		})
	} 
})