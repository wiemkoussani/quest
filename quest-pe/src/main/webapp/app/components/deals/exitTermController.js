app.controller('exitTermController',function(ROOT,$scope,$uibModal,uiUploader,$timeout,$state ,$location,NotificationMsg,Deal){
	
	var dealFactory = new Deal();
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	
	$scope.dealId = $scope.getId();
	$scope.exit = {};
	dealFactory.getExitTermParameters().then(function(data){
		$scope.parameters = data;
	})
	dealFactory.getExitTerm($scope.dealId).then(function(data){
		$scope.exit = data;
	})
	
	$scope.save = function(){
		if($scope.exit.asOfDate && $scope.exit.asOfDate.getTime){
			$scope.exit.asOfDate = $scope.exit.asOfDate.getTime() ; 
		}
		dealFactory.saveExitTerm($scope.dealId,$scope.exit).then(function(data){
			NotificationMsg.successMsg('Success','Exit Term was successfully saved');

		})
	}
	
	/***	Up loading files 	****/
	$scope.filesToUpload = [];
    $scope.uploadFiles = function() {
        uiUploader.startUpload({
        	url: ROOT+'rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
                if(!$scope.exit.documents)
                	$scope.exit.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.exit.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.exit.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.exit.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
});
