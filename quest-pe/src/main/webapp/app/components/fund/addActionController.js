app.controller('addActionController', function($scope,$uibModalInstance,$uibModal,$timeout ,FundRaising, actionToEdit){
	
	/***		initialization		***/
	
	$scope.noteIsPristine=true;
	$scope.commentIsPristine=true;
	$scope.title = "Add action";
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	if(actionToEdit)
		$scope.title = "Edit action";

	/********************** Input range **********************/
	$scope.minProgress= 0 ;
	$scope.maxProgress = 100 ;
	$scope.updateValue = function (val) {	
		$scope.progressInput = angular.element('input[type=range]');
		$scope.progressInput.css({
			'backgroundSize':val+ '% 100%'
		});
	}
	/*********************************************************/
	
	 /**	to enable modal draggable	**/
	 $timeout(function () {
		 $scope.draggableModal = {handle: ".modal-header", scroll:false }
		 $('.modal-dialog').draggable($scope.draggableModal);
	 },500);
	 
	 $scope.action = {actionDate : (new Date()).setHours(0,0,0,0), note : undefined, owners : [], comments : []}
	 var fundRaisingFactory = new FundRaising();
	 fundRaisingFactory.getActionParameters().then(function(data){
		 $scope.actionParameters = data ; 
		 
		 if(actionToEdit){			 
			 $scope.action=actionToEdit;
			 $scope.updateValue($scope.action.progress);
		 }
	 })
	 
	 /***	save	***/
	 $scope.save = function(){
			 $uibModalInstance.close($scope.action);
	 };
	 
	 /**Close Modal**/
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
			        	var textToEdit = angular.copy($scope.action[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				if(field=='note'){
					$scope.noteIsPristine=false;
					}
				else{
					$scope.commentIsPristine=false;
					}
				$scope.action[field] = result;
			})
		}
	 
})