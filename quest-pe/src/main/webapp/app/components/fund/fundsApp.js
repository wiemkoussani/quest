var app=angular.module('africinvestInvestorsApp',
		[
		'angucomplete-alt',
		'ui.select',
		'ui.grid',
		'ui.bootstrap',
		'ngAnimate',
		'ngResource',
		'ui.router',
		'duScroll',
		'ui.grid.moveColumns',
		'ui.grid.grouping',
		'ui.grid.pagination',
		'ui.grid.resizeColumns',
		'ui.grid.autoResize',
		'ngSanitize',
		'ui.mask',
		'ui.calendar',
		'ui.uploader',
		'treeControl',
		'angularNotify',
		'ui.grid.exporter',
		'ui.grid.pinning',
		'froala'
		])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	    .state('funds', {
	        url: '/funds',
	        templateUrl: 'funds.html',
	        controller : 'fundsController',
	        roles: 'showFundModule'
	      })
	    .state('addFund', {
	        url: '/addFund',
	        templateUrl: 'addFund.html',
	        controller : 'addFundController',
	        roles: 'addFund'
	      })
	    .state('fundDetails', {
	    	  url: '/fundDetails',
	    	  templateUrl: 'fundDetails.html',
	    	  controller : 'fundDetailsController',
	    	  roles: 'addFund'
	      })
	    .state('mainFundRaising', {
	    	  url: '/mainFundRaising',
		    	templateUrl: 'mainFundRaising.html',
		    	controller : 'mainFundRaisingController',
		    	roles: 'showFundRaisingModule'
	      })
	    .state('mainFundRaisingActivities', {
	    	  url: '/mainFundRaisingActivities',
	    	  templateUrl: 'mainFundRaisingActivity.html',
	    	  controller : 'mainFundRaisingActivitiesController',
	    	  roles: 'showFundRaisingModule'
	      })
	    .state('mainFundCashflow', {
	    	 url: '/mainFundCashflow',
	    	 templateUrl: 'mainFundCashflow.html',
	    	 controller : 'mainFundCashflowController',
	    	 roles: 'showFundModule'
	      })
	      .state('fundDetailsProfile', {
	    	  parent:"fundDetails",
	    	  url: '/profile',
	    	  params : {'name':'Profile'},
	    	  templateUrl: 'fundDetailsProfile.html',
	    	  controller : 'fundDetailsProfileController',
	      })
	     .state('CapitalCallAndDists', {
	    	parent:"fundDetails",
	    	url: '/CapitalCallAndDists',
	    	params : {'name':'Capital Calls & Dist'},
	        templateUrl: 'CapitalCallAndDists.html',
	        controller : 'CapitalCallAndDistsController',
	     })
	    .state('fundContact', {
	    	parent:"fundDetails",
	    	url: '/contact',
	    	params : {'name':'Contacts'},
	    	templateUrl: 'fundContact.html',
	    	controller : 'fundContactController',
	      })
	    .state('fundRaising', {
	    	parent:"fundDetails",
	    	params : {'name':'Fund Raising'},
	    	url: '/fundsRaising/fundRaising',
	    	templateUrl: 'fundRaising.html',
	    	controller : 'fundRaisingController',
	    }) 
	    .state('fundCashflow', {
	    	parent:"fundDetails",
	    	params : {'name':'Fund Cashflow'},
	    	url: '/cashflow',
	    	templateUrl: 'fundCashflow.html',
	    	controller : 'fundCashflowController',
	    })
	    .state('shareholdingFund', {
	    	parent:"fundDetails",
	    	params : {'name':'Shareholding'},
	    	url: '/fundShareholding',
	    	templateUrl: 'fundShareholding.html',
	    	controller : 'fundShareholdingController',
	    })
	    .state('portfolioFund', {
	    	parent:"fundDetails",
	    	params : {'name':'Portfolio'},
	    	url: '/fundPortfolio',
	    	templateUrl: 'fundPortfolio.html',
	    	controller : 'fundPortfolioController',
	    })
	    .state('fundValuation', {
	    	parent:"fundDetails",
	    	params : {'name':'Valuation'},
	    	url: '/fundValuation',
	    	templateUrl: 'fundValuation.html',
	    	controller : 'fundValuationController',
	    })
	    .state('fundRaisingEvent', {
	    	parent:"fundDetails",
	    	params : {'name':'Events'},
	    	url: '/fundsRaising/events',
	    	templateUrl: 'fundRaisingEvent.html',
	    	controller : 'fundRaisingEventController',
	    })
	    .state('addFundRaisingPage', {
	    	parent:"fundDetails",
	    	params : {'name':'Fund Raising'},
	    	url: '/fundsRaising/addFundRaising',
	    	templateUrl: 'addFundRaisingPage.html',
	    	controller : 'addFundRaisingPageController',
	    })
	    .state('fundRaisingProfile', {
	    	parent:"addFundRaisingPage",
	    	params : {'name':'Fund Raising Profile'},
	    	url: '/profile',
	    	templateUrl: 'fundRaisingProfile.html',
	    	controller : 'fundRaisingProfileController',
	    })
	     .state('fundRaisingActivities', {
	    	parent:"addFundRaisingPage",
	    	params : {'name':'Activities'},
	    	url: '/activities',
	    	params : {'name':'Fund Raising Activities'},
	    	templateUrl: 'fundRaisingActivities.html',
	    	controller : 'fundRaisingActivitiesController',
	      })
	    .state('mainFundRaisingEvent', {
	    	params : {'name':'Events'},
	    	url: '/mainFundRaisingEvents',
	    	templateUrl: 'mainFundRaisingEvents.html',
	    	controller : 'mainFundRaisingEventsController',
	    	roles: 'showFundRaisingModule'
	    })
	    .state('portfolio', {
	    	 url: '/portfolio',
		     templateUrl: 'portfolio.html',
		     controller : 'portfolioController',
		     roles: 'showFundModule'
	      })
	      .state('capitalCallAndDist', {
	    	 url: '/capitalCallAndDist',
		     templateUrl: 'capitalCallAndDistGlobal.html',
		     controller : 'CapitalCallAndDistGlobalController',
	      })
	      .state('mainFundValuation', {
	    	 url: '/mainFundValuation',
	    	 templateUrl: 'mainFundValuation.html',
	    	 controller : 'mainFundValuationController',
	    	 roles: 'showFundModule'
	      })
}).run(function($rootScope, $location,$state,AuthService,RedirectionFactory){
    $rootScope.$on('$stateChangeStart', function (event, toState, toStateParams) {
    	var globalRoutes=['addFund','fundDetails','funds','portfolio','mainFundCashflow','mainFundValuation','mainFundRaisingEvent','mainFundRaisingActivities','mainFundRaising'];
    	if((globalRoutes.includes(toState.name)) && !AuthService.authenticate(toState.roles)) {
            event.preventDefault();
            RedirectionFactory.redirectFromResetDefaultPasswordToLoginPage();
        }
    	if(toState.parent=="fundDetails"){
    		if(!AuthService.authenticate('addFund') && !AuthService.authenticate('addFundRaising')){
    			event.preventDefault();
                RedirectionFactory.redirectFromResetDefaultPasswordToLoginPage();	
    		}
    	}
    	if(toState.parent=="addFundRaisingPage" && !AuthService.authenticate('addFundRaising')){
    		event.preventDefault();
            RedirectionFactory.redirectFromResetDefaultPasswordToLoginPage();
    	}
     })
}).factory('AuthService', function($window){
    return {
        authenticate : function(operation){
        	var roles=JSON.parse($window.sessionStorage.getItem('roles'));
        	if(roles==null){
        		roles=JSON.parse(localStorage.getItem('roles'));
        	}
            return roles.includes(operation);
        }
    }
})
.value('ROOT', '/africinvest-erp/')
.config(['$httpProvider', function($httpProvider) {
	$httpProvider.defaults.headers.common["X-Requested-With"] = 'XMLHttpRequest';
    $httpProvider.interceptors.push('authInterceptor');
}])
.service('authInterceptor', function($q,ROOT) {
    var service = this;

    service.responseError = function(response) {
        if (response.status == 401){
            window.location = ROOT + "login.html";
        }
        return $q.reject(response);
    };
})
.filter('htmlToPlaintext', function() {
    return function(text) {
      return  text ? String(text).replace(/(<[^>]+>)|/gm, '').replace(/&nbsp;/gm, ' ') : '';
    };
 })
.controller('appFundController',function($rootScope,$timeout,$scope,User,$state,$location,$window){
	
	 /** redirect to previous URL after success authentication**/
	 $scope.$on('$locationChangeSuccess', function(event, newUrl, oldUrl){
//		 	$window.sessionStorage.clear();
		    $window.sessionStorage.setItem("previousUrl", $location.absUrl());
	 });
	 /*****************************/
	 $scope.showContacts = false;
	 $scope.showPipeline = false;
	 $scope.showPortfolio = false;
	 $scope.showFund = false;
	 $scope.showFundRaising = false;
	 $scope.showInvestor = false;
	 $scope.showUserManagement = false;
	 $scope.showParameters = false;
	 $scope.showOutlook = false;
	 $scope.showCalendar = false;
		$scope.roles=[];
		$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
		
		if($scope.roles==null){
			$scope.roles=JSON.parse(localStorage.getItem('roles'));
		}
		
		for(var i = 0; i<$scope.roles.length;i++){
			if($scope.roles[i]=="showContactModule"){
				$scope.showContacts=true;
			}
			if($scope.roles[i]=="showPipelineModule"){
				$scope.showPipeline=true;
			}
			if($scope.roles[i]=="showPortfolioModule"){
				$scope.showPortfolio=true;
			}
			if($scope.roles[i]=="showFundModule"){
				$scope.showFund=true;
			}
			if($scope.roles[i]=="showFundRaisingModule"){
				$scope.showFundRaising=true;
			}
			if($scope.roles[i]=="showInvestorModule"){
				$scope.showInvestor=true;
			}
			if($scope.roles[i]=="showUserManagementModule"){
				$scope.showUserManagement=true;
			}
			if($scope.roles[i]=="showParametersModule"){
				$scope.showParameters=true;
			}
			if($scope.roles[i]=="showOutlookModule"){
				$scope.showOutlook=true;
			}
			if($scope.roles[i]=="showCalendarModule"){
				$scope.showCalendar=true;
			}
		}
		
	$scope.state  = false ;
	$scope.items = [true,true,true,true,true,true,true,true,true,true];	
	$scope.open = function(idx){
		$scope.items[idx] = !$scope.items[idx] ;
	}
	
	/** Side Bar **/
	$scope.toggleSideBar = function() {
		$scope.state = !$scope.state;
//		$timeout(function(){
//			$scope.$broadcast('refreshGrid', $scope.state);
//		},200)
	}
	
	$scope.getCurrentView = function(){
		$timeout(function(){
			if($state.current.name.toLowerCase().indexOf("fundraising") !== -1){
				$scope.items[3] = true;
				$scope.items[4] = false; 
			}else{				
				$scope.items[3] = false;
				$scope.items[4] = true; 
			}
		},300);
	}	
	$scope.getCurrentView();
	
	/** user Name **/
	$scope.user={};
	var userFactory = new User();
	userFactory.getUser().then(function(data){
		$scope.user=data;
		if($scope.user.imageDto != null){
			$scope.user.imageDto.path="../files/"+ $scope.user.imageDto.uniqueName ;
		}
		else {
			$scope.user.imageDto={};
			$scope.user.imageDto.path="../files/matureman1.png";
		}
	})
})