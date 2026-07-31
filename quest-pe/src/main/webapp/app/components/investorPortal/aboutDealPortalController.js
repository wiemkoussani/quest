app.controller('aboutDealPortalController',function(ROOT,$scope,$window,Deal,$document,$timeout,uiUploader, $location,NotificationMsg,$uibModal,RedirectionPortalFactory){	
	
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
	
	$scope.investmentTypes = {COINV: 'Co Investment',INITIALINV: 'Initial Investment',CROSSINV: 'Cross Investment' };
	$scope.investmentTypesKeys = Object.keys($scope.investmentTypes);
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	var dealId = getDealId(); 

	$scope.deal= {icApproval:false, investmentType : undefined, dealQuality : undefined, probabilityOfClosing : undefined , currency : undefined,operationType: undefined, sourceType : undefined, seller: undefined , hasFollowOn: undefined} ; 
	var dealFactory = new Deal() ; 
	$scope.refresh = function(){
			
			if(dealId){
				dealFactory.getDealDetails(Number(dealId)).then(function(data){
					$scope.deal = data ; 
					if(data.seller)
						$scope.sellerListParameters.push(data.seller) ; 
					$scope.loaderPage = false ;
				})
			}
	}
	
	$scope.refresh();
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
});