app.controller('addActionPlanHistoryController', function($scope,$timeout,$uibModalInstance,$uibModal){
	/***	initialization 	***/
	$scope.history = { };
	$scope.history.date = (new Date()).setHours(0,0,0,0);
	/********************** Input range **********************/
	$scope.minProgress= 0 ;
	$scope.maxProgress = 100 ;
	$scope.updateHistoryValue = function (val) {	
		$scope.progressInput = angular.element('input[type=range]');
		$scope.progressInput.css({
			'backgroundSize':val+ '% 100%'
		});
	}
	/*********************************************************/
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	/**Close Modal**/
	 $scope.cancel = function(){
		 $uibModalInstance.dismiss() ; 
	 };
	 /**	to enable modal draggable	**/
	 setTimeout(function () {
		 $scope.draggableModal = {handle: ".modal-header", scroll:false }
		 $('.modal-dialog').draggable($scope.draggableModal);
	 },500);
	    
	 /***	save	***/
	 $scope.save = function(){
			 $uibModalInstance.close($scope.history) ;
	 } 
	 
	 $scope.getTextEditor = function(field){
			var modalInstance = $uibModal.open({
		        templateUrl: 'froalaTextEditor.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'froalaTextEditorController',
		        resolve : {
		        	text: function(){
			        	var textToEdit = angular.copy($scope.history[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.history[field] = result;
			})
		}
	 
	 
})