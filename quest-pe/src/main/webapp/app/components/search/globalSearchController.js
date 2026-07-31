app.controller('globalSearchController',function($scope,$timeout,$window,$document,GlobalSearch,$location,RedirectionFactory){
	
	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 67 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 67 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	/** Get word Url Params**/
	$scope.getWord = function(){
		var params = $location.search();
		if(params && params.word){
			return params.word;
		}
		return null;
	};
	
//	$scope.goToContactDetails = function(entity){
//		console.log(entity);
//		RedirectionFactory.
//		
//	};
	
	var globalSearch = new GlobalSearch();
	$scope.word = $scope.getWord();
	
	
	globalSearch.getGlobalSearch($scope.word,false).then(function(data){
		$scope.results = data;
	})
		
	$scope.contactDetails = function (result){
		RedirectionFactory.redirectToContactDetails(result);
	};
		
	$scope.investorDetails = function (result){
		RedirectionFactory.redirectToInvestorDetails(result);
	};
		
	$scope.fundDetails = function (result){
		RedirectionFactory.redirectToFundDetails(result);
	};
		
	$scope.fundRaisingDetails = function (result){
		RedirectionFactory.redirectToFundRaisingDetails(result.fund.id,result.id);
	};
		
	$scope.aboutTheDeal = function (result){
		RedirectionFactory.redirectToAboutTheDeal(result.id);
	};

});
