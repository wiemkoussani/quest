app.controller("addSpvFinancialsController",function (ROOT,$scope,$state,$timeout,$location,uiUploader,SPV,AfricinvestEntity,NotificationMsg,RedirectionFactory) {	
	var spvFactory = new SPV();
	$scope.spv = {};
	var africinvestFactory = new AfricinvestEntity();
	var getSpvId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	var spvId = getSpvId(); 
	$scope.idFinancial =  $scope.getFinancialId();
	
	/** get spv Parameters **/
	spvFactory.getSPVParameters().then(function(data){
		$scope.spvParameters = data;
	});
	
	$scope.financialToSave={};
	spvFactory.getFinancialsList(spvId).then(function(data){
		console.log("List financials=>",data);
	});
	if($scope.idFinancial != null){
		spvFactory.getFinancialById($scope.idFinancial).then(function(data){
			$scope.financialToSave = data;
		});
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
                if(!$scope.financialToSave.documents)
                	$scope.financialToSave.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.financialToSave.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.financialToSave.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.financialToSave.documents = filtredArray;

    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
	/**************************************************/	
    $scope.save = function(){
		$scope.loaderPage = true ;
		spvFactory.saveFinancial($scope.spvId, $scope.financialToSave).then(function(data){
			$scope.financialToSave = data;
    		$scope.loaderPage = false ;
    		NotificationMsg.successMsg('Success','Spv details are successfully saved');
    		RedirectionFactory.redirectToEditSpvFinancialPage(spvId,data.id);
    	});
    }

	


});