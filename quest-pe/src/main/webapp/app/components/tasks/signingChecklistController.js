app.controller('signingChecklistController',function($scope,$state,$location,DealProcess,$uibModal,NotificationMsg,RedirectionFactory,$timeout,uiUploader,ROOT){
	
	
	var dealProcessFactory = new DealProcess();
	
	$scope.sigingCheckList = {} ;
	$scope.action = "save";
	$scope.cancel = "cancel";
	/******	 function to get checklist id *****/
	var getCheckListId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	/******	 function to get request id *****/
	var getRequestId = function(){
		var params = $location.search();
		if(params && params.requestId){
			return params.requestId;
		}
		return null;
	}
	
	/******	 function to get deal id *****/
	var getDealId = function(){	
		var params = $location.search();
		if(params && params.dealId){
			return params.dealId;
		}
		return null;
	}
	/** Edit link dropbox **/
	$scope.showEditLnk = true;
	$scope.editLink = function (){
		$scope.showEditLnk = !$scope.showEditLnk ;
	}
	
	$scope.checkListId = getCheckListId(); 
	$scope.requestId = getRequestId(); 
	$scope.dealId = getDealId() ;
	
	if($scope.checkListId){
		dealProcessFactory.getSigingCheckList($scope.checkListId).then(function(data){
			$scope.sigingCheckList = data ; 
			if($scope.requestId){
				$scope.validate = true;
				$scope.cancel = "Reject";
				dealProcessFactory.getCheckListParametersByRequestId($scope.requestId).then(function(data){
					$scope.dealCheckListParameters = data ; 
					
				})
			}
			
			if($scope.dealId){
				$scope.validate = false;
				dealProcessFactory.getCheckListParametersByDealId($scope.dealId).then(function(data){
					$scope.dealCheckListParameters = data ;
				})
			}
		})
	}
	
	
	
	/****	reject task 	***/
	$scope.reject= function(){
		if($scope.requestId){
			
			var modalInstance = $uibModal.open({
				templateUrl: 'refuseTask.html',
				backdrop : false,
				windowClass: 'modal-1',
				controller : 'refuseTaskController',
				resolve : {
					requestId: function(){
						return $scope.requestId ;
					},
				}
			});
			
			modalInstance.result.then(function(result){
				NotificationMsg.successMsg('Success','The task is refused');
				$timeout(function(){
					RedirectionFactory.redirectToMyTasks();
				},2000)
			})
		}else if($scope.dealId){
			RedirectionFactory.redirectToAboutDeal($scope.dealId);
		}
	}
	
	/****	validate task	***/
	$scope.valid = function(){
		if($scope.requestId){
			var modalInstance = $uibModal.open({
		        templateUrl: 'validateTask.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'validateTaskController',
		        resolve : {
		        	requestId: function(){
			        	return $scope.requestId;
			        },
		        },
		      });
			
			modalInstance.result.then(function(result){
				NotificationMsg.successMsg('Success','The task is validated');
				$timeout(function(){
					RedirectionFactory.redirectToMyTasks();
				},2000)
			})
		}
	}
	
	$scope.save = function(){
		if($scope.dealId){
			$scope.loaderPage = true;
			dealProcessFactory.postSigingCheckList($scope.dealId,$scope.sigingCheckList).then(function(data){
				$scope.loaderPage = false;
				$scope.sigingCheckList = data ; 
				NotificationMsg.successMsg('Success','Signing checklist has been successfully saved');
			}) 
		}else{
			$scope.loaderPage = true;
			dealProcessFactory.postSigingCheckList(-1,$scope.sigingCheckList).then(function(data){
				$scope.loaderPage = false;
				$scope.sigingCheckList = data ; 
				NotificationMsg.successMsg('Success','Signing checklist has been successfully saved');
			}) 
		}
	}
	
	/***	Up loading files 	****/
    
    $scope.filesToUpload = [];
    
    $scope.uploadFiles = function() {
    	console.log("upload file function")
        uiUploader.startUpload({
            url: ROOT+'/rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
            	console.log("completed");
                if(!$scope.sigingCheckList.documents)
                	$scope.sigingCheckList.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.sigingCheckList.documents.push(JSON.parse(response));
                $scope.filesToUpload = [];
                uiUploader.files=[];
                uiUploader.removeFile(file);
                $scope.$apply();
                
            }
        });
    };
    

    /*** to select files tp upload	****/
    $timeout(function(){    	
    	var element = document.getElementById('file');
    	element.addEventListener('change', function(e) {
    		var files = e.target.files;
    		uiUploader.addFiles(files);
    		$scope.filesToUpload = uiUploader.getFiles();
    		$scope.$apply();
    	});
    });
    
    /***	delete document***/
    $scope.deleteDocument=function(documentId){
    	var filtredArray = $scope.sigingCheckList.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.sigingCheckList.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
	
});