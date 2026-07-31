app.controller('addDocumentsController', function ($scope, $uibModalInstance,uiUploader,Investor,$timeout,investorId,ROOT){
	
	/**Initialization **/
	$scope.title = "Add documents";
	$scope.investor = {};
	var investorFactory = new Investor() ;
	investorFactory.getInvestor(investorId).then(function(data){
		$scope.investor = data;
	})
	
	/** Cancel **/
    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
    
    /**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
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
                if(!$scope.investor.documents)
                	$scope.investor.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.investor.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.investor.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.investor.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
    /** Save documents **/
	$scope.ok = function () {
		investorFactory.saveKycDocuments(investorId,$scope.investor.documents).then(function(data){
			$uibModalInstance.close(data);
		})
    };
    
   
})