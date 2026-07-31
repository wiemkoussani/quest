app.controller('disbursementChecklistController',function($scope,$timeout,$state,$location,DealProcess,$uibModal,NotificationMsg,RedirectionFactory,uiUploader,ROOT){
	
	
	var dealProcessFactory = new DealProcess();
	
	$scope.disbursementChecklist = {};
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
	
	$scope.checkListId = getCheckListId(); 
	$scope.requestId = getRequestId(); 
	$scope.dealId = getDealId() ;
	
	if($scope.checkListId){
		dealProcessFactory.getDisbursementCheckList($scope.checkListId).then(function(data){
			$scope.disbursementChecklist  = data ;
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
	/** Edit link dropbox **/
	$scope.showEditLnk = true;
	$scope.editLink = function (){
		$scope.showEditLnk = !$scope.showEditLnk ;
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
			dealProcessFactory.postDisbursementChecklist($scope.dealId,$scope.disbursementChecklist).then(function(data){
				$scope.loaderPage = false;
				$scope.disbursementChecklist = data ; 
				NotificationMsg.successMsg('Success','Disbursement checklist has been successfully saved');
			}) 
		}else{
			$scope.loaderPage = true;
			dealProcessFactory.postDisbursementChecklist(-1,$scope.disbursementChecklist).then(function(data){
				$scope.loaderPage = false;
				$scope.disbursementChecklist = data ; 
				NotificationMsg.successMsg('Success','Disbursement checklist has been successfully saved');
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
                if(!$scope.disbursementChecklist.documents)
                	$scope.disbursementChecklist.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.disbursementChecklist.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.disbursementChecklist.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.disbursementChecklist.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };

	
});