app.controller('addRelationController',function($scope,$uibModalInstance,$timeout,$uibModal,relationToEdit, Investor, AfricinvestEntity){
	
	/** Initialization **/
	$scope.nameListParameters=[] ;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	if(relationToEdit){
		$scope.title = "Edit relation";
		$scope.relation = relationToEdit;
		$scope.nameListParameters.push(relationToEdit.name) ;
	}
	else {
		$scope.title = "Add relation";
		$scope.relation={};
	}
	
	var africinvestEntityFactory = new AfricinvestEntity() ;
	var investorFactory = new Investor() ;
	investorFactory.getRelationParameters().then(function(data){
		$scope.relationParam = data;
	}) 
	
	/***	to refresh the name field	***/
	$scope.refreshNameList = function(word){
		$scope.nameListParameters = [];
		if(word){
			$scope.showNameLoader = true ;
			africinvestEntityFactory.getFoundContacts(word).then(function(data){
				$scope.nameListParameters = data ;
				$timeout(function(){					
					$scope.showNameLoader = false ;
				},700);
			})
		}
	}
	
	/***	Cancel	 ***/
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	/***	to be draggable	***/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	/***	save	***/
	$scope.save = function(){
		$uibModalInstance.close($scope.relation);
	}
	
	 /***	add Summarized Contact	***/
	$scope.addSummarizedContact=function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	        resolve : {
	        	investor : function(){
	        		return null;
		        }
	        }
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				$scope.contact={
						name : result.firstName+' '+result.lastName,
						id : result.id,
						type : 'CONTACT'
				};
				$scope.relation.name = $scope.contact;
			}
		})
	}
	/******************************************************************************************************************************************	
	 * **************************************************************************************************
	 * ***************************************************************************************************************************************/
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.relation[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.relation[field] = result;
		})
	}
})