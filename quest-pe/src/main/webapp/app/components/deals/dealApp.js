'use strict';

var app=angular.module('africinvestDealsApp',
[
'angucomplete-alt',
'ui.select',
'ui.grid',
'ui.bootstrap',
'ngAnimate',
'ngResource',
'ui.router',
'duScroll',
'angularNotify',
'ui.grid.grouping',
'ui.grid.pagination',
'ui.grid.resizeColumns',
'ui.grid.autoResize',
'ngSanitize',
'ui.mask',
'ui.uploader',
'treeControl',
'ui.grid.exporter',
'froala'
])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	     .state('deals', {
	        url: '/deals',
	        templateUrl: 'deals.html',
	        controller : 'dealsController',
	        roles: 'showPipelineModule'
	     })
	     .state('dealsManagements', {
	        url: '/dealsManagements',
	        templateUrl: 'dealsManagement.html',
	        controller : 'dealsManagementController'
	     })
	     .state('aboutCompany', {
	    	  parent : "dealsManagements",
	    	  url: '/profile/aboutTheCompany?id',
	    	  params : {'name':'About the company'},
	    	  templateUrl: 'aboutCompany.html',
	    	  controller : 'aboutCompanyController',
	     })
	     .state('aboutDeal', {
	    	  parent : "dealsManagements",
	    	  url: '/profile/aboutTheDeal?id',
	    	  params : {'name':'About the deal'},
	    	  templateUrl: 'aboutDeal.html',
	    	  controller : 'aboutDealController',
	     })
	     .state('activitiesAndMeetings', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Activities And Meetings'},
	    	  url: '/profile/activitiesAndMeetings?id',
	    	  templateUrl: 'activitiesAndMeetings.html',
	    	  controller : 'activitiesAndMeetingsController',
	     })
	     .state('dealContacts', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Contacts'},
	    	  url: '/profile/contacts?id',
	    	  templateUrl: 'dealContacts.html',
	    	  controller : 'dealContactsController',
	     })
	     .state('shareholdersAndGovernance', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Shareholders And Governance'},
	    	  url: '/profile/shareholdersAndGovernance?id',
	    	  templateUrl: 'shareholdersAndGovernance.html',
	    	  controller : 'shareholdersAndGovernanceController',
	     })
	     .state('coInvestors', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Co-Investors'},
	    	  url: '/profile/coinvestors?id',
	    	  templateUrl: 'coInvestors.html',
	    	  controller : 'coInvestorsController',
	     })
	     .state('phaseHistory', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Phase History'},
	    	  url: '/profile/phaseHistory?id',
	    	  templateUrl: 'phaseHistory.html',
	    	  controller : 'phaseHistoryController',
	     })
	     .state('documentList', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Documents'},
	    	  url: '/profile/documents?id',
	    	  templateUrl: 'documentList.html',
	    	  controller : 'documentListController',
	     })
	     .state('alertsAndReceivablesAlerts', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Alerts'},
	    	  url: '/alertsAndReceivables/alerts?id',
	    	  templateUrl: 'alertsAndReceivablesAlerts.html',
	    	  controller : 'alertsAndReceivablesAlertsController',
	     })
	     .state('alertsAndReceivablesReceivables', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Receivables'},
	    	  url: '/alertsAndReceivables/receivables?id',
	    	  templateUrl: 'alertsAndReceivablesReceivables.html',
	    	  controller : 'alertsAndReceivablesReceivablesController',
	     })
	     .state('team', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Team'},
	    	  url: '/team?id',
	    	  templateUrl: 'team.html',
	    	  controller : 'teamController',
	     })
	     .state('ficheESG', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Fiche ESG'},
	    	  url: '/esg/ficheESG?id',
	    	  templateUrl: 'ficheESG.html',
	    	  controller : 'ficheESGController',
	     })
	     .state('investmentAndCashflows', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Investment And Cashflows'},
	    	  url: '/investmentAndCashflows?id',
	    	  templateUrl: 'investmentAndCashflows.html',
	    	  controller : 'investmentAndCashflowsController',
	     })
	     .state('exitOutlook', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Exit Outlook'},
	    	  url: '/exitOutlook?id',
	    	  templateUrl: 'exitOutlook.html',
	    	  controller : 'exitOutlookController',
	     })
	      .state('exitTerm', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Exit Term'},
	    	  url: '/exitTerm?id',
	    	  templateUrl: 'exitTerm.html',
	    	  controller : 'exitTermController',
	     })
	     .state('actionPlan', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Action Plan'},
	    	  url: '/esg/actionPlan?id',
	    	  templateUrl: 'actionPlan.html',
	    	  controller : 'actionPlanController'
	     })
	     .state('impacts', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Impacts'},
	    	  url: '/esg/impacts?id',
	    	  templateUrl: 'impacts.html',
	    	  controller : 'impactsController'
	     })
	     .state('addImpact', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Impacts'},
	    	  url: '/esg/addImpact',
	    	  templateUrl: 'addImpact.html',
	    	  controller : 'addImpactController'
	     })
	     .state('financials', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Financials'},
	    	  url: '/financials/financials?id',
	    	  templateUrl: 'financials.html',
	    	  controller : 'financialsController'
	     })
	     .state('addFinancial', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Financials'},
	    	  url: '/addFinancial',
	    	  templateUrl: 'addFinancial.html',
	    	  controller : 'addFinancialController'
	     })
	     .state('impactBanking', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Impact Banking'},
	    	  url: '/esg/impactBanking',
	    	  templateUrl: 'impactBanking.html',
	    	  controller : 'impactBankingController'
	     })	     
	     .state('impactInsurance', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Impact Insurance'},
	    	  url: '/esg/impactInsurance',
	    	  templateUrl: 'impactInsurance.html',
	    	  controller : 'impactInsuranceController'
	     })
	     .state('classicFinancials', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Classic financials'},
	    	  url: '/financials/classicFinancials',
	    	  templateUrl: 'classicFinancials.html',
	    	  controller : 'classicFinancialsController'
	     })
	     .state('financialInsurance', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Financials insurance'},
	    	  url: '/financials/financialInsurance',
	    	  templateUrl: 'financialInsurance.html',
	    	  controller : 'financialInsuranceController'
	     })
	     .state('financialBanking', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Financials banking'},
	    	  url: '/financials/financialBanking',
	    	  templateUrl: 'financialBanking.html',
	    	  controller : 'financialBankingController'
	     })
	     .state('financialsList', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Financials banking'},
	    	  url: '/financials/financialList',
	    	  templateUrl: 'financials.html',
	    	  controller : 'financialsController'
	     })
	      .state('checklists', {
	    	  parent : "dealsManagements",
	    	  params : {'name':'Checklists'},
	    	  url: '/checklists?id',
	    	  templateUrl: 'checklists.html',
	    	  controller : 'checklistsController'
	     })
	     .state('signingChecklist', {
//	    	  parent : "dealsManagements",
//	    	  params : {'name':'Signing checklist'},
	    	  url: '/checklist/signingChecklist?id',
	    	  templateUrl: 'signingChecklist.html',
	    	  controller : 'signingChecklistController'
	     })
	     .state('complianceChecklist', {
//	    	  parent : "dealsManagements",
//	    	  params : {'name':'Compliance checklist'},
	    	  url: '/checklist/complianceChecklist?id',
	    	  templateUrl: 'complianceChecklist.html',
	    	  controller : 'complianceChecklistController'
	     })
	     .state('disbursementChecklist', {
//	    	  parent : "dealsManagements",
//	    	  params : {'name':'Disbursement checklist'},
	    	  url: '/checklist/disbursementChecklist?id',
	    	  templateUrl: 'disbursementChecklist.html',
	    	  controller : 'disbursementChecklistController'
	     })
	     .state('exitChecklist', {
//	    	  parent : "dealsManagements",
//	    	  params : {'name':'Exit checklist'},
	    	  url: '/checklist/exitChecklist?id',
	    	  templateUrl: 'exitChecklist.html',
	    	  controller : 'exitChecklistController'
	     })
	     .state('deadDeals', {
//	    	  parent : "dealsManagements",
//	    	  params : {'name':'Exit checklist'},
	    	  url: '/deadDeals',
	    	  templateUrl: 'deadDeals.html',
	    	  controller : 'deadDealsController',
	    	  roles: 'showPipelineModule'
	     })
	     .state('activeDeals', {
	    	  url: '/activeDeals',
	    	  templateUrl: 'activeDeals.html',
	    	  controller : 'activeDealsController',
	    	  roles: 'showPipelineModule'
	     })
	     .state('addCompanyAndDeal', {
	    	  url: '/addCompanyAndDeal',
	    	  templateUrl: 'addCompanyAndDeal.html',
	    	  controller : 'addCompanyAndDealController'
	     })
	     
}).run(function($rootScope, $location,$state,AuthService,RedirectionFactory){
    $rootScope.$on('$stateChangeStart', function (event, toState, toStateParams) {
    	var globalRoutes=['activeDeals','deadDeals','deals'];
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
.controller('appDealsController',function($rootScope,$scope,$window,$timeout,User,$location){
	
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
	
	$scope.items = [true,false,true,true,true,true,true,true,true,true];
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
