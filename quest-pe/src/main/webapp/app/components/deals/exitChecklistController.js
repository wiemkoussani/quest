app.controller('exitChecklistController',function($scope,$state,$location,DealProcess,NotificationMsg,RedirectionFactory,$timeout,uiUploader,ROOT){
	
	var dealProcessFactory = new DealProcess();
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	
	if($scope.dealId){
		dealProcessFactory.getCheckListParameters($scope.dealId).then(function(data){
			$scope.dealCheckListParameters = data ; 
		})
	}
	
	$scope.exitChecklist = {} ;
	var checklistFields = ["signedAndClearedSigningCheckList","signedAndClearedDisbursementCheckList","signedPreviousAuditCheckList","indexOfFiledPaperOriginals","exitTermSheetLetterOfIntent","exitAgreement","letterOfResignationFromTheBoard","terminationLetterForShareholdersAgreement","externalLegalAndFinancialDDReport","legalOpinion","signedInvestmentCommitteeMinutesApprovingTheExit","signedMinutesOfBoardOfDirectorsOfFundApprovingTheExit","approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest","approvalOfLegalDepartmentOnFinalWordVersions","kycAndComplianceCheckListOnTheBuyerOfOurShares","copyOfMemorandumOrArticlesOfAssociationOfBuyer","organizationalChartOrLegalStructureOfBuyer","ownershipStructureOfBuyerPrintedOnItsLetterhead","originalCertifiedCopyOfCurrentValidPassport","proofOfAddressRecentUtilityBillOrBankStatement"];
	
	var initializeCheckList = function(){
		for(var i=0;i<checklistFields.length;i++){
			$scope.checklistElement = {
					"id":"",
					"comment":"",
					"response":""
			}
			$scope.exitChecklist[checklistFields[i]] = $scope.checklistElement;
			$scope.exitChecklist[checklistFields[i]].response = 'YES';
		}
	}
	initializeCheckList();
	
	/***	add conditions precident	****/
	$scope.addConditionsPrecedent = function(){
		if($scope.newConditionsPrecedent){
			if(!$scope.exitChecklist.conditionsPrecedent)
				$scope.exitChecklist.conditionsPrecedent=[] ; 
			$scope.exitChecklist.conditionsPrecedent.push($scope.newConditionsPrecedent);
			$scope.newConditionsPrecedent = undefined ; 
		}
	}
	/** Edit link dropbox **/
	$scope.showEditLnk = true;
	$scope.editLink = function (){
		$scope.showEditLnk = !$scope.showEditLnk ;
	}
	
	/****	add condition subsequent	****/
	$scope.addConditionsSubsequent = function(){
		if($scope.newConditionsSubsequent){
			if(!$scope.exitChecklist.conditionsSubsequent)
				$scope.exitChecklist.conditionsSubsequent = [] ;
			$scope.exitChecklist.conditionsSubsequent.push($scope.newConditionsSubsequent) ; 
			$scope.newConditionsSubsequent = undefined ; 
		}
	}
	
	/***	add earn out	***/
	$scope.addEarnOut = function(){
		if($scope.newEarnOut){
			if(!$scope.exitChecklist.earnOut)
				$scope.exitChecklist.earnOut = [] ; 
			$scope.exitChecklist.earnOut.push($scope.newEarnOut) ; 
			$scope.newEarnOut = undefined ; 
		}
	}
	
	$scope.loaderPage = false;
	$scope.save = function(){
		if($scope.dealId){
			$scope.loaderPage = true;
			dealProcessFactory.postExitCheckList($scope.dealId,$scope.exitChecklist).then(function(data){
				$scope.loaderPage = false;
				$scope.exitChecklist = data;
				NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
				$timeout(function(){
					RedirectionFactory.redirectToAboutDeal($scope.dealId);
				},1500);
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
                if(!$scope.exitChecklist.documents)
                	$scope.exitChecklist.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.exitChecklist.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.exitChecklist.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.exitChecklist.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
	
});