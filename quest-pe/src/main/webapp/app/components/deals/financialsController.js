app.controller('financialsController', function($scope,Company,$timeout,$uibModal,RedirectionFactory,uiUploader,ROOT){
	/***	initialize grid	Contacts ***/
	var companyFactory = new Company();
	$scope.dealId = $scope.getId();
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	
	$scope.columnDefs = [
	{
		field: 'financialSector.value',
		displayName:'Financial Sector',
	    headerCellLabel : 'Financial Sector',
	    type : 'string',
	    minWidth:'130'
	},
	{
		field: 'financialStatus.value',
		displayName:'Status',
	    headerCellLabel : 'Status',
	    type : 'string',
	    minWidth:'100'
	},
	{
		field: 'consolidated',
	    headerCellLabel : 'Consolidated',
	    type: 'string', 
	    cellTemplate : '<span class="glyphicon center-item" ng-class="{\'glyphicon-ok\': row.entity[col.field],\'glyphicon-remove\': !row.entity[col.field]}">'+
		   '</span>',
	    minWidth:'120'
	},
	{
		field: 'financialType.value',
		displayName:'Type',
	    headerCellLabel : 'Type',
	    type : 'string',
	    minWidth:'110'
	},
	{
		field: 'year',
	    headerCellLabel : 'Year',
	    type : 'string',
	    minWidth:'100'
	},
	{
		field: 'currency.name',
		displayName:'Currency',
	    headerCellLabel : 'Currency',
	    type : 'string',
	    minWidth:'100'
	}
	];
		
	$scope.options = { 
			edit : function(entity){
				RedirectionFactory.redirectToEditFinancialPage($scope.dealId,entity.id);
			},
			remove : function(row){
				var message="Do you really want to delete this Financial ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
    				resolve :{
    					message:function(){
    						return message;
    					},
    					popupType: function(){
    						return popupType;
    					},
    				}
    			});
    			modalInstance.result.then(function(){
    				companyFactory.removeFinancial(row.id).then(function(data){
    				$scope.loaderPage = true ;
    				$scope.showGrid = false ;
    				companyFactory.getDealCompanyFinancials($scope.dealId).then(function(data){
    					$scope.data = data;

    					$scope.showGrid=true ;
    					$scope.loaderPage = false ;
    									
    				},function(error){
    					console.log(error);
    				});
    				
    				//$scope.refresh($scope.currentPage) ;
    				})
    			})
				
			},
			add : function () {
				$scope.add(); 
			},
			scrollable:true,
			title : "financials",
			content : "financial" 
	};
	
	
	$scope.loaderPage = true ;
	$scope.showGrid=false ;
	
	companyFactory.getDealCompanyFinancials($scope.dealId).then(function(data){
		$scope.data = data;

		$scope.showGrid=true ;
		$scope.loaderPage = false ;
						
	},function(error){
		console.log(error);
	});
					
	
	/** Add Financial Modal **/
	$scope.add = function(){
		RedirectionFactory.redirectToAddFinancialPage($scope.dealId);
	}
	/**************************************		File uploading 	***********************************************/
	 $scope.filesToUpload = [];
	 $scope.uploadedFile = undefined ; 
	 
	 $scope.uploadFiles = function() {
	        uiUploader.startUpload({
	            url: ROOT+'rest/erp/financials/sendFileToImportService',
	            concurrency: 2,
	            onProgress: function(file) {
	                $scope.$apply();
	            },
	            onCompleted: function(file, response) {
//	                if(!$scope.company.documents)
//	                	$scope.company.documents=[];
//	                file.documentDto = JSON.parse(response);
//	                $scope.company.documents.push(JSON.parse(response));
//	            	console.log(file);
//	            	$scope.uploadedFile = JSON.parse(response)
//	            	console.log($scope.uploadedFile) ;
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
	    
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
	    
	    $scope.requestPage = function (dirPage) {
	    	$scope.$broadcast('paginate',dirPage);
	    }
	    
	    /***	add Contacts From CSV file	***/
//	    $scope.addContactsFromCSVfile=function(){
//	    	console.log($scope.uploadedFile) ;
//	    	$scope.uploadedFile = undefined ; 
//	    	$scope.filesToUpload = [];
//	    	if($scope.uploadedFile){
//	    		contactFactory.addContactsFromCSVFile($scope.uploadedFile.id).then(function(data){
//	    			console.log('success') ;
//	    		})
//	    	}
//	    }
	    
});