app.controller('addReceivableController',function($scope,$uibModalInstance,$uibModal,$timeout,AfricinvestEntity,Portfolio, Company, dealId,receivableToEdit){

	$scope.title = "Add receivable" ;
	
	$scope.receivable = {paid : false, validated : false} ;
	
	var companyFactory = new Company() ;  
	var africinvestFactory = new AfricinvestEntity();
	var portfolioFactory = new Portfolio();
	companyFactory.getReceivableParameters().then(function(data){
		$scope.receivableParameters= data ; 
		
		if(receivableToEdit){
			$scope.receivable = receivableToEdit ;
			$scope.title = "Edit receivable" ;
			$scope.isDisabled = true;
		}
	})
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	//***	refresh Company 	****
	$scope.refreshCompanyParameters = function(word){
		$scope.companies =[];
		if(word){
			$scope.showSpinnerCompany = true ;
			africinvestFactory.getFoundCompanies(word).then(function(data){
				$scope.companies = data;
				$timeout(function(){
					$scope.showSpinnerCompany = false ;
				},1500);
			})
		}
	} 
	
	$scope.checkFundAndCompanyValidation =  function () {
		if($scope.receivable.fund && $scope.receivable.company){
			portfolioFactory.fundAndCompanyValidation($scope.receivable.fund.id,$scope.receivable.company.id).then(function(data){
				$scope.isDisabled = data.result;
			})
		}
	}
	
	/**	date picker**/
	$scope.changeModelDateInvoice = function(date){
		  $scope.receivable.dateInvoice = date ;
	}
	
	/***	Save	***/
	$scope.save = function(){
		portfolioFactory.saveReceivable($scope.receivable).then(function(data){
			 $uibModalInstance.close(data) ;
		})
	}
	
	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;	
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
    
    $scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.receivable[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.receivable[field] = result;
		})
	}
});