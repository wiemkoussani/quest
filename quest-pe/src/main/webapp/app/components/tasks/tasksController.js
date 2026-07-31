app.controller("tasksController",function($timeout,$scope,$uibModal,NotificationMsg,DealProcess,RedirectionFactory){

	var dealProcessFactory = new DealProcess();
	$scope.loaderPage = true ;
	
	$scope.validationAndMoreInformationRequests = [];
	$scope.refresh = function(){  
		dealProcessFactory.getValidationRequests().then(function(data){
			$scope.validationRequestList = data;
			$scope.validationAndMoreInformationRequests.push(...$scope.validationRequestList);
		});
		
		dealProcessFactory.getMoreInformationRequests().then(function(data){
			$scope.moreInformationRequests = data;
			$scope.validationAndMoreInformationRequests.push(...$scope.moreInformationRequests);
			$timeout(function(){				
				$scope.loaderPage = false ;
			},1000);
		});
	}
	
	$scope.refresh();
	
	/***	refuse task	****/
	$scope.refuseTask= function(requestId){
		var modalInstance = $uibModal.open({
	        templateUrl: 'refuseTask.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'refuseTaskController',
	        resolve : {
	        	requestId: function(){
		        	return requestId;
		        },
	        }
	      });
		
		modalInstance.result.then(function(result){
			NotificationMsg.successMsg('Success','The task is refused');
			$scope.validationAndMoreInformationRequests = [];
			$scope.loaderPage = true ;
			$timeout(function(){
				$scope.refresh();
			},1000);
		});
	}
	
	$scope.addAnswer = function (requestId,mirId) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'moreInformationRequest.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'moreInformationRequestController',
	        resolve : {
	        	requestId: function(){
		        	return requestId;
		        },
		        mirId : function () {
		        	return mirId ;
		        },
	        	content : function () {
	        		var contentObj = {
	        				type : "Answer",
	        				content : "Add Answer",
	        				btnCnt : "Answer"
	        		}
	        		return contentObj ;
	        	}
	        }
	      });
		modalInstance.result.then(function(result){
			NotificationMsg.successMsg('Success','Answer is added');
			$scope.validationAndMoreInformationRequests = [];
			$scope.loaderPage = true ;
			$timeout(function(){
				$scope.refresh();
			},1000);
		});
	}
	
	/***	validate task	****/
	$scope.validateTask=function(requestId){
		var modalInstance = $uibModal.open({
	        templateUrl: 'validateTask.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'validateTaskController',
	        resolve : {
	        	requestId: function(){
		        	return requestId;
		        },
	        },
	      });
		
		modalInstance.result.then(function(result){
			NotificationMsg.successMsg('Success','The task is validated');
			$scope.validationAndMoreInformationRequests = [];
			$scope.loaderPage = true ;
			$timeout(function(){
				$scope.refresh();
			},1000);
		});
	}
	
	
	$scope.moreInformationRequest=function(requestId,mirId){
		var modalInstance = $uibModal.open({
	        templateUrl: 'moreInformationRequest.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'moreInformationRequestController',
	        resolve : {
	        	requestId: function(){
		        	return requestId;
		        },
		        mirId : function () {
		        	return  mirId;
		        },
		        content : function () {
		        	var contentObj = {
	        				type : "Comment",
	        				content : "Add more information",
	        				btnCnt : "save"	
	        		}
		        	return contentObj ;
	        	}
	        },
	      });
		
		modalInstance.result.then(function(result){
			NotificationMsg.successMsg('Success','Information submited');
			$scope.validationAndMoreInformationRequests = [];
			$scope.loaderPage = true ;
			$timeout(function(){
				$scope.refresh();
			},1000);
		});
	}
	
	
	
	$scope.showCheckList=function(request){
		RedirectionFactory.redirectToChecklistInTasksModule(request.id,request.checkList.id,request.checkList.type)
	};
});