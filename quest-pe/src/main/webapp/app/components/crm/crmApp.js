
'use strict';

var app=angular.module('africinvestCrmApp',
[
'angucomplete-alt',
'ui.select',
'ui.grid',
'ui.bootstrap',
'ngAnimate',
'ngResource',
'ui.router',
'duScroll',
'ngIntlTelInput',
'angularNotify',
'ui.grid.grouping',
'ui.grid.pagination',
'ui.grid.resizeColumns',
'ui.grid.autoResize',
'ui.grid.exporter',
'ngSanitize',
'ui.mask',
'ui.uploader',
'treeControl',
'froala'
])
.config(function($stateProvider, $urlRouterProvider , ngIntlTelInputProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	    .state('contacts', {
	        url: '/contacts',
	        templateUrl: 'contacts.html',
	        controller : 'contactsController',
	        roles : 'showContactModule'
	      })
	      .state('investors', {
	    	  url: '/investors',
	    	  templateUrl: 'investors.html',
	    	  controller : 'investorsController',
	    	  roles : 'showContactModule'
	      })
	      .state('prospects', {
	    	  url: '/prospects',
	    	  templateUrl: 'prospects.html',
	    	  controller : 'prospectsController',
	    	  roles : 'showContactModule'
	      })
	      .state('portfolioCompanies', {
	    	  url: '/portfolioCompanies',
	    	  templateUrl: 'portfolioCompanies.html',
	    	  controller : 'portfolioCompaniesController',
	    	  roles : 'showContactModule'
	      })
	      .state('addContact', {
	        url: '/addContact',
	        templateUrl: 'addContact.html',
	        controller : 'addContactController',
	        roles: 'addContact'
	      })
	      .state('activities', {
	    	  url: '/activities',
	    	  templateUrl: 'activities.html',
	    	  controller : 'activitiesController',
	    	  roles : 'showContactModule'
	      })
	      .state('contactDetails', {
	    	  url: '/contactDetails',
	    	  templateUrl: 'contactDetails.html',
	    	  controller : 'contactDetailsController',
	    	  roles: 'addContact'
	      })
	      .state('dashboard', {
	    	  url: '/dashboard',
	    	  templateUrl: 'dashboard.html',
	    	  controller : 'dashboardController',
	      })
	      
	      
	      ngIntlTelInputProvider.set({defaultCountry: 'tn',nationalMode:false});
}).run(function($rootScope, $location,$state,AuthService,RedirectionFactory){
    $rootScope.$on('$stateChangeStart', function (event, toState, toStateParams) {
    	var globalRoutes=['contacts','activities','prospects','investors','addContact','contactDetails'];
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
 .controller('appCrmController',function($rootScope,$scope,$window,$timeout,User,Contact,$state,$location){
	 
		var contactFactory = new Contact();
		$scope.roles=[];
		$scope.showContacts = false;
		 $scope.showPipeline = false;
		 $scope.showPortfolio = false;
		 $scope.showFund = false;
		 $scope.showFundRaising = false;
		 $scope.showInvestor = false;
		 $scope.showUserManagement = false;
		 $scope.showParameters = false;
		 $scope.showOutlook=false;
		 $scope.showCalendar=false;
		
		contactFactory.getRoles().then(function(data){
			for(var i = 0; i<data.length;i++){
				$scope.roles.push(data[i].operation);
			}
			 $rootScope.roles=$scope.roles;
			 $window.sessionStorage.setItem('roles',JSON.stringify($scope.roles));
			 localStorage.setItem('roles',JSON.stringify($scope.roles));
		
			$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
			if($scope.roles==null){
				$scope.roles=JSON.parse(localStorage.getItem('roles'));
			}
			
			for(var i = 0; i < $scope.roles.length;i++){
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
		});
		
	 
	 /** redirect to previous URL after success authentication**/
	 $scope.$on('$locationChangeSuccess', function(event, newUrl, oldUrl){
			$window.sessionStorage.setItem("previousUrl", $location.absUrl());
	 });
	 /*****************************/
	
	 

	 
	 
	 $scope.state  = false ;
	
	$scope.items = [false,true,true,true,true,true,true,true,true,true];
	$scope.open = function(idx){
		$scope.items[idx] = !$scope.items[idx] ;
	}
	
	$scope.getCurrentView = function(){
		$timeout(function(){
			if($state.current.name.toLowerCase() !== "dashboard"){				
				$scope.items[0] = false;
			}else {
				$scope.items[0] = true;
			}
		},300);
	}	
	$scope.getCurrentView();
	
	/** Side Bar **/
	$scope.toggleSideBar = function() {
		$scope.state = !$scope.state;
		$timeout(function(){
			$scope.$broadcast('refreshGrid', $scope.state);
		},200)
	}
	
	/***** display contact Type in the multi-select component and the grid***/
	$scope.displayType = function(type){
		if (type == "IN_PORTFOLIO")
			return "In portfolio";
		else if (type == "PIPELINE")
			return "Pipeline";
		else 
			return type;
	};
		
//	/** user Name **/
//	$scope.user={};
//	var userFactory = new User();
//	userFactory.getUser().then(function(data){
//		$scope.user=data;
//		if($scope.user.imageDto != null){
//			$scope.user.imageDto.path="../files/"+ $scope.user.imageDto.uniqueName ;
//		}
//		else {
//			$scope.user.imageDto={};
//			$scope.user.imageDto.path="../files/matureman1.png";
//		}
//	})
});
