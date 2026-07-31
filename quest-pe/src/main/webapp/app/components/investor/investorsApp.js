
var app=angular.module('africinvestInvestorsApp',
		[
			'angucomplete-alt',
			'ui.select',
			'angucomplete-alt',
			'ui.select',
			'ui.grid', 'ui.grid.selection', 'ui.grid.exporter',
			'ui.bootstrap',
			'ngAnimate',
			'ngResource',
			'angularNotify',
			'ui.router',
			'duScroll',
			'ui.grid.grouping',
			'ui.grid.pagination',
			'ui.grid.resizeColumns',
			'ui.grid.autoResize',
			'ngSanitize',
			'ui.mask',
			'treeControl',
			'ui.uploader',
			'froala'
		])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	 	  .state('list',{
	 		  url: "/list",
	    	  templateUrl: 'investorList.html',
		      controller : 'investorListController'	,
		      roles: 'showInvestorModule'
	 	  })
	 	  .state('current',{
	 		  url: "/current",
	    	  templateUrl: 'currentInvestors.html',
		      controller : 'currentInvestorsController',
		      roles: 'showInvestorModule'
	 	  })
	 	  .state('prospective',{
	 		  url: "/prospective",
	    	  templateUrl: 'prospectiveInvestors.html',
		      controller : 'prospectiveInvestorsController',
		      roles: 'showInvestorModule'
	 	  })
	 	  .state('investorsManagement',{
	 		  url: "/investorManagement",
	    	  templateUrl: 'investorsManagement.html',
		      controller : 'investorsManagementController'	 		  
	 	  })
	 	  .state('investorFunds',{
	 		  parent:'investorsManagement',
	 		  url: "/funds",
	 		  params : {'name':'Funds'},
	    	  templateUrl: 'investorFunds.html',
		      controller : 'investorFundsController'	 		  
	 	  })
	 	  .state('investorFundRaising',{
	 		  parent:'investorsManagement',
	 		  url: "/fundRaising",
	 		  params : {'name':'Fund Raising'},
	 		  templateUrl: 'investorFundRaising.html',
		      controller : 'investorFundRaisingController'	 		  
	 	  })
	 	  .state('investorContacts',{
	 		  parent:'investorsManagement',
	 		  url: "/investorContacts",
	 		  params : {'name':'Contacts'},
	    	  templateUrl: 'investorContacts.html',
		      controller : 'investorContactsController'	 		  
	 	  })
	 	  .state('investorActivities',{
	 		  parent:'investorsManagement',
	 		  url: "/investorActivities?id",
	 		  params : {'name':'Activities'},
	    	  templateUrl: 'investorActivities.html',
		      controller : 'investorActivitiesController'	 		  
	 	  })
	 	  .state('profile',{
	    	  parent:'investorsManagement',
	    	  url: "/profile/main?id",
	    	  params : {'name':'Profile'},
	    	  templateUrl: 'profile.html',
		      controller : 'profileController'  
	      })
	      .state('profileKyc',{
	    	  parent:'investorsManagement',
	    	  url: "/profile/kyc?id",
	    	  params : {'name':'KYC'},
	    	  templateUrl: 'profileKyc.html',
		      controller : 'profileKycController'  
	      })
	      .state('profileKycDocuments',{
	    	  parent:'investorsManagement',
	    	  url: "/profile/KycDocuments?id",
	    	  params : {'name':'KYC Documents'},
	    	  templateUrl: 'profileKycDocuments.html',
		      controller : 'profileKycDocumentsController'  
	      })
	      .state('profileFundsSummary',{
	    	  parent:'investorsManagement',
	    	  url: "/funds/summary?id",
	    	  params : {'name':'Summary'},
	    	  templateUrl: 'profileFundsSummary.html',
		      controller : 'profileFundsSummaryController'  
	      })
	      .state('profileFundsVehicles',{
	    	  parent:'investorsManagement',
	    	  url: "/funds/vehicles?id",
	    	  params : {'name':'Vehicles'},
	    	  templateUrl: 'profileFundsVehicles.html',
		      controller : 'profileFundsVehiclesController'  
	      })
	      .state('profileFundsBankAccounts',{
	    	  parent:'investorsManagement',
	    	  url: "/funds/bankAccounts?id",
	    	  params : {'name':'Bank accounts'},
	    	  templateUrl: 'profileFundsBankAccounts.html',
		      controller : 'profileFundsBankAccountsController'  
	      })
	      .state('profileAllContacts',{
	    	  parent:'investorsManagement',
	    	  url: "/contacts/allContacts?id",
	    	  params : {'name':'All Contacts'},
	    	  templateUrl: 'profileAllContacts.html',
		      controller : 'profileAllContactsController'  
	      })
	      .state('profileRelationPerfunds',{
	    	  parent:'investorsManagement',
	    	  url: "/contacts/relationPerFunds?id",
	    	  params : {'name':'Relation per funds'},
	    	  templateUrl: 'profileRelationPerfunds.html',
		      controller : 'profileRelationPerfundsController'  
	      })
	      .state('profileFundRaisingOpportunities',{
	    	  parent:'investorsManagement',
	    	  url: "/fundRaising/fundRaisingOpportunities?id",
	    	  params : {'name':'Fund Raising Opportunities'},
	    	  templateUrl: 'profileFundRaisingOpportunities.html',
		      controller : 'profileFundRaisingOpportunitiesController'  
	      })
	      .state('profileFundRaisingActivities',{
	    	  parent:'investorsManagement',
	    	  url: "/fundRaising/fundRaisingActivities?id",
	    	  params : {'name':'Fund Raising Activities'},
	    	  templateUrl: 'profileFundRaisingActivities.html',
		      controller : 'profileFundRaisingActivitiesController'  
	      })
	      .state('editProfile',{
	    	  parent:'investorsManagement',
	    	  url:"/editProfile/main?id",
	    	  params : {'name':'Profile'},
	    	  templateUrl: 'profile.html',
		      controller : 'profileController',
	      })
	      .state('addInvestor', {
	        url: '/addInvestor',
	        params : {'name':'Profile'},
	        templateUrl: 'addInvestor.html',
	        controller : 'addInvestorController',
	        roles: 'addInvestor'
	      })
}).run(function($rootScope, $location,$state,AuthService,RedirectionFactory){
    $rootScope.$on('$stateChangeStart', function (event, toState, toStateParams) {
    	var globalRoutes=['addInvestor','list','current','prospective'];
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
.filter('htmlToPlaintext', function() {
    return function(text) {
      return  text ? String(text).replace(/(<[^>]+>)|/gm, '').replace(/&nbsp;/gm, ' ') : '';
    };
 })
.controller('appInvestorsController',function($rootScope,$scope,$window,$timeout,User,$location){
	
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
	
	$scope.items = [true,true,true,true,true,false,true,true,true,true];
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