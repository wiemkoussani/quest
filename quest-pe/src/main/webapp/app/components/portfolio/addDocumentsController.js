app.controller('addDocumentsController', function ($scope, $uibModalInstance,SPV,uiUploader,$timeout,ROOT,id){
	
	/**Initialization **/
	var spvFactory = new SPV();
	
	$scope.title = "Add documents";
	$scope.spv = {};
    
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
        	url: ROOT+'rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
                if(!$scope.spv.documents)
                	$scope.spv.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.spv.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.spv.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.spv.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
    $scope.ok = function(){
	 //return $scope.spv.documents ;
	 $uibModalInstance.close($scope.spv.documents);
	}
	
    
   
})