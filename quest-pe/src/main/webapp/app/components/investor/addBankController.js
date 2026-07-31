app.controller('addBankController',function($scope,$uibModalInstance,$timeout,bankToEdit,$uibModal,investorId,uiUploader,$stateParams,Investor){
	
	/** Initialization **/
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	if(bankToEdit){
		$scope.title = "Edit bank account";
		$scope.bank = bankToEdit;
	}
	else{
		$scope.title = "Add bank account";
		$scope.bank = {};
	}
	
	var investorFactory = new Investor() ;
	investorFactory.getBankAccountParameters(investorId).then(function(data){
		$scope.bankParam = data ; 
	})
	
	
	/***	Cancel 	***/
	$scope.cancel = function(){
		$uibModalInstance.dismiss()
	}
	
	/***	to be draggable		***/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	$scope.save = function(){
		investorFactory.saveBankAccount(investorId,$scope.bank).then(function(data){
			$uibModalInstance.close(data);
		})
	}
	

 /***	Up loading files 	****/
    
    
	$scope.filesToUpload = [];
    $scope.uploadFiles = function() {
        uiUploader.startUpload({
            url: '/africinvest-erp/rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
                if(!$scope.bank.documents)
                	$scope.bank.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.bank.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.bank.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.bank.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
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
		        	var textToEdit = angular.copy($scope.bank[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.bank[field] = result;
		})
	}
})