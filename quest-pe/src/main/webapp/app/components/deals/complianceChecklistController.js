app.controller('complianceChecklistController',function($scope,$timeout,$state,$location,DealProcess,NotificationMsg,$uibModal,RedirectionFactory,uiUploader,ROOT){
	
	/**Initialization**/
	$scope.kycRisk = ["HIGH","MEDIUM","LOW"];
	$scope.environmentalClassification = ["A","B","C","FI"];
	$scope.governanceClassification = ["MINIMUM","GOOD_PRACTICE","BEST_PRACTICE"];
	
	$scope.clearance = ["NOT_REQUIRED","INITIAL_CLEARANCE","FINAL_CLEARANCE","REJECTION"]
	
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	var dealProcessFactory = new DealProcess();
	
	/*** get deal id	***/
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	/** Edit link dropbox **/
		$scope.showEditLnk = true;
		$scope.editLink = function (){
			$scope.showEditLnk = !$scope.showEditLnk ;
		}
		
	$scope.dealId = getDealId(); 
	
	if($scope.dealId){
		dealProcessFactory.getCheckListParameters($scope.dealId).then(function(data){
			$scope.dealCheckListParameters = data ; 
		})
	}

	$scope.complianceCheckList={};
	var checklistFields = ["conflictsOfInterestsWithOtherFundsUnderManagement","conflictsOfInterestsWithOtherInvesteeCompanies","conflictsOfInterestsWithMembersOfTheStaff","conflictsOfInterestsWithLPsOfFundsUnderManagement","conflictsOfInterestsWithOther","wasAnInternetResearchMade","wasWorldComplianceResearchMade","complianceRiskAssessmentWithReputationOfSponsors","complianceRiskAssessmentWithReputationOfManagers","complianceRiskAssessmentWithProperIdentification","complianceRiskAssessmentWithExistenceOfPEP","complianceRiskAssessmentWithOther"];
	
	var initializeCheckList = function(){
		for(var i=0;i<checklistFields.length;i++){
			$scope.checklistElement = {
					"id":"",
					"comment":"",
					"response":""
			}
			$scope.complianceCheckList[checklistFields[i]] = $scope.checklistElement;
			$scope.complianceCheckList[checklistFields[i]].response = 'YES';
		}
	}
	initializeCheckList();
	
	$scope.loaderPage = false;
	/****	save 	*****/
	$scope.save=function(){
		if($scope.dealId){
			$scope.loaderPage = true;
			dealProcessFactory.postComplianceCheckList($scope.dealId,$scope.complianceCheckList).then(function(data){
				$scope.loaderPage = false;
				$scope.complianceCheckList = data ; 
				NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
				$timeout(function(){
					RedirectionFactory.redirectToAboutDeal($scope.dealId);
				},1500);
			}) 
			
		}
	}
	
	 $scope.getTextEditor = function(field){
			var modalInstance = $uibModal.open({
		        templateUrl: 'froalaTextEditor.html',
		        backdrop : false,
		        windowClass: 'modal-1',
		        controller : 'froalaTextEditorController',
		        resolve : {
		        	text: function(){
			        	var textToEdit = angular.copy($scope.complianceCheckList[field]);
			        	return textToEdit;
			        }
		        },
		      });
			modalInstance.result.then(function(result){
				$scope.complianceCheckList[field] = result;
			})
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
	                if(!$scope.complianceCheckList.documents)
	                	$scope.complianceCheckList.documents=[];
	                file.documentDto = JSON.parse(response);
	                $scope.complianceCheckList.documents.push(JSON.parse(response));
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
	    	var filtredArray = $scope.complianceCheckList.documents.filter(function(item){
	    		if (item.id != documentId)
	    		 return  item;
	    	});
	    	 $scope.complianceCheckList.documents = filtredArray;
	    }
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
	
});