app.controller("addImpactIndicatorController",function($scope,$uibModalInstance,entity){
	
	$scope.indicator = {'indicator':{},'value':undefined}
	if(entity)
		$scope.indicator = entity;
	/** Cancel **/
	$scope.cancel = function(){
	     $uibModalInstance.dismiss()
	};
	
	/**	to enable modal draggable	**/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	
	/** save **/
	$scope.save =function (){
			$uibModalInstance.close($scope.indicator)
	} 
})