app.controller('addCapitalCallAndDistController', function ($scope, $uibModalInstance,Fund,$uibModal,CapitalCallAndDist, $timeout,entity,id){
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	$scope.capitalParameters = {} ;
	$scope.capitalToSave = {};
	var capitalCallAndDistFactory = new CapitalCallAndDist();
	var fundFactory = new Fund();
	capitalCallAndDistFactory.getCapitalCallParameters().then(function(data){
		$scope.capitalParameters = data;
	});
	
	if(entity)
		$scope.capitalToSave = entity;
	else{
		$scope.capitalToSave = {fund : undefined,investor : undefined,typeCashflow :undefined}
		fundFactory.getFund(id).then(function(data){
			$scope.capitalToSave.fund = data;
		})
	}
//	$scope.capitalToSave.date = (new Date()).setHours(0,0,0,0);
	
	/** Save new capital call **/
	$scope.ok = function () {
		capitalCallAndDistFactory.saveCapitalCallAndDist($scope.capitalToSave).then(function(data){
			$uibModalInstance.close($scope.capitalToSave);
		},function(error){
				console.log(error);
		})
    };
    /** Cancel **/
    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
    
    $scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.capitalToSave[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.capitalToSave[field] = result;
		})
	}
   
})