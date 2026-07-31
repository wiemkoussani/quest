app.controller('disbursementSheetAttachementController', function ($scope, $uibModalInstance,$uibModal,Company){
	/***	initialization	***/
	$scope.attachement = {};
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	var companyFactory = new Company();
	companyFactory.getCoInvestorParameters().then(function(data){
		$scope.currencies = data.currencies ;
		});
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	$scope.save = function(){
		
		if(typeof($scope.attachement.amount)=='undefined')
			$scope.attachement.amount=0;
		if(typeof($scope.attachement.useOfFund=='undefined'))
			$scope.attachement.useOfFund=" ";
		$uibModalInstance.close($scope.attachement);
	}
	
	 $scope.getTextEditor = function(field){
			var modalInstance = $uibModal.open({
		        templateUrl: 'froalaTextEditor.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'froalaTextEditorController',
		        resolve : {
		        	text: function(){
			        	var textToEdit = angular.copy($scope.attachement[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.attachement[field] = result;
			})
		}
});