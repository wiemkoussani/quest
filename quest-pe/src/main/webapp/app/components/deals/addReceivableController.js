app.controller('addReceivableController',function($scope,$uibModal,$uibModalInstance,$timeout, Company, dealId,receivableToEdit){

	$scope.title = "Add receivable" ;
	
	$scope.receivable = {paid : false, validated : false} ;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	var companyFactory = new Company() ;  
	companyFactory.getReceivableParameters().then(function(data){
		$scope.receivableParameters= data ; 
		
		if(receivableToEdit){
			$scope.receivable = receivableToEdit ;
			$scope.title = "Edit receivable" ;
		}
	})
	
	/**	date picker**/
	$scope.changeModelDateInvoice = function(date){
		  $scope.receivable.dateInvoice = date ;
	}
	
	/***	Save	***/
	$scope.save = function(){
		companyFactory.saveReceivable(dealId, $scope.receivable).then(function(data){
			 $uibModalInstance.close(data) ;
		})
	}
	
	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;	
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
    $scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.receivable[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.receivable[field] = result;
		})
	}
});