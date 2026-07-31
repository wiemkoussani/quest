app.directive('searchAutocomplete', function(){
    return {
      restrict: 'E',
      scope: {
    	  searchResults: '=',
    	  keyword: '=',
    	  search : '&'
      },
      transclude: true,
      controller : function ($scope,RedirectionFactory,$timeout) {

    	$scope.contactDetails = function (result){
    		RedirectionFactory.redirectToContactDetails(result);
    		$timeout(function(){
				location.reload();
			},500)
    	};
    			
    	$scope.investorDetails = function (result){
    		RedirectionFactory.redirectToInvestorDetails(result);
    		$timeout(function(){
    			location.reload();
    		},500)
    	};
    			
    	$scope.fundDetails = function (result){
    		RedirectionFactory.redirectToFundDetails(result);
    		$timeout(function(){
				location.reload();
			},500)
    	};
    	
    	$scope.fundRaisingDetails = function (result){
    		RedirectionFactory.redirectToFundRaisingDetails(result.fund.id,result.id);
    		$timeout(function(){
				location.reload();
			},500)
    	};
    	
    	$scope.aboutTheDeal = function (result){
    		RedirectionFactory.redirectToAboutTheDeal(result.id);
    		$timeout(function(){
				location.reload();
			},500)
    	};
    			
      },
      templateUrl:'../../app/shared/header/searchResultsTpl.html',
    };
  });
