app.controller('aboutDealController',function(ROOT,$scope,$window,$document,$timeout,uiUploader,Deal, $location,NotificationMsg,AfricinvestEntity,$uibModal,RedirectionFactory,DealProcess){	
	
	var DealStatusEnum={
			IDENTIFIED : 0, 
			SCREENING_COMMITTEE : 1,
			TERM_SHEET:2,
			DUE_DILIGENCE:3,
			SIGNING : 4,
			IN_PORTFOLIO:5,
			EXITED :6, 
			ON_HOLD:7,
			DEAD:8
	} ; 
	
	var popupTypesEnum = {
		WARNING : 0,
		CONFIRMATION : 1
	};
	
	$scope.sreening = false;
	$scope.termsheet = false;
	$scope.duediligence = false;
	$scope.signing = false;
	
	$scope.investmentTypes = {COINV: 'Co Investment',INITIALINV: 'Initial Investment',CROSSINV: 'Cross Investment' };
	$scope.investmentTypesKeys = Object.keys($scope.investmentTypes);
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	$scope.spvUrl=ROOT+"rest/erp/portfolio/portfolioIndex.html#/spv/profile?id=";
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	var dealId = getDealId(); 
	
	$scope.deal= {icApproval:false, investmentType : undefined, dealQuality : undefined, hotDeal : undefined , currency : undefined,operationType: undefined, sourceType : undefined, sellers: [] , hasFollowOn: undefined} ; 
	var dealFactory = new Deal() ; 
	var dealProcessFactory = new DealProcess() ; 
	var africinvestEntityFactory = new AfricinvestEntity() ;
	$scope.loaderPage = true ;
	
	$scope.refresh = function(){
		dealFactory.getDealParameters().then(function(data){
			$scope.dealParameters = data ;
			if(dealId){
				dealFactory.getDealDetails(Number(dealId)).then(function(data){
					$scope.deal = data ; 
					if(data.sellers)
						$scope.sellerListParameters.push(data.sellers) ; 
					$scope.loaderPage = false ;
				})
			}
		});
	}
	
	$scope.refresh();
	
	/****  Show Follow On ****/
	$scope.showFollowOn = function () {
		$scope.deal.hasFollowOn = !$scope.deal.hasFollowOn;
		$scope.deal.followOnDeal = {};
	}
	/***	add  Contact	***/
	$scope.addContact=function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	        resolve : {
	        	company : function(){
	        		return null;
		        }
	        }
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				var contact={
						name : result.firstName+' '+result.lastName,
						id : result.id,
						type : 'CONTACT'
				};
				$scope.deal.sellers.push( contact);
				$scope.sellerListParameters.push(contact);
			}
		})
	}
	/***	add Company 	***/
	$scope.addCompany = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	      });
		modalInstance.result.then(function(result){
			if(result){
				var addedCompany = {id:result.id, name:result.name, type:"OTHER_COMPANY"};
				$scope.deal.sellers.push(addedCompany);
			}
		})
    }
	
	/******	refresh seller list parameters ****/
	$scope.sellerListParameters = [] ; 
	$scope.refreshSellerParameters = function(word){
		$scope.sellerListParameters = [];
		if(word){
			$scope.showSellerSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.sellerListParameters= data ;
				$timeout(function(){					
					$scope.showSellerSpinner = false ;
				},700);
			})
		}
	}
	
	/****	Scroll betwen accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 73 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 73 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	
	$scope.selectInvestmentType = function(item, secondInvestmentEntity) {
		if ((item  == "COINV" || item == "CROSSINV") &&  secondInvestmentEntity!= null){
    			$scope.dividedInputs = true;
		}
		else{
			$scope.dividedInputs = false ;
			$scope.deal.secondInvestmentEntity = null;
		}
	};
	
	$scope.$watch('deal.secondInvestmentEntity', function(value){
		$scope.selectInvestmentType($scope.deal.investmentType, value);
	});
	
	$scope.$on('reasonOfRejectionEdited', function(event,data){
		console.log(data);
		$scope.deal.reasonOfRejection = data.reasonOfRejection;
		$scope.deal.onHold = data.onHold;
	});
	
	
	
	
	/** Edit link dropbox **/
	$scope.showEditLnk = true;
	$scope.editLink = function (){
		$scope.showEditLnk = !$scope.showEditLnk ;
	}
	/************************************************************************************************************************/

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
                if(!$scope.deal.documents)
                	$scope.deal.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.deal.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.deal.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.deal.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
	
	/**************************************************/
	/****	Save 	****/
	$scope.save = function(){
		$scope.loaderPage = true ;
		dealFactory.saveDealDetails(dealId, $scope.deal).then(function(data){
			$scope.deal = data;
    		$scope.loaderPage = false ;
    		NotificationMsg.successMsg('Success','Deal details are successfully saved');
    	});
	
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
		        	var textToEdit = angular.copy($scope.deal[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.deal[field] = result;
		})
	}
	
	$scope.getFollowOnDealTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.deal.followOnDeal[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.deal.followOnDeal[field] = result;
		})
	}
	
	$scope.print = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'disbursementSheetAttachement.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'disbursementSheetAttachementController',
	      });
		modalInstance.result.then(function(result){
			dealFactory.printDisbursementSheet($scope.dealId,result).then(function(data){
				var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
			});
		})
	}
});