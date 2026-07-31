app.controller('moreInformationRequestController',function($scope,$uibModalInstance,requestId,mirId,content,DealProcess){
	
	console.log(mirId);
	$scope.content = content;
	var dealProcessFactory = new DealProcess() ; 
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;	
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);

	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	$scope.save = function(){
		if ($scope.content.type.toLowerCase() === "answer") {			
			dealProcessFactory.answerToMoreInformationRequest(requestId, $scope.comment).then(function(data){
				$uibModalInstance.close(data) ;
			})
		}else {
			dealProcessFactory.postMoreInformationRequest(requestId, $scope.comment,mirId).then(function(data){
				$uibModalInstance.close(data) ;
			});			
		}
	}
	
	
})