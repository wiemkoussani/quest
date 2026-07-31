'use strict';

var app=angular.module('africinvestPortfolioApp',
[
//'angucomplete-alt',
'ui.select',
'ui.grid',
'ui.bootstrap',
'ngAnimate',
'ngResource',
'ui.router',
'duScroll',
'angularNotify',
'ui.grid.grouping',
'ui.grid.pinning',
'ui.grid.resizeColumns',
'ui.grid.autoResize',
'ui.grid.exporter',
'ui.grid.pagination',
'ngSanitize',
'ui.mask',
'treeControl',
'ui.uploader',
'froala'
])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	     .state('watchList', {
	    	  url: '/watchList',
	    	  templateUrl: 'watchList.html',
	    	  controller : 'watchListController',
	    	  roles:'showPortfolioModule'
	     }) 
	     .state('portfolio', {
	    	  url: '/portfolio',
	    	  templateUrl: 'portfolio.html',
	    	  controller : 'portfolioController',
	    	  roles:'showPortfolioModule'
	     }) 
	    
	     .state('esgActionPlans', {
	    	  url: '/esgActionPlans',
	    	  templateUrl: 'esgActionPlans.html',
	    	  controller : 'esgActionPlansController',
	    	  roles:'showPortfolioModule'
	     }) 
	     .state('alerts', {
	    	  url: '/alerts',
	    	  templateUrl: 'alerts.html',
	    	  controller : 'alertsController',
	    	  roles:'showPortfolioModule'
	     }) 
	     .state('receivables', {
	    	  url: '/receivables',
	    	  templateUrl: 'receivables.html',
	    	  controller : 'receivablesController',
	    	  roles:'showPortfolioModule'
	     }) 
	     .state('impacts', {
	    	  url: '/impacts',
	    	  templateUrl: 'impacts.html',
	    	  controller : 'impactController',
	    	  roles:'showPortfolioModule'
	     }) 
	     .state('exitStarted', {
	    	  url: '/exitStarted',
	    	  templateUrl: 'exitStarted.html',
	    	  controller : 'exitStartedController',
	    	  roles:'showPortfolioModule'
	     })
	     .state('financials', {
	    	  url: '/financials',
	    	  templateUrl: 'financials.html',
	    	  controller : 'financialsController',
	    	  roles:'showPortfolioModule'
	     })
	     .state('activePortfolio', {
	    	  url: '/activePortfolio',
	    	  templateUrl: 'activePortfolio.html',
	    	  controller : 'activePortfolioController',
	    	  roles:'showPortfolioModule'
	     })
	      .state('spv',{
	 		  url: "/spv",
	    	  templateUrl: 'spv.html',
		      controller : 'spvController'	 		  
	 	  })
	      .state('spvList', {
	    	  url: '/spvList',
	    	  templateUrl: 'spvList.html',
	    	  controller : 'spvListController'
	     })
	      .state('financialComparators', {
	    	  url: '/financialComparators',
	    	  templateUrl: 'financialComparators.html',
	    	  controller : 'financialComparatorsController'
	     })
	      .state('profile',{
	    	  parent:'spv',
	    	  url: "/profile?id",
	    	  params : {'name':'Profile'},
	    	  templateUrl: 'spvProfile.html',
		      controller : 'spvProfileController'  
	      })
	       .state('addSpv',{
	 		  url: "/addSpv",
	    	  templateUrl: 'addSpv.html',
		      controller : 'addSpvController'	 		  
	 	  })
	 	     .state('shareholding',{
	    	  parent:'spv',
	    	  url: "/shareholding?id",
	    	  params : {'name':'Shareholding'},
	    	  templateUrl: 'spvShareholding.html',
		      controller : 'spvShareholdingController'  
	      })
	      .state('addSpvFinancial',{
	    	  parent:'spv',
	    	  url: "/addSpvFinancial",
	    	  params : {'name':'addSpvFinancial'},
	    	  templateUrl: 'addSpvFinancials.html',
		      controller : 'addSpvFinancialsController'  
	      })
	        .state('spvListFinancial',{
	    	  parent:'spv',
	    	  url: "/spvListFinancial?id",
	    	  params : {'name':'spvListFinancial'},
	    	  templateUrl: 'spvFinancialList.html',
		      controller : 'spvFinancialListController'  
	      })
	       
}).run(function($rootScope, $location,$state,AuthService,RedirectionFactory){
    $rootScope.$on('$stateChangeStart', function (event, toState, toStateParams) {
    	var globalRoutes=['receivables','alerts','impacts','esgActionPlans','financials','watchList','activePortfolio','exitStarted','portfolio'];
    	if((globalRoutes.includes(toState.name)) && !AuthService.authenticate(toState.roles)) {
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
.config(['$httpProvider', function($httpProvider) {
	$httpProvider.defaults.headers.common["X-Requested-With"] = 'XMLHttpRequest';
    $httpProvider.interceptors.push('authInterceptor');
}])
.controller('appPortfolioController',function($rootScope,$scope,$window,$timeout,User,$location){
	
	 /** set previous visited URL to local storage**/
	 $scope.$on('$locationChangeSuccess', function(event, newUrl, oldUrl){
//		 	$window.sessionStorage.clear();
		    $window.sessionStorage.setItem("previousUrl", $location.absUrl());
	 });
	 /*****************************/
	 
	$scope.state  = false ;
	$scope.showContacts = false;
	 $scope.showPipeline = false;
	 $scope.showPortfolio = false;
	 $scope.showFund = false;
	 $scope.showFundRaising = false;
	 $scope.showInvestor = false;
	 $scope.showUserManagement = false;
	 $scope.showParameters = false;
	 $scope.showOutlook = false;
	 $scope.showCalendar= false;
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
	
	$scope.items = [true,true,false,true,true,true,true,true,true,true];
	$scope.open = function(idx){
		$scope.items[idx] = !$scope.items[idx] ;
	}
	
	/** Side Bar **/
	$scope.toggleSideBar = function() {
		$scope.state = !$scope.state;
		$timeout(function(){
			$scope.$broadcast('refreshGrid', $scope.state);
		},200)
	}
		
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
});
