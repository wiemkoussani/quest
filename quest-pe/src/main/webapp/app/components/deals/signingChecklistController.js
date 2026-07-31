app.controller('signingChecklistController',function($scope,$timeout,$state,$location,DealProcess,RedirectionFactory,NotificationMsg,uiUploader,ROOT){
	
	var dealProcessFactory = new DealProcess();
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	
	/** Edit link dropbox **/
			$scope.showEditLnk = true;
			$scope.editLink = function (){
				$scope.showEditLnk = !$scope.showEditLnk ;
	}
			
	var checklistFields = ["complianceCheckList","ddRequestList","certificateOfIncorporation","certificateOfNonBankruptcy","bylaws",
		"shareholdersRegisterAndHistoryOfCapitalChanges","certificateOfGoodStanding","socialSecurityRegistration","taxRegistration",
		"customsCertificate","certificateFromAPI","existingShareholdersAgreement","regulatoryLicenses","minutesOfTheConstitutiveFirstShareholdersMeeting",
		"minutesOfOrdinaryGeneralMeetingsForTheLastTreeYears","minutesOfExtraordinaryGeneralMeetingsForTheLastTreeYears",
		"boardMinutesForTheLastTreeYears","materialCommercialAgreements","materialFinancingAgreement","signedAuditorsReportsForTheLastTreeYears",
		"externalLegalAndFinancialDDReport","nda","termSheetLetterOfIntent","investmentAgreement","shareholdersAgreement","shareSubscriptionAgreement",
		"shareholderLoanAgreement","sharePurchaseAgreement","assetsAndLiabilityGuaranteeIndemnityAgreement","putOptionAgreement",
		"sharePledgeAgreement","proxiesAndPowerOfAttorneyForSigningParties","otherImportantAgreement","legalOpinionCoveringRepatriationOfProceedsOfTheInvestment",
		"screeningMemo","investmentProposal","investmentCommitteeMinutesApprovingTheInvestment","investmentDecisionAndAuthorization",
		"minutesOfTheBoardOfDirectorsOfTheFund","approvalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest","emailOfApprovalOfLegalDepartmentOnfinalWordVersions",
		"conformityWithTermSheetAndICApproval","eAndSQuestionnaireAndDDReport","certificateOfCapitalImportationForEachDisbursement",
		"otherRegulatoryAuthorizations","certificateOfIncorporationPostInvestment","bylawsArticlesOfAssociationPostInvestment",
		"shareholdersRegistryAndLedgerPostInvestment","listOfBoardMeetingsAndShareholdersMeetingsForThePreviousYear","minutesBoardOfDirectorsMeetingsForThePreviousYear",
		"extraordinaryAndOrdinaryShareholdersForThePreviousYear","materialCorrespondenceWithTheSponsorCompanyRegulatory","materialCommercialContractsPostInvestment",
		"materialAcquisitionsAndGroupRestructuringPostInvestment","auditedAnnualFinancialStatementsAndAuditorsReport","newSubsidiariesCreated",
		"integrityDueDiligenceQuestionnaire","riskAssessment","harmfulTaxRegime","corporateGovernanceQuestionnaire","cppQuestionnaire","esgDDReport",
		"kycFormForALegalEntity","copyOfTheMemorandumOrArticlesOfAssociationOfTheCompany","copyOfTheLatestAuditedReport","theOwnershipStructureOfTheCompanySigned",
		"aChartThatDescribesTheLegalStructureOfTheProject","certificateOfIncorporationOfEachLegalEntityHolding","copyOfTheWrittenAuthorization",
		"theUltimateBeneficiaryOwners","theLegalRepresentatives","esgRequirementsAnnex"];
	
	if($scope.dealId){
		dealProcessFactory.getCheckListParameters($scope.dealId).then(function(data){
			$scope.dealCheckListParameters = data ; 
		})
	}
	
	$scope.sigingCheckList = {} ;
	var initializeCheckList = function(){
		for(var i=0;i<checklistFields.length;i++){
			$scope.checklistElement = {
					"id":"",
					"comment":"",
					"response":""
			}
			$scope.sigingCheckList[checklistFields[i]] = $scope.checklistElement;
			$scope.sigingCheckList[checklistFields[i]].response = 'YES';
		}
	}
	initializeCheckList();
	
	$scope.loaderPage = false ; 
	
	$scope.save=function(){
		if($scope.dealId){
			$scope.loaderPage = true; 
			dealProcessFactory.postSigingCheckList($scope.dealId,$scope.sigingCheckList).then(function(data){
				$scope.loaderPage = false;
				$scope.sigingCheckList = data ; 
				NotificationMsg.successMsg('Success','The request of deal status changement has been successfully saved');
				$timeout(function(){
					RedirectionFactory.redirectToAboutDeal($scope.dealId);
				},1500)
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
                if(!$scope.sigingCheckList.documents)
                	$scope.sigingCheckList.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.sigingCheckList.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.sigingCheckList.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.sigingCheckList.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
	
});