app.controller('addAlertController',function($scope,$uibModalInstance,$timeout,$uibModal,AfricinvestEntity,Company,Portfolio,dealId, alertToEdit){
	
	/** Initialization **/
	$scope.title ="Add alert" ; 
	$scope.alert = {} ;
	var companyFactory = new Company() ; 
	var africinvestFactory = new AfricinvestEntity();
	var portfolioFactory = new Portfolio();
	companyFactory.getAlertParameters().then(function(data){
		$scope.alertParameters = data ; 
		if(alertToEdit){
			$scope.alert = alertToEdit ;  
			$scope.title ="Edit alert" ;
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
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal = {handle: ".modal-header", scroll:false } ;	
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);

	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	$scope.checkFundAndCompanyValidation =  function () {
		if($scope.alert.fund && $scope.alert.company){
			portfolioFactory.fundAndCompanyValidation($scope.alert.fund.id,$scope.alert.company.id).then(function(data){
				$scope.isDisabled = data.result;
			})
		}
	}
	/***	save 	***/
	$scope.save = function(){
		portfolioFactory.saveAlert($scope.alert).then(function(data){
			 $uibModalInstance.close(data) ; 
		})
	}
	
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.alert[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.alert[field] = result;
		})
	}
	
	
});