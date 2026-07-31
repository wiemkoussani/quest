app.controller('addEnhancementController',function($scope,$uibModalInstance,$uibModal, enhancementToEdit,uibDateParser,Company){
	
	/***	initialization	***/
	$scope.enhance = {};
	var companyFactory = new Company() ;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	companyFactory.getEnhancementParameters().then(function(data){
		$scope.enhancementParameters = data ; 
	}) 
	
	$scope.years  = [];
	$scope.getYears = function(){
		var year = 2027;
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.getYears(); 
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
	
	if(enhancementToEdit){
		$scope.title = "Edit Enhancements/Improvements";
		$scope.enhance = enhancementToEdit;
	}
	else{
		$scope.title = "Add Enhancements/Improvements";
	}
	
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	$scope.save = function(){
		$uibModalInstance.close($scope.enhance);
	}
	
	 $scope.getTextEditor = function(field){
			var modalInstance = $uibModal.open({
		        templateUrl: 'froalaTextEditor.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'froalaTextEditorController',
		        resolve : {
		        	text: function(){
			        	var textToEdit = angular.copy($scope.enhance[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.enhance[field] = result;
			})
		}
})