app.controller('addAlertController',function($scope,$uibModalInstance,$timeout,Company,dealId,$uibModal, alertToEdit){
	
	/** Initialization **/
	$scope.title ="Add alert" ; 
	$scope.alert = {} ;
	var companyFactory = new Company() ; 
	companyFactory.getAlertParameters().then(function(data){
		$scope.alertParameters = data ; 
		if(alertToEdit){
			$scope.alert = alertToEdit ;  
			$scope.title ="Edit alert" ; 
		}
	}) 
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;	
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);

	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/***	save 	***/
	$scope.save = function(){
		companyFactory.saveAlert(dealId, $scope.alert).then(function(data){
			 $uibModalInstance.close(data) ; 
		})
	}
	
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.alert[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.alert[field] = result;
		})
	}
	
});