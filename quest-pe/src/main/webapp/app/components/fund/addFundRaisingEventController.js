app.controller("addFundRaisingEventController",function(ROOT,$scope,$timeout,uiUploader,$uibModalInstance,$location,AfricinvestEntity,FundRaising,Fund,entity){
	/** Make draggable **/
	$scope.showLastLevelCountry=true;
	$timeout(function(){
		$scope.draggableModal= {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	
	var fundRaisingFactory = new FundRaising();
	var fundFactory = new Fund();
	var africinvestFactory = new AfricinvestEntity();
	$scope.param = {};
	$scope.eventToSave = {};
	
	fundRaisingFactory.getEventParameters().then(function(data){
		$scope.param = data;
	});
	
	/** Get Fund Url Params**/
	$scope.fundId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	$scope.id = $scope.fundId();
	
	if(entity){
		for(var i = 0; i < entity.users.length;i++){
			entity.users[i].name = entity.users[i].firstName +' '+entity.users[i].lastName;
		}
		for(var i = 0; i < entity.targetInvestors.length;i++){
			entity.targetInvestors[i].name = entity.targetInvestors[i].institutionName;
		}
		$scope.eventToSave = entity;
	}else if($scope.id){
		$scope.eventToSave = {funds :[]};
		fundFactory.getFund($scope.id).then(function(data){
			$scope.eventToSave.funds.push(data);
		})
	}
	
	$scope.ok = function(){
		fundRaisingFactory.saveEvent($scope.eventToSave).then(function(data){
			$uibModalInstance.close(data);
		},function(error){
				console.log(error);
		})
    };
	
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
		if(word){
			$scope.funds =[];
			$scope.showFundLoader = true ;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds = data;
				$timeout(function(){
					$scope.showFundLoader = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh investors 	****
	$scope.refreshInvestorParameters = function(word){
		if(word){
			$scope.investors =[];
			$scope.showInvestorLoader = true ;
			africinvestFactory.getFoundInvestors(word).then(function(data){
				$scope.investors = data;
				$timeout(function(){
					$scope.showInvestorLoader = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh users 	****
	$scope.refreshUserParameters = function(word){
		if(word){
			$scope.users =[];
			$scope.showUserLoader = true ;
			africinvestFactory.getFoundUsers(word).then(function(data){
				$scope.users = data;
				$timeout(function(){
					$scope.showUserLoader = false ;
				},1500);
			})
		}
	} 
	
	 /***	Up loading files 	****/
    $scope.filesToUpload = [];
    
    $scope.uploadFiles = function() {
        uiUploader.startUpload({
            url: ROOT+'/rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
                if(!$scope.eventToSave.documents)
                	$scope.eventToSave.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.eventToSave.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.eventToSave.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.eventToSave.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
	
	/** Cancel **/
    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    };
});