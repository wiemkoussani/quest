app.controller("addImpactAccidentController",function($scope,$uibModalInstance,entity,$uibModal){	
	
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	$scope.editType=true;
	$scope.indicator = {'indicator':{},'numberOfAccident':undefined,'comment':undefined};
	if(entity)
		$scope.indicator = entity;
	if(typeof($scope.indicator.indicator.defaultType)!="undefined" && $scope.indicator.indicator.defaultType !=null && $scope.indicator.indicator.defaultType)
	 	$scope.editType=false;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
			pluginsEnabled: null,
			toolbarSticky: false,
			charCounterCount: false,
			placeholderText: '',
	}
	 	
	/** Cancel **/
	$scope.cancel = function(){
	     $uibModalInstance.dismiss()
	};
	$scope.getTextEditor = function(field){
		 		var modalInstance = $uibModal.open({
		 	        templateUrl: 'froalaTextEditor.html',
		 	        backdrop : false,
		 	        windowClass: 'modal-1',
		 	        controller : 'froalaTextEditorController',
		 	        resolve : {
		 	        	text: function(){
		 		        	var textToEdit = angular.copy($scope.indicator[field]);
		 		        	return textToEdit;
		 		        }
		 	        },
		 	      });
		 		modalInstance.result.then(function(result){
		 			$scope.indicator[field] = result;
		 		})
		 	}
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