app.controller('disbursementChecklistController',function($scope,$timeout,$state,$location, DealProcess,RedirectionFactory,NotificationMsg,uiUploader,ROOT){
	
	var dealProcessFactory = new DealProcess();
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	var getFoId = function(){
		var params = $location.search();
		if(params && params.foId){
			return params.foId;
		}
		return null;
	};
	
	$scope.dealId = getDealId();
	$scope.foId = getFoId();

	if($scope.dealId){
		dealProcessFactory.getCheckListParameters($scope.dealId).then(function(data){
			$scope.dealCheckListParameters = data ; 
		})
	}
	
		/** Edit link dropbox **/
			$scope.showEditLnk = true;
			$scope.editLink = function (){
				$scope.showEditLnk = !$scope.showEditLnk ;
			}
	
	$scope.disbursementChecklist = {};
	var checklistFields = ["signingCheckList","indexOriginals","mostRecentSignedAnnualAuditCheckList","scannedCopiesOfSignedAgreementsMentioned","bankStampOnShareholderLoanAgreement","originalLetterFromBank","fundOfficerBankVerifyBankAccountDetailsPhone","originalLetterFromShareholder","minutesOfExtraordinaryGeneralMeetingOfShareholders","minutesOfBoardOfDirectorsMeetings","specialReportOfAuditor","minutesOfBoardOfDirectorsMeetingShareholdersMeeting","documentShowingThatPreEmptiveRightClause","minutesOfBoardOfApprovingTheBondsPrefSharesIssue","copyOfMemorandumOrArticlesOfAssociationOfCompany","organizationalChartOrLegalStructureOfCompanyPrinted","ownershipStructureOfCompanyPrintedOnItsLetterhead","listOfDirectorsAndSignatories","copyOfMemorandumOrArticlesOfAssociationOfShareholder","organizationalChartOrLegalStructureOfShareholder","ownershipStructureOfShareholderPrintedOnItsLetterhead","originalCertifiedCopyOfCurrentValidPassport","applicableToSignatoriesLegalRepresentativesOfProjectCompany","originalCertifiedCopyOfCurrentValidPassportForDicrector","proofOfAddressRecentUtilityBillOrBankStatement","applicableToSignatoriesLegalRepresentatives","cpAttachedAsScheduleOneHaveBeenAllClearedListOfCPs","listOfCPs","isDisbursementAmountEqualToAmountApprovedByIC","disbursementSheetPrintedFromInformationSystemProvingPortfolio","didYouEnterTheCompanyAndDealDetailsOnTheIntranet","hasThereBeenAnyMaterialAdverseEvent","checkThatSecondOrSubsequentRoundInvestmentAmountIsCovered"];
	
	var initializeCheckList = function(){
		for(var i=0;i<checklistFields.length;i++){
			$scope.checklistElement = {
					"id":"",
					"comment":"",
					"response":""
			}
			$scope.disbursementChecklist[checklistFields[i]] = $scope.checklistElement;
			$scope.disbursementChecklist[checklistFields[i]].response = 'YES';
		}
	}
	initializeCheckList();
	
	$scope.loaderPage = false;
	
	$scope.save = function(){
		if($scope.foId){
			$scope.loaderPage = true;
			dealProcessFactory.postDisbursementChecklist($scope.foId, $scope.disbursementChecklist).then(function(data){
				$scope.loaderPage = false;
				$scope.disbursementChecklist = data ; 
				$timeout(function(){
					RedirectionFactory.redirectToAboutDeal($scope.dealId);
				},1500);
			})
		}else if($scope.dealId){
			$scope.loaderPage = true;
			dealProcessFactory.postDisbursementChecklist($scope.dealId, $scope.disbursementChecklist).then(function(data){
				$scope.loaderPage = false;
				$scope.disbursementChecklist = data ; 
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
                if(!$scope.disbursementChecklist.documents)
                	$scope.disbursementChecklist.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.disbursementChecklist.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.disbursementChecklist.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.disbursementChecklist.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
	
});