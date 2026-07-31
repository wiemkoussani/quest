app.controller('addFundController',function($scope,$uibModal,$window,$document,uibDateParser,$timeout,$rootScope,Fund,RedirectionFactory,AfricinvestEntity,NotificationMsg){

	/*********	Initialization	*******/
	$scope.showLastLevelCountry=true;
	var fund = new Fund();
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	var africinvestFactory = new AfricinvestEntity();
	$scope.fundParameters = {};
		$scope.fundToSave = {
				id : undefined,
				name: undefined,
				shortName : undefined,
				currency : undefined,
				address : undefined,
				incorporationNumber : undefined,
				firstClosingDate : undefined,
				lastClosingDate : undefined,
				fundStatus : undefined,
				fundType : undefined,
				fundRegion : undefined,
				legalForm : undefined,
				auditor : undefined,
				legalCounsel : undefined,
				administrator : undefined,
				linkToDocument : undefined,
				fundStructure : undefined,
				timeCommitmentKeyPerson : undefined,
				managementFees : undefined,
				hurdleRate : undefined,
				carriedInterestArrangement : undefined,
				offeringAndOrganizatianalExpenses : undefined,
				fundExpenses : undefined,
				fundTerm : undefined,
				riskManagement : undefined,
				investmentRange : undefined,
				investmentPeriodCriteria : undefined,
				targetCompanyProfile : undefined,
				coInvestmentPolicy : undefined,
				icComposition : [],
				acComposition : [],
				commitmentPeriod : undefined,
				followOnFunds : undefined,
				reporting : undefined,
				keyPerson : [],
				otherFund : [],
				legalRepresentative : [],
				placementAgent : [],
				observations : undefined,
				placementAgent : [],
		};
		$scope.fundToSave.firstClosingDate = (new Date()).setHours(0,0,0,0);
		$scope.fundToSave.lastClosingDate = (new Date()).setHours(0,0,0,0);
		$scope.showSpinner = [];
		$scope.showRowSpinner = [];
	/** get Fund Parameters **/
	fund.getFundParameters().then(function(data){
		$scope.fundParameters = data;
	});
	
	/** Add Row Fund Overlap **/
	$scope.addRowFund = function () {
		$scope.fundToSave.otherFund.push({
			'id' : '',
			'fund' : {},
			'description' : ''
	});
	}
	
	/** Edit link dropbox **/
	$scope.showEditLnk = true;
	$scope.editLink = function (){
		$scope.showEditLnk = !$scope.showEditLnk ;
	}
	/******/
	/**	refresh directorsParameters 	**/
	$scope.refreshContactsParameters = function(word,idx){
		if(word){
			$scope.showLegalRepresentativeLoader = true ;
			africinvestFactory.getFoundContactsUsers(word).then(function(data){
				$scope.legalRepresentative =[];
				$scope.legalRepresentative = data;
				$timeout(function(){
					$scope.showLegalRepresentativeLoader = false ;
				},1500);
			})
		}
	} 
	$scope.refreshOtherCompaniesContactsParameters = function(word,idx){
		if(word){
			$scope.showPlacementAgentLoader = true ;
			africinvestFactory.getFoundOtherCompaniesContacts(word).then(function(data){
				$scope.placementAgent =[];
				$scope.placementAgent = data;
				$timeout(function(){
					$scope.showPlacementAgentLoader = false ;
				},1500);
			})
		}
	} 
	$scope.addSummarizedContact=function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){ 
				var contact = {
						id : undefined,
						name : undefined
				}
				contact.id = result.id;
				contact.name = result.firstName+" "+result.lastName+"("+result.employedBy.name+")";
				if(field=="keyPerson")
					$scope.fundToSave.keyPersons.push(contact);
				else if(field=="legalRepresentative")
					$scope.fundToSave.legalRepresentative.push(contact);
				else if(field=="acComposition")
					$scope.fundToSave.acComposition.push(contact);
				else if(field=="icComposition")
					$scope.fundToSave.icComposition.push(contact);
				
				//$scope.contacts.push(result);
			}
		})
	}
	//***	refresh funds 	****
	$scope.funds =[];
	$scope.refreshFundParameters = function(word,idx){
		if(word){
			$scope.showRowSpinner[idx] = true ;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds =[];
				$scope.funds = data;
				$timeout(function(){
					$scope.showRowSpinner[idx] = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh Contact 	****
	$scope.refreshContactParameters = function(word,idx){
		$scope.contacts =[];
		if(word){
			$scope.showSpinner[idx] = true ;
			africinvestFactory.getFoundContactsUsers (word).then(function(data){
				$scope.contacts = data;
				$timeout(function(){
					$scope.showSpinner[idx] = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh Management company	****
	$scope.refreshManagementCompanyParameters = function(word){
		$scope.managementCompany =[];
		if(word){
			$scope.showSpinnerManagement = true ;
			africinvestFactory.getFoundInvestorsCompaniesOtherCompanies (word).then(function(data){
				$scope.managementCompany = data;
				$timeout(function(){
					$scope.showSpinnerManagement = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh Key person	****
	$scope.refreshKeyPersonParameters = function(word){
		$scope.keyPersons =[];
		if(word){
			$scope.showSpinnerKeyPerson = true ;
			africinvestFactory.getFoundContactsUsers (word).then(function(data){
				$scope.keyPersons = data;
				$timeout(function(){
					$scope.showSpinnerKeyPerson = false ;
				},1500);
			})
		}
	} 

	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 65 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 65 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	/** save Fund **/
	$scope.save = function(){
		fund.saveFund($scope.fundToSave).then(function(data){
			$rootScope.ShowSuccessNotification=true ; 
			RedirectionFactory.redirectToFundDetails(data);
		})
	}
	/******************************************************************************************************************************************	
	 * **************************************************************************************************
	 * ***************************************************************************************************************************************/
	$scope.getFundToSaveTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.fundToSave[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.fundToSave[field] = result;
		})
	}
	
	$scope.getRowTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy(field.description);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			field.description = result;
		})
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
		        	var textToEdit = angular.copy($scope.fundToSave[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
//			if(field=='fatcaDescription'){
//				$scope.isPristine=true;
//			}else{
				//$scope.isPristine=false;
				//}
				$scope.fundToSave[field] = result;
		})
	}

})