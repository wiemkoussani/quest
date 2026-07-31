'use strict';
var app=angular.module('africinvestUserManagementApp',
		[
		'ui.grid',
		'ui.bootstrap',
		'ngAnimate',
		'ngResource',
		'angularNotify',
		'ui.router',
		'ui.grid.grouping',
		'ui.grid.pagination',
		'ui.select',
		'ui.grid.resizeColumns',
		'ngSanitize',
		'ui.mask',
		])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	    .state('userList', {
	        url: '/userList',
	        templateUrl: 'userList.html',
	        controller : 'userListController',
	        roles: 'showUserManagementModule'
	      })
	      .state('roleList', {
	        url: '/roleList',
	        templateUrl: 'roleList.html',
	        controller : 'roleListController',
	        roles: 'showUserManagementModule'
	      })
	      .state('profile', {
	        url: '/profile',
	        templateUrl: 'profile.html',
	        controller : 'profileController',
	        roles: 'showUserManagementModule'
	      })
	      .state('userRole', {
	        url: '/userRole',
	        templateUrl: 'userRole.html',
	        controller : 'userRoleController',
	        roles: 'showUserManagementModule'
	      })
	      .state('addRole', {
	    	url: '/addRole',
	        templateUrl: 'addRole.html',
	        controller : 'addRoleController',
	        roles: 'addRole'
	      })	
	      .state('updateRole', {
	    	url: "/updateRole/:roleId",
	        templateUrl: 'addRole.html',
	        controller : 'updateRoleController',
	        roles: 'editRole'
	      })
	      .state('investorPortal', {
	    	url: "/investorPortal",
	        templateUrl: 'investorPortalList.html',
	        controller : 'investorPortalListController',
	        roles: 'showUserManagementModule'
	      })
	       .state('companyPortal', {
	    	url: "/companyPortal",
	        templateUrl: 'companyPortalList.html',
	        controller : 'companyPortalListController',
	        roles: 'showUserManagementModule'
	      })
}).run(function($rootScope, $location,$state,AuthService,RedirectionFactory){
    $rootScope.$on('$stateChangeStart', function (event, toState, toStateParams) {
    	var globalRoutes=['addRole','updateRole','userList','roleList','profile','userRole','investorPortal','companyPortal'];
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
.config(['$httpProvider', function($httpProvider) {
	$httpProvider.defaults.headers.common["X-Requested-With"] = 'XMLHttpRequest';
    $httpProvider.interceptors.push('authInterceptor');
}])
.controller('appUserManagementController',function($rootScope,$scope,$window,$timeout,User,$location){
	
	 /** redirect to previous URL after success authentication**/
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
	
	$scope.items = [true,true,true,true,true,true,false,true,true,true];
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
			$scope.user.imageDto.path="../files/"+ $scope.user.imageDto.uniqueName;
		}
		else {
			$scope.user.imageDto={};
			$scope.user.imageDto.path="../files/matureman1.png";
		}
		$scope.$on('image changed',function(event,data){
			$scope.user.imageDto.path=data;
		})
	})
	
})