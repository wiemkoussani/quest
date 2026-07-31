var app=angular.module('africinvestInvestorPortalApp',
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
			'ui.uploader'
		])
.config(function($stateProvider, $urlRouterProvider){
	 $urlRouterProvider.otherwise('/');
	 $stateProvider
	 	  .state('allPortfolioCompanies',{
	 		  url: "/allPortfolioCompanies",
	    	  templateUrl: 'allPortfolioCompanies.html',
		      controller : 'allPortfolioCompaniesController'	 		  
	 	  })
	 	  .state('investorPortalDashboard',{
	 		  url: "/investorPortalDashboard",
	    	  templateUrl: 'investorPortalDashboard.html',
		      controller : 'investorPortalDashboardController'	 		  
	 	  })
	 	   .state('activePortfolioCompanies', {
	    	  url: '/activePortfolioCompanies',
	    	  templateUrl: 'activePortfolioCompanies.html',
	    	  controller : 'activePortfolioCompaniesController',
	      })
	       .state('financials', {
	    	  url: '/financials',
	    	  templateUrl: 'financials.html',
	    	  controller : 'financialsController',
	      })
	       .state('impactData', {
	    	  url: '/impactData',
	    	  templateUrl: 'impactData.html',
	    	  controller : 'impactDataController',
	      })
	       .state('activeFunds', {
	    	  url: '/activeFunds',
	    	  templateUrl: 'activeFund.html',
	    	  controller : 'activeFundController',
	      })
	       .state('cashflows', {
	    	  url: '/cashflows',
	    	  templateUrl: 'cashflows.html',
	    	  controller : 'cashflowsController',
	      })
	       .state('portfolio', {
	    	  url: '/portfolio',
	    	  templateUrl: 'portfolio.html',
	    	  controller : 'portfolioController',
	      })
	      .state('valuation', {
	    	  url: '/valuation',
	    	  templateUrl: 'valuation.html',
	    	  controller : 'valuationController',
	      })
	      .state('investorPortalDealsManagements', {
		      url: '/investorPortalDealsManagements',
		      templateUrl: 'investorPortalDealsManagements.html',
		      controller : 'investorPortalDealsManagementsController',
	      })
	      .state('aboutDealPortal', {
	    	  parent:'investorPortalDealsManagements',
	    	  params : {'name':'About the deal'},
	    	  url: '/profile/aboutDealPortal?id',
	    	  templateUrl: 'aboutDealPortal.html',
	    	  controller : 'aboutDealPortalController',
	      })
	      .state('aboutCompanyPortal', {
	    	  parent:'investorPortalDealsManagements',
	    	  params : {'name':'About the company'},
	    	  url: '/profile/aboutCompanyPortal?id',
	    	  templateUrl: 'aboutCompanyPortal.html',
	    	  controller : 'aboutCompanyPortalController',
	      })
	      .state('shareholdersAndGovernancePortal', {
	    	  parent:'investorPortalDealsManagements',
	    	  params : {'name':'Shareholders And Governance Portal'},
	    	  url: '/profile/shareholdersAndGovernancePortal?id',
	    	  templateUrl: 'shareholdersAndGovernancePortal.html',
	    	  controller : 'shareholdersAndGovernancePortalController',
	      })
	      .state('coInvestorsPortal', {
	    	  parent:'investorPortalDealsManagements',
	    	  params : {'name':'Co-Investors Portal'},
	    	  url: '/profile/coInvestorsPortal?id',
	    	  templateUrl: 'coInvestors.html',
	    	  controller : 'coInvestorsController',
	      }) 
	      .state('investmentAndCashflows', {
	    	  parent : "investorPortalDealsManagements",
	    	  params : {'name':'Investment And Cashflows'},
	    	  url: '/investmentAndCashflows?id',
	    	  templateUrl: 'investmentAndCashflows.html',
	    	  controller : 'investmentAndCashflowsController',
	      })
	      .state('financialsPortal', {
	    	  parent : "investorPortalDealsManagements",
	    	  params : {'name':'Financials Portal'},
	    	  url: '/financials/financials?id',
	    	  templateUrl: 'financialsPortal.html',
	    	  controller : 'financialsPortalController'
	      })
	      .state('ficheESGPortal', {
	    	  parent : "investorPortalDealsManagements",
	    	  params : {'name':'Fiche ESG Portal'},
	    	  url: '/esg/ficheESGPortal?id',
	    	  templateUrl: 'ficheESGPortal.html',
	    	  controller : 'ficheESGPortalController'
	      })
	      .state('actionPlanPortal', {
	    	  parent : "investorPortalDealsManagements",
	    	  params : {'name':'Action Plan Portal'},
	    	  url: '/esg/actionPlanPortal?id',
	    	  templateUrl: 'actionPlanPortal.html',
	    	  controller : 'actionPlanPortalController'
	      })
	      .state('impactsPortal', {
	    	  parent : "investorPortalDealsManagements",
	    	  params : {'name':'Impacts Portal'},
	    	  url: '/esg/impactsPortal?id',
	    	  templateUrl: 'impactsPortal.html',
	    	  controller : 'impactsPortalController'
	      })
	      .state('fundDetails', {
	    	  url: '/fundDetails',
	    	  templateUrl: 'fundDetails.html',
	    	  controller : 'fundDetailsController',
	      })
	      .state('fundDetailsProfile', {
	    	  parent:"fundDetails",
	    	  url: '/profile',
	    	  params : {'name':'Profile'},
	    	  templateUrl: 'fundDetailsProfile.html',
	    	  controller : 'fundDetailsProfileController',
	      })
	      .state('fundContact', {
	    	  parent:"fundDetails",
	    	  url: '/contact',
	    	  params : {'name':'Contacts'},
		      templateUrl: 'fundContact.html',
		      controller : 'fundContactController',
	      })
	      .state('CapitalCallAndDists', {
	    	  parent:"fundDetails",
	    	  url: '/CapitalCallAndDists',
	    	  params : {'name':'Capital Calls & Dist'},
	          templateUrl: 'capitalCallAndDists.html',
	          controller : 'capitalCallAndDistsController',
	      })
	      .state('shareholdingFund', {
	    	  parent:"fundDetails",
	    	  params : {'name':'Shareholding'},
	    	  url: '/fundShareholding',
	    	  templateUrl: 'fundShareholding.html',
	    	  controller : 'fundShareholdingController',
	      })
	      .state('fundValuation', {
	    	  parent:"fundDetails",
	    	  params : {'name':'Valuation'},
	    	  url: '/fundValuation',
	    	  templateUrl: 'fundValuation.html',
	    	  controller : 'fundValuationController',
	      })
	      .state('fundCashflow', {
	    	  parent:"fundDetails",
	    	  params : {'name':'Fund Cashflow'},
	    	  url: '/cashflow',
	    	  templateUrl: 'fundCashflow.html',
	    	  controller : 'fundCashflowController',
	      })
	      .state('portfolioFund', {
	    	  parent:"fundDetails",
	    	  params : {'name':'Portfolio'},
	    	  url: '/fundPortfolio',
	    	  templateUrl: 'fundPortfolio.html',
	    	  controller : 'fundPortfolioController',
	      })
	     
	     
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
    $httpProvider.interceptors.push('authInterceptor');
}])
.controller('appInvestorPortalController',function($rootScope,$scope,$window,$timeout,User){
	$scope.state  = false ;
	$scope.items = [false,true];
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