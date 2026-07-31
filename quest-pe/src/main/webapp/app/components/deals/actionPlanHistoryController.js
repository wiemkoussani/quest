app.controller('actionPlanHistoryController', function($scope,$timeout,$uibModalInstance,$uibModal,history,NotificationMsg){
	/**Close Modal**/
	var resultAdded = 0;
	 $scope.cancel = function(){
		 for(var i=0;i<resultAdded;i++){
			 $scope.history.pop() ;
		 }
		 $uibModalInstance.dismiss() ; 
	 };
	 $scope.history = history;
	 /**	to enable modal draggable	**/
	 setTimeout(function () {
		 $scope.draggableModal = {handle: ".modal-header", scroll:false }
		 $('.modal-dialog').draggable($scope.draggableModal);
	 },500);
	    
	 /***	save	***/
	 $scope.save = function(){
			 $uibModalInstance.close($scope.history) ;
	 } 
	 
	 /***	save	***/
	 $scope.add = function(){
		 var modalInstance = $uibModal.open({
				templateUrl: 'addActionPlanHistory.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'addActionPlanHistoryController',
			});
			
			modalInstance.result.then(function(result){
				if(result){
					resultAdded++;
					
					$scope.history.push(result);
					NotificationMsg.successMsg('Success','Action plan history was successfully saved');
				}
			})
	 }  
	    
})