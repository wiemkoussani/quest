app.controller("shareholdersAndGovernancePortalController",function ($scope, $uibModal, $timeout, $location, $filter, CompanyAndDeals,NotificationMsg){
	
	/***** slick component *****/
	$scope.newScrollLeft = 0 ;
	$scope.scrollToLeft = function (dir) {
	  $scope.slickCnt = angular.element(".slick-container");
	  
	  if (dir == 'pred') {			
		$scope.slickCnt.animate( { scrollLeft: '-=114' }, 450); 
	  } else {			
	    $scope.slickCnt.animate( { scrollLeft: '+=114' }, 450);
	  }
	  
	  $timeout(function(){		  
		  $scope.newScrollLeft = $scope.slickCnt.scrollLeft();
		  $scope.divWidth = $scope.slickCnt.outerWidth();
		  $scope.scrollWidth = $scope.slickCnt.get(0).scrollWidth;
		  $scope.endOfScroll = $scope.scrollWidth - $scope.divWidth;
	  },500);	  
	}
	
	$scope.getSimilarDates = function (date) {
		var results = [];
		for(var i = 0 ; i < $scope.allDates.length ; i++) {
			 if($filter('date')(new Date($scope.allDates[i]), 'MM/dd/yyyy') == date){
				 results.push($scope.allDates[i]);
			 }
		 }
		return results;
	}
	
	$scope.filterShareholders = function (date) {
	  $scope.filteredDates = $scope.shareholdersDates.filter(function(item){
		  var dateToSearch = date;
		  var dateOfItem = item.date;
		  
		  if (dateOfItem == dateToSearch) {
			  return item;
		  }
	  });
	  for(var i = 0 ; i < $scope.filteredDates.length ; i++) {
		  if(!$scope.existingName($scope.filteredDates[i]))
			  $scope.dataShareholders.push($scope.filteredDates[i]) ;
	  }
	  $scope.shares = $scope.getTotalShares();
	  for(var i = 0 ; i < $scope.dataShareholders.length ; i++) {//$filter('number')(($scope.dataShareholders[i].sharesCount/$scope.shares)*100, 4)
			  $scope.dataShareholders[i].hold = Math.ceil(($scope.dataShareholders[i].sharesCount/$scope.shares)*10000)/100;
	  }
	  $scope.filteredDates = $scope.shareholdersDates ;
	}
	
	$scope.filterShareholdersByDate = function (date) {
		var dateToFind =  $filter('date')(new Date(date), 'MM/dd/yyyy');
		$scope.date = dateToFind;
		var similarDates = $scope.getSimilarDates(dateToFind);  
		var searchSimilarMaxDate = $scope.getMaxDate(similarDates);
		$scope.allShareholdersDates = [];
		$scope.allShareholdersDates = [...$scope.allDates];
		var value = $scope.getMaxDate($scope.allShareholdersDates);
		if(value == searchSimilarMaxDate){
			$scope.dataShareholders = [];
			$scope.allShareholdersDates.push(value);
			for(var i = 0 ; i < $scope.allShareholdersDates.length ; i++) {
				 var max = $scope.getMaxDate($scope.allShareholdersDates);
				 i--;
				 $scope.filterShareholders(max);
			 }
		}else{
			$scope.dataShareholders = [];
			$scope.spliceDates(searchSimilarMaxDate);
			for(var i = 0 ; i < $scope.allShareholdersDates.length ; i++) {
				 var max = $scope.getMaxDate($scope.allShareholdersDates);
				 i--;
				 $scope.filterShareholders(max);
			 }
		}
	}

	$scope.spliceDates = function(date){
		for(var i = 0 ; i < $scope.allShareholdersDates.length ; i++) {
			 if($scope.allShareholdersDates[i] > date){
				 $scope.allShareholdersDates.splice(i,1);
				 i--;
			 }
		 }
	}
	
	$scope.existingName = function(item){
		for(var i = 0 ; i <  $scope.dataShareholders.length ; i++) {
			if($scope.dataShareholders[i].shareholder.name === item.shareholder.name){
				return true;
			}
		}
		return false;
	}
	
	/** Get Maximum Date  **/
	$scope.getMaxDate = function (dates){
		var max = 0 ;
		var index = -1;
		for(var i = 0 ; i < dates.length ; i++) {
			if(max < dates[i]){
				max = dates[i];
				index = i;
			}
		}
		dates.splice(index,1);
		return max ;
	};
	
	/** Get Dates  **/
	$scope.getDates = function(dataOfDates){
		var dates = [] ; 
		for (var i = 0 ; i < dataOfDates.length ; i++) {
			dates.push(dataOfDates[i].date);
		}
		return dates;
	};
	
	/** Get Total Shares  **/
	$scope.getTotalShares = function(){
		var shares = 0;
		for (var i = 0 ; i < $scope.dataShareholders.length ; i++) {
			shares += $scope.dataShareholders[i].sharesCount;
		}
		return shares;
	};
	
	/*********************/
	/** Initialisation**/
	var testLoading = {shareholdersGridLoaded : false, governancesGridLoaded : false, affiliatesGridLoader : false } ;
	
	$scope.dataShareholders = [];
	$scope.dataDirectorBoardMembers = [];
	$scope.dataAuditMembers = [];
	$scope.dataRemunerationMembers = [];
	$scope.dataStrategicMembers = [];
	$scope.dataAffiliates = [];
	 
	 var companyFactory = new CompanyAndDeals();
	 
	 var getDealId = function(){
			var params = $location.search();
			if(params && params.id){
				return params.id;
			}
			return null;
		};
	 $scope.dealId = getDealId();
	 
	 $scope.boardOfDirectorsOptions = { 
			 add : function () {},
			 scrollable:true,
			 title:"board of directors ",
	 };
	 
	 $scope.auditCommitteeOptions = { 
	     	add : function () {},
			scrollable:true,
			title:"audit committee",
	 };
	 
	 $scope.remunerationCommitteeOptions = { 
			 add : function () {},
			 scrollable:true,
			 title:"remuneration committee",
	 };
	 
	 $scope.strategicCommitteeOptions = { 
	     	 add : function () {},
			 scrollable:true,
			 title:"strategic committee ",
	 };
	 
	 $scope.shareholderOptions = { 
			 add : function (){},
			 scrollable:true,
			 title:"shareholders",
	 };
	 
	 $scope.affiliateOptions = { 
			 add: function () {},
			 scrollable:true,
			 title : "affiliates" ,
	 };
		 
	 /************		Shareholders	*************/
	 $scope.columnDefsShareholders = [
	{
		field: 'shareholder.name',
	    headerCellLabel : 'Name',
	    type : 'string'
	},
	{
		field: 'type.value',
	    headerCellLabel : 'Shareholding Type',
	    type : 'string'
	},
	{
		field: 'date',
	    headerCellLabel : 'Date',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy\'',
	},
	{
		field: 'sharesCount',
	    headerCellLabel : 'Number of shares',
	    type : 'number'
	},
	{
		field: 'hold',
	    headerCellLabel : 'Hold',
	    type : 'number',
	},
	];
	 
	 $scope.refreshShareholders = function(){
		 testLoading.shareholdersGridLoaded = false ;
		 $scope.loaderPage = true ; 
		 
		 companyFactory.getCompanyShareholders($scope.dealId).then(function(data){
			 $scope.dataShareholders = data;
			 $scope.shareholdersDates = [...$scope.dataShareholders];
			 $scope.allDates = $scope.getDates($scope.dataShareholders);
			 $scope.allShareholdersDates = [...$scope.allDates];
			 $scope.dataShareholders = [];
			 for(var i = 0 ; i < $scope.allShareholdersDates.length ; i++) {
				 var max = $scope.getMaxDate($scope.allShareholdersDates);
				 i--;
				 $scope.filterShareholders(max);
			 }
			 testLoading.shareholdersGridLoaded = true ;
			 
			 if(testLoading.shareholdersGridLoaded == true && testLoading.governancesGridLoaded == true && testLoading.affiliatesGridLoader== true){
				 $scope.loaderPage = false ;
			 }
		 });
	 }
	 $scope.refreshShareholders() ; 
	 
	
	 
	 /********** Governance **********/
	 
	 $scope.columnDefsGovernance = [
	{
		field: 'name.name',
		headerCellLabel : 'Name',
		type : 'string'
	},
	{
		field: 'representing.name',
		headerCellLabel : 'Representing',
		type : 'string'
	},
	{
		field: 'startDate',
		headerCellLabel : 'From',
		type: 'date',
		cellFilter: 'date:\'dd/MM/yyyy\'',
	},
	{
		field: 'endDate',
		headerCellLabel : 'To',
		type : 'date',
		cellFilter: 'date:\'dd/MM/yyyy\'',
	}
	];
	 
	$scope.refreshGovernance= function(){
		 
		 testLoading.governancesGridLoaded = false;
		 $scope.loaderPage = true;
		 
		 companyFactory.getGovernanceMembersList($scope.dealId).then(function(data){
			 $scope.dataDirectorBoardMembers = data.boardOfDirectors;
			 $scope.dataAuditMembers = data.auditCommitteeMembers;
			 $scope.dataRemunerationMembers = data.remunerationCommitteeMembers;
			 $scope.dataStrategicMembers = data.strategicCommitteeMembers;
			 
			 testLoading.governancesGridLoaded = true ;
			 if(testLoading.shareholdersGridLoaded == true && testLoading.governancesGridLoaded == true && testLoading.affiliatesGridLoader== true){
				 $scope.loaderPage = false ;
			 }
		 });
	 } 
	 $scope.refreshGovernance() ;
	 
	 //Director
	 $scope.addDirector = function(member){
		 if($scope.dealId ){
			 var modalInstance = $uibModal.open({
				 templateUrl: 'addGovernance.html',
				 backdrop : false,
				 windowClass: 'modal-1',
				 controller : 'addGovernanceController',
				 resolve : {
					 memberToEdit: function(){
						 var memberCone = angular.copy(member);
						 return memberCone ;
					 },
					 committeeType : function(){
						 return "DIRECTOR" ;
					 },
					 dealId : function(){
						 return  $scope.dealId ;
					 }
				 },
			 });
			 modalInstance.result.then(function(result){
				 if(result){
					 $scope.refreshGovernance() ;
					 NotificationMsg.successMsg('Success','Board of directors is successfully saved');
				 }
			 });
		 }
	 };
	 //Audit
	 $scope.addAuditMember = function(member){
		 if($scope.dealId){
			 var modalInstance = $uibModal.open({
				 templateUrl: 'addGovernance.html',
				 backdrop : false,
				 windowClass: 'modal-1',
				 controller : 'addGovernanceController',
				 resolve : {
					 memberToEdit: function(){
						 var memberCone = angular.copy(member);
						 return memberCone ;
					 },
					 committeeType : function(){
						 return "AUDIT" ;
					 },
					 dealId : function(){
						 return  $scope.dealId ;
					 }
				 },
			 });
			 modalInstance.result.then(function(result){
				 if(result){
					 $scope.refreshGovernance() ;
					 NotificationMsg.successMsg('Success','Audit commitee  is successfully saved');
				 }
			 });			 
		 }
	 };
	 
	 

	 $scope.addStrategicMember = function(member){
		 if($scope.dealId){
			 var modalInstance = $uibModal.open({
				 templateUrl: 'addGovernance.html',
			     backdrop : false,
			     windowClass: 'modal-1',
			     controller : 'addGovernanceController',
			     resolve : {
			    	 	memberToEdit: function(){
			    	 		var memberCone = angular.copy(member);
				        	return memberCone ;
				        },
				        committeeType : function(){
							 return "STRATEGIC" ;
				        },
				        dealId : function(){
							 return  $scope.dealId ;
				        }
			        },
			 });
			 modalInstance.result.then(function(result){
				 if(result){
					 $scope.refreshGovernance() ;
					 NotificationMsg.successMsg('Success','Strategic commitee  is successfully saved');
				 }
			 });
		 }
	 };
	 
	 /*******************************************************************************************************************************************/
	 /******************************	Get Shareholding and governance data	*****************************************************************/
	 /*******************************************************************************************************************************************/
	 
	 
	 /***	Affiliates	****/
	 $scope.columnDefsAffiliate = [
	{
		field: 'name.name',
		headerCellLabel : 'Name',
	    type : 'string'
	},
	{
		field: 'hold',
	    headerCellLabel : 'Hold (%)',
	    type : 'string'
	},
	{
		field: 'activityDate',
	    headerCellLabel : 'Activity Date',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy\'',	        	                
	},
	{
		field: 'boardRepresentatives',
	    headerCellLabel : 'Board Representatives',
	    type : 'string',
	    cellTemplate : '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	    	'{{grid.appScope.boardRepresentatives(item)+", "}}'+
	        '</span>',
	        columnFunctions :	{
	        	boardRepresentatives : function(item){
	        		return item.name; 
	        	}
	        }
	}
	];
	 
	 $scope.refreshAffilates = function(){
		 testLoading.affiliatesGridLoader= false ;
		 $scope.loaderPage = true ;
		 
		 companyFactory.getAffiliatesList($scope.dealId).then(function(data){
			 $scope.dataAffiliates = data;
			 testLoading.affiliatesGridLoader= true ;
			 if(testLoading.shareholdersGridLoaded == true && testLoading.governancesGridLoaded == true && testLoading.affiliatesGridLoader== true){
				 $scope.loaderPage = false ;
			 }
		 });
	 }
	 $scope.refreshAffilates() ; 	 
	 
}).filter('unique', function($filter) {
	 return function (items, field) {
		  var output = []; 
	      var keys = [];
	      
	      angular.forEach(items, function(item) {
	          var key = item[field];
	          var keyDate = $filter('date')(new Date(key), 'MM/dd/yyyy');
	         
	          if(keys.indexOf(keyDate) === -1) {
	              keys.push(keyDate); 
	              output.push(item);
	          }
	      });

	      return output ;   
	 };
})
	