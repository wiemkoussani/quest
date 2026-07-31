app.controller('addFieldsValueForStatusChangingController',function($scope,$uibModal,Deal, $uibModalInstance,$timeout,Deal,dealId,newStatus,AfricinvestEntity){
	
	/***	initialization	***/
	var dealFactory = new Deal() ;
	$scope.showEqLcy=true;
	$scope.showEqFcy=true;
	$scope.showQuasiEqLcy=true;
	$scope.showQuasiEqFcy=true;
	$scope.showLastLevelSector=true;
	$scope.showPercentage=true;
	$scope.status = newStatus;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	
	$scope.companyAndDeal = {};
 
	var africinvestEntityFactory = new AfricinvestEntity() ;

	
	if(dealId){
		dealFactory.getFieldsToValidate(dealId).then(function(data){
			$scope.companyAndDeal = data;
			if($scope.companyAndDeal.deal.eqLcy==0)
				$scope.showEqLcy=false;
			if($scope.companyAndDeal.deal.eqFcy==0)
				$scope.showEqFcy=false;
			if($scope.companyAndDeal.deal.quasiEqLcy==0)
				$scope.showQuasiEqLcy=false;
			if($scope.companyAndDeal.deal.quasiEqFcy==0)
				$scope.showQuasiEqFcy=false;
			$scope.validation = angular.copy(data);
		})
	}
	
	dealFactory.getFieldsToValidateParameters().then(function(data){
		$scope.companyAndDealParameters = data;
		
	})

	/** Initialization **/
	$scope.divideInput = false ;

	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal ={handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
    $scope.save = function(){
    	/** set 0 to null fields**/
    	if($scope.status==='SIGNING'){
//    	if(!$scope.companyAndDeal.deal.eqLcy)
//			$scope.companyAndDeal.deal.eqLcy=0;
//		if(!$scope.companyAndDeal.deal.eqFcy)
//			$scope.companyAndDeal.deal.eqFcy=0;
//		if(!$scope.companyAndDeal.deal.quasiEqLcy)
//			$scope.companyAndDeal.deal.quasiEqLcy=0;
//		if(!$scope.companyAndDeal.deal.quasiEqFcy)
//			$scope.companyAndDeal.deal.quasiEqFcy=0;
    	}
//		if(!$scope.companyAndDeal.company.turnover)
//			$scope.companyAndDeal.company.turnover=0;
		/** **/
		
    	if($scope.companyAndDeal.company.asOfDate && $scope.companyAndDeal.company.asOfDate.getTime){
    		$scope.companyAndDeal.company.asOfDate = $scope.companyAndDeal.company.asOfDate.getTime();
    	}
    	if($scope.companyAndDeal.deal.icApprovalDate && $scope.companyAndDeal.deal.icApprovalDate.getTime){
    		$scope.companyAndDeal.deal.icApprovalDate = $scope.companyAndDeal.deal.icApprovalDate.getTime();
    	}
    	dealFactory.saveFieldsToValidate($scope.companyAndDeal).then(function(data){
    		$uibModalInstance.close();
    	});
    }
  //***	refresh Auditors	****
    
    	$scope.auditorsParameters = [];
    	$scope.refreshAuditors = function(word){
    		$scope.auditorsParameters = [];
    		if(word){
    			$scope.showAuditorsSpinner = true;
    		africinvestEntityFactory.getFoundCompaniesOtherCompaniesContacts(word).then(function(data){
   				$scope.auditorsParameters = data ;
    				$scope.showAuditorsSpinner = false;
    			})
    		}
    	}
    
    	
    	$scope.addCompanyAndRefreshAuditors= function(){
    		var modalInstance = $uibModal.open({
    	        templateUrl: 'addOtherCompany.html',
    	        backdrop : false,
    	        windowClass: 'modal-1',
    	        controller : 'addOtherCompanyController',
    	    });
    		modalInstance.result.then(function(result){
    			if(result){
    				var addedCompany = {id:result.id, name:result.name, type:"OTHER_COMPANY"};
    				$scope.auditorsParameters.push(addedCompany);
    				$scope.company.auditors= addedCompany;
    		}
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
		        	var textToEdit = angular.copy($scope.companyAndDeal.deal[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			if (result.length != 0) 
			$scope.companyAndDeal.deal[field] = result;
		})
	}
	
});