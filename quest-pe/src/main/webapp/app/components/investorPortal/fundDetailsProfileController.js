app.controller("fundDetailsProfileController",function($scope,$window,$document,$uibModal,$timeout,$stateParams,Fund,NotificationMsg){
	/*********	Initialization	*******/
	
	/** Date Picker **/
	$scope.dateOptions = {
		showWeeks:false
	};
	
	var fund = new Fund();
	
	
	$scope.fundParameters = {};
	$scope.fundToSave = {};
	$scope.showSpinner = [];
	
	fund.getFundParameters().then(function(data){
		$scope.fundParameters = data;
	});
		fund.getFund(Number($scope.fundId())).then (function(data){
				$scope.fundToSave = data;
		});
		$scope.fundToSave = {};
		$scope.fundToSave.keyPerson = [];
		$scope.fundToSave.legalRepresentative = [];
		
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
	
})