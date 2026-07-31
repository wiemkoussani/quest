app.controller('addVisitController',function($scope,$timeout,$uibModal,$uibModalInstance,visitToEdit,uibDateParser,AfricinvestEntity){
	
	/** Initialization **/
	$scope.dateOptions = {
			showWeeks:false
	}; 
	var africinvestEntityFactory = new AfricinvestEntity() ;
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
	//$scope.radio = {visit:"Visit",quest:"Questionnaire", due :"Due Diligence",monitoring:"Monitoring"}
	$scope.visit = {date : (new Date()).setHours(0,0,0,0), visitQues : "", dueDilMon : ""};

	//$scope.visit = {};
	if(visitToEdit){
		$scope.title = "Edit visit";
		$scope.visit = visitToEdit;
	}
	else{
		$scope.title = "Add visit";
	}
	
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	$scope.save = function(){
		$uibModalInstance.close($scope.visit);
	}
	
	$scope.MadeByLoader = false;
	$scope.madeByEntities = [];
	$scope.refreshMadeBy = function(word){
		$scope.madeByEntities = [];
		if(word){
			$scope.MadeByLoader = true ;
			africinvestEntityFactory.getFoundContactsUsers(word).then(function(data){
				$scope.madeByEntities = data ;
				$timeout(function(){
					$scope.MadeByLoader = false ;
				},1500);
			})
		}
	}
	
	/***	add Summarized Contact	***/
	$scope.addSummarizedContact=function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	        resolve : {
	        	company : function(){
	        		return null;
		        }
	        }
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				$scope.visit.madeBy.push(result);
			}
		})
	}
})