app.controller("profileKycController",function($scope,$uibModal,Investor,uiUploader,$timeout,ROOT,NotificationMsg){
	/**	Initialization **/
	$scope.kycToSave = {};
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	$scope.kycToSave.benificialOwners = [];
	$scope.kycToSave.usPerson = undefined;
	var investorFactory = new Investor();
	$scope.refreshGrid = function(page){
		investorFactory.getKyc ($scope.investorId,page).then(function(data){	
			$scope.kycToSave = data;
			$scope.data = $scope.kycToSave.benificialOwners;
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage){
						$scope.refreshGrid(newPage) 
					},
					itemsPerPage : 20
			}
			$scope.showGrid=true ;
			$scope.loaderPage = false;
		})
	}
	$scope.refreshGrid(1);
	$scope.beneficialOwnerGrid = false ;
	$scope.columnDefs = [
	                      {
	                        field: 'name.name',
	                        displayName: 'Name ',
		                    headerCellLabel : 'Name ',
		                    type : 'string',
		                    minWidth:'120'
	                      },
	                      {
	                    	field: 'owned',
			                headerCellLabel : '% Owned',
			                type : 'string', 
			                minWidth:'120'
	                      },
	                      {
	                    	field: 'usPerson',
				            headerCellLabel : 'US Person',
				            type : 'string',  
				            minWidth:'140'
	                      }
	                    ];
	$scope.data = [];
	$scope.beneficialOwnerGrid = true;
	
	$scope.options = {
						add : function () {
			     			$scope.addBeneficialOwner();
			     		},
			     		scrollable:true,
			     		title : "benificial owners",
			     		content : "benificial owner"
					 };
	
	$scope.addBeneficialOwner = function (entity) {
		var modalInstance = $uibModal.open({
			templateUrl: 'addBeneficialOwner.html',
			backdrop : false,
			windowClass: 'modal-1',
			controller : 'addBeneficialOwnerController',
			resolve : {
		        beneficialToEdit : function(){
		        	return angular.copy(entity);
		        },
		        investorId : function(){
		        	return $scope.investorId;
		        }
	        },
		});
		modalInstance.result.then(function(result){
			$scope.kycToSave.benificialOwners.push(result);
			$scope.data = $scope.kycToSave.benificialOwners;
			
		})
	};
	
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
                if(!$scope.kycToSave.documents)
                	$scope.kycToSave.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.kycToSave.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.kycToSave.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.kycToSave.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
	
	investorFactory.getKycParameters().then(function(data){
		$scope.params = data;
	})
	$scope.save = function(){
		investorFactory.saveKyc($scope.investorId,$scope.kycToSave).then(function(data){
		})
		NotificationMsg.successMsg('Success','KYC was saved successfully');
	}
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
		        	var textToEdit = angular.copy($scope.kycToSave[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.kycToSave[field] = result;
		})
	}
	
});