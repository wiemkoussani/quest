app.controller('addFinancialController',function(ROOT,uiUploader,$scope,Company,Financial,$window,$document,$timeout,NotificationMsg,RedirectionFactory, $uibModal){
	/** Initialization **/
	var financialFactory = new Financial();
	var companyFactory = new Company();
	$scope.dealId = $scope.getId();
	$scope.isClassic = false;
	$scope.idFinancial =  $scope.getFinancialId();
	$scope.financials = {};
	$scope.financials.consolidated = false;
	companyFactory.getFinancialAndImpactParameters($scope.dealId).then(function(data){
		$scope.financialParameters = data;
		$scope.financials.financialSector = $scope.financialParameters.financialSector; 
	})
	$scope.disabled = false;
	$scope.years  = [];
	$scope.getYears = function(){
		var year = 2027;
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.setYearNavigation=function(data){
		if(data.previousFinancialId!=data.id){
			$scope.hasPrev=true;
		}
		else 
			$scope.hasPrev=false;
		if(data.nextFinancialId!=data.id){
			$scope.hasNext=true;
		}
		else 
			$scope.hasNext=false;
	}
	$scope.getYears(); 
	
	
	if($scope.idFinancial != null){
		$scope.loaderPage = true ; 
		financialFactory.getFinancialById($scope.idFinancial).then(function(data){
			$scope.financials = data;
			$scope.setYearNavigation(data);
			$scope.originalFinancial = data;
			$scope.changeTemplate($scope.financials.financialSector.value,$scope.financials.financialType.reduced);
			if($scope.financials.financialSector.value.toLowerCase()  == 'banking'){
				financialFactory.getFinancialBankingById($scope.idFinancial).then(function(data){
					$scope.financials = data;
					$scope.disabled = ($scope.financials.period == 'Annual');
					$scope.loaderPage = false ;
				})
			}else if($scope.financials.financialSector.value.toLowerCase()  == 'insurance'){
				financialFactory.getFinancialInsuranceById($scope.idFinancial).then(function(data){
					$scope.financials = data;
					$scope.disabled = ($scope.financials.period == 'Annual');
					$scope.loaderPage = false ;
				})
			}else if($scope.financials.financialSector.value.toLowerCase()  == 'classic'){
				financialFactory.getFinancialClassicById($scope.idFinancial).then(function(data){
					$scope.financials = data;
					$scope.disabled = ($scope.financials.period == 'Annual');
					$scope.loaderPage = false ;
				})
			}
			$scope.originalFinancial = $scope.financials;
		})
	}
	
	$scope.changeModel = function(year) {
		$scope.financials.year = year ;
	}
	
	$scope.isDisabled = function(period) {
		$scope.disabled = (period == 'Annual');
		$scope.financials.quarter = undefined ;
	}
	
	$scope.changeTemplate = function(sector,form) {
		if(sector){
		if(sector.toLowerCase() == 'banking'){
			$scope.isClassic = false;
			$scope.template = "financialBanking.html" ;
			$scope.header = "bankingHeader.html";
		}
		else if(sector.toLowerCase() == 'insurance'){
			$scope.isClassic = false;
			$scope.template = 'financialInsurance.html' ;
			$scope.header = "insuranceHeader.html";
		}
		else if(sector.toLowerCase() == 'classic'){
			$scope.isClassic = true;
			if(form){
				$scope.template = 'ReducedFinancialClassic.html' ;
				$scope.header = "classicHeader.html";
			}else{
				$scope.template = 'classicFinancials.html' ;
				$scope.header = "classicHeader.html";
			}
		}
		}
	}
	
	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 78 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 78 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	$scope.refresh = function(entity){
		RedirectionFactory.redirectToEditFinancialPage($scope.dealId,entity.id);
	}
	
	$scope.disabled = ($scope.financials.quarter == 'Annual');
	
	$scope.save = function(){
		var exist=false;
		if(!$scope.originalFinancial || $scope.originalFinancial.year!=$scope.financials.year || $scope.originalFinancial.financialType.id!=$scope.financials.financialType.id ){
			financialFactory.checkIfFinancialExist($scope.dealId, $scope.financials.financialType.id,$scope.financials.year).then(function(data){
				exist=data.result;
				if(exist){
					var message="Financial already exist !";
					var modalInstance = $uibModal.open({
				        templateUrl: 'alertAddImpact.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        controller : 'alertAddImpactController',
				        resolve :{
	    					message:function(){
	    						return message;
	    					},
	    				}
				     });
					modalInstance.result.then(function(result){
						if(result == true){
							return;
						}
					})
				}else{
					$scope.saveFinancial();
					}
				});
			}else{
			$scope.saveFinancial();
			}
		}
	
	/******************************************************************************************************************************************	
	 * **************************************************************************************************
	 * ***************************************************************************************************************************************/
	
	$scope.saveFinancial=function(){
		$scope.loaderPage = true ;
		if($scope.financials.financialSector.value.toLowerCase()  == 'banking'){
			companyFactory.saveFinancialBanking($scope.dealId,$scope.financials).then(function(data){
				$scope.financials = data;
				$scope.idFinancial=data.id;
				$scope.setYearNavigation(data);
				$scope.refresh(data);
				NotificationMsg.successMsg('Success','Financial Banking was successfully saved');
				$scope.loaderPage = false ;
			})
		}else if($scope.financials.financialSector.value.toLowerCase()  == 'insurance'){
			companyFactory.saveFinancialInsurance($scope.dealId,$scope.financials).then(function(data){
				$scope.financials = data;
				$scope.idFinancial=data.id;
				$scope.setYearNavigation(data);
				$scope.refresh(data);
				NotificationMsg.successMsg('Success','Financial Insurance was successfully saved');
				$scope.loaderPage = false ;
			})
		}else if($scope.financials.financialSector.value.toLowerCase()  == 'classic'){
			companyFactory.saveFinancialClassic($scope.dealId,$scope.financials).then(function(data){
				$scope.financials = data;
				$scope.idFinancial=data.id;
				$scope.setYearNavigation(data);
				$scope.refresh(data);
				NotificationMsg.successMsg('Success','Classic Financial was successfully saved');
				$scope.loaderPage = false ;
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
		        	var textToEdit = angular.copy($scope.financials[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.financials[field] = result;
		})
	}
	
	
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
                if(!$scope.financials.documents)
                	$scope.financials.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.financials.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.financials.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.financials.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
    $scope.previousFinancial=function(){
		financialFactory.getFinancialById($scope.idFinancial).then(function(data) {			
			RedirectionFactory.redirectToEditFinancialPage($scope.dealId, data.previousFinancialId);	
			window.location.reload();
		});
	}
	$scope.nextFinancial=function(){
		financialFactory.getFinancialById($scope.idFinancial).then(function(data) {
			RedirectionFactory.redirectToEditFinancialPage($scope.dealId, data.nextFinancialId);	
			window.location.reload();
		});
	}
    
});
