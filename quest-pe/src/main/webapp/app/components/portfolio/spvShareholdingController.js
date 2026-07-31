app.controller("spvShareholdingController",function ($scope, $uibModal, $timeout, $location,SPV,$filter,NotificationMsg,RedirectionFactory,uiGridConstants) {
	/** Initialization **/
	
	
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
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
		var results = []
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
	  for(var i = 0 ; i < $scope.dataShareholders.length-1 ; i++) {
		  var max = i;
		  for(j = i + 1; j<$scope.dataShareholders.length;j++){
			  if($scope.dataShareholders[j].hold>$scope.dataShareholders[i].hold)
				  max = j;
		  }
		  if(max != i){
			  var temp = $scope.dataShareholders[i];
			  $scope.dataShareholders[i] = $scope.dataShareholders[max];
			  $scope.dataShareholders[max] = temp;
		  }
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
			if($scope.dataShareholders[i].shareholder != null && item.shareholder != 	null){
				if($scope.dataShareholders[i].shareholder.name === item.shareholder.name){
					return true;
				}
			}else if($scope.dataShareholders[i].shareholder == null && item.shareholder ==null){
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
	$scope.testLoading = {shareholdersGridLoaded : true } ;
	
	$scope.dataShareholders = [];
	$scope.dataDirectorBoardMembers = [];
	$scope.dataAuditMembers = [];
	$scope.dataRemunerationMembers = [];
	$scope.dataStrategicMembers = [];
	$scope.dataAffiliates = [];
	$scope.dataShareholdingStats = {id:"",shareCapital:undefined,totalNbOfShares:undefined,nominalValue:undefined,remainingNumberOfshares:undefined};
	$scope.dataAllShareholders = [];
	$scope.datesOfAllShareholdres=[];
     var spvFactory= new SPV();
	 var getSpvId = function(){
			var params = $location.search();
			if(params && params.id){
				return params.id;
			}
			return null;
		};
	 $scope.spvId = getSpvId();
	 /************		Shareholders	*************/
	 $scope.columnDefsShareholders = [
		{
			field: 'displayShareholderName()',
			displayName:'Name',
		    headerCellLabel : 'Name',
		    type : 'string',
		    minWidth:'120'
		},
		{
			field: 'type.value',
			displayName:'Shareholding Type',
		    headerCellLabel : 'Shareholding Type',
		    type : 'string',
		    minWidth:'130'
		},
		{
			field: 'date',
		    headerCellLabel : 'Date',
		    type: 'date',
		    cellFilter: 'date:\'dd/MM/yyyy\'',
		    minWidth:'110'
		},
		{
			field: 'sharesCount',
		    headerCellLabel : 'Number of shares',
		    type : 'number',
		    minWidth:'110',
		    visible:true,
		    cellTemplate : '<span class="left-item">'+
			   '{{grid.getCellValue(row, col) | number }}'+
			   '</span>',
		    footerCellTemplate: '<span class="left-item" style="text-align: inherit;">'+
			'{{col.getAggregationValue() | number }}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'hold',
		    headerCellLabel : 'Hold',
		    type : 'number',
		    minWidth:'110',
		    cellTemplate : '<span class="left-item" ng-show="row.entity.id">'+
			   '{{grid.getCellValue(row, col)+"%"}}'+
			   '</span>',
			footerCellTemplate: '<span class="left-item">'+
				'{{col.getAggregationValue()+"%"}}'+
				'</span>',   
			aggregationType:function(){
				var percent=0;
				var sumNumberOfShares=$scope.getTotalShares();
				if($scope.dataShareholdingStats.totalNbOfShares!=0)
					percent= sumNumberOfShares*100/$scope.dataShareholdingStats.totalNbOfShares;					
				return percent;
			},
		},
		{
		field: 'expected',
		displayName:'Expected',
	    headerCellLabel :'<span class="ui-grid-header-cell-label"  title="Fully diluted/post conversion/post adjustement">Expected</span>',
	    type : 'number',
	    minWidth:'110',
	    cellTemplate: '<span class="left-item" ng-show="row.entity.id">'+
		  '{{grid.getCellValue(row, col)==null?"-":grid.getCellValue(row, col)+"%"}}'+
        '</span>'
	}
		
	];
	 $scope.refreshShareholders = function(){
		 $scope.testLoading.shareholdersGridLoaded = false ;
		 $scope.loaderPage = true ; 
		 
		 spvFactory.getShareholdersList($scope.spvId).then(function(data){
			 angular.forEach(data,function(row){
				  row.displayShareholderName = function(){
				    if(row.shareholder == undefined)
				    	return "Other Shareholder";
				    else
				    	return row.shareholder.name;
				  };
				});
			 $scope.dataAllShareholders=data;
			 $scope.datesOfAllShareholdres=$scope.getDates(data);
			 $scope.dataShareholders = data;
			 $scope.shareholdersDates = [...$scope.dataShareholders];
			 $scope.allDates = $scope.getDates($scope.dataShareholders);
			 $scope.allShareholdersDates = [...$scope.allDates];
			 $scope.dataShareholders = [];
			 /****/
			 var allDates2=$scope.getDates($scope.dataAllShareholders);
			 $scope.dataShareholdingStats.remainingNumberOfshares= $scope.dataShareholdingStats.totalNbOfShares;
			 var maxDate=$scope.getMaxDate(allDates2);
			 for(var i = 0 ; i < $scope.dataAllShareholders.length ; i++) {
			 if($scope.dataAllShareholders[i].date === maxDate){
				 $scope.dataShareholdingStats.remainingNumberOfshares-=$scope.dataAllShareholders[i].sharesCount;
			 } 
		 }
			 
			 if((typeof $scope.dataShareholdingStats.id )!="string")
			 { 	
				 spvFactory.saveShareholdingStats($scope.spvId,$scope.dataShareholdingStats).then(function(data){
					 $scope.dataShareholdingStats=data;
				 });
			 }
			 /***/
			 for(var i = 0 ; i < $scope.allShareholdersDates.length ; i++) {
				 var max = $scope.getMaxDate($scope.allShareholdersDates);
				 i--;
				 $scope.filterShareholders(max);
			 }
			 $scope.testLoading.shareholdersGridLoaded = true ;
			 
			 if($scope.testLoading.shareholdersGridLoaded == true && $scope.testLoading.governancesGridLoaded == true && $scope.testLoading.affiliatesGridLoader== true){
				 $scope.loaderPage = false ;
				 var percent=0;
				 var sumNumberOfShares=$scope.getTotalShares();
				 if($scope.dataShareholdingStats.totalNbOfShares!=0)
					 percent= sumNumberOfShares*100/$scope.dataShareholdingStats.totalNbOfShares;
				 if(percent>100){
					 var message="You have surpassed 100% !";
					 var modalInstance = $uibModal.open({
						 templateUrl: 'alertAddImpact.html',
						 backdrop : false,
						 windowClass: 'modal-1',
						 controller : 'alertAddImpactController',
						 resolve :{
							 message:function(){
								 return message;
							 },
						 }
					 });
					 modalInstance.result.then(function(result){
						 if(result == true){
							 return;
						 }
					 })
				 }
			 }
		 });
		 
		 spvFactory.getShareholdingStats($scope.spvId).then(function(data){
			 $scope.dataShareholdingStats=data;
		 }); 
	 }
	 $scope.refreshShareholders();
	 /*******************************************************************************************************************************************/
	 $scope.shareholdersOptions= {
			 edit : function(entity){
				 $scope.addShareholders(entity) ;
			 },
			 add : function (){
				 $scope.addShareholders();
			 },
			 remove : function(row){
				 var message="Do you really want to delete this Shareholder ?";
				 var popupType = popupTypesEnum.CONFIRMATION;
				 var modalInstance = $uibModal.open({
					 templateUrl: 'alertPortfolioList.html',
					 backdrop : false,
					 windowClass: 'modal-1',
					 controller :  'alertPortfolioListController',
					 resolve :{
						 message:function(){
							 		return message;
				 				},
				 		popupType: function(){
				 					return popupType;
				 					},
				 				}
				 });
				 modalInstance.result.then(function(){
					 	spvFactory.removeShareholding(row.id).then(function(data){
					 		$scope.refreshShareholders();
					 		})
					 	})
					},
			 
			 scrollable:true,
			 title:"shareholders",
			 content:"shareholder"

		}


	 $scope.addShareholders = function(shareholder){
		// if($scope.dealId){
			 var modalInstance = $uibModal.open({
				 templateUrl: 'addShareholdersSpv.html',
				 backdrop : false,
				 windowClass: 'modal-1',
				 controller : 'addShareholdersSpvController',
				 resolve : {
					 shareholderToEdit: function(){
						 var shareholderCone = angular.copy(shareholder);
						 return shareholderCone ;
					 },
					 spvId : function(){
						 return  $scope.spvId ;
					 },
					 sharholders : function(){
						 return   $scope.dataShareholders ;
					 },
					 allShareholders : function(){
						 return   $scope.shareholdersDates ;
					 }
				 },
			 });
			 modalInstance.result.then(function(result){
				 if(result){
					 $scope.date = result.date;
					 $scope.testLoading.shareholdersGridLoaded = false ;
					 $scope.loaderPage = true ; 
					 if(result.date>$scope.getMaxDate($scope.datesOfAllShareholdres) || result.date === $scope.getMaxDate($scope.datesOfAllShareholdres)){
						 $scope.updateRemaingNbOfShares();
					 }
					 $scope.refreshShareholders();
					 $scope.scrollToLeft('next');
					 NotificationMsg.successMsg('Success','Shareholder is successfully saved');
				 }
			 });
		// }
	 };
	 $scope.shareholdersControl = {addFunction: $scope.addShareholders};
	 
	 $scope.editShareholdingStats=function(){
			if($scope.spvId){
				 var modalInstance = $uibModal.open({
					 templateUrl: 'addShareholdingSPVStats.html',
					 backdrop : false,
					 windowClass: 'modal-1',
					 controller : 'addShareholdingSPVStatsController',
					 resolve : {
						 shareholdingStatsToEdit: function(){
							 var shareholdingStatsCone = angular.copy($scope.dataShareholdingStats);
							 return shareholdingStatsCone ;
						 },
						 spvId : function(){
							 return  $scope.spvId ;
						 },
					 }
				 });
				 modalInstance.result.then(function(result){
					 if(result){
						 $scope.dataShareholdingStats=result;
						 $scope.updateRemaingNbOfShares();
						 NotificationMsg.successMsg('Success','Shareholding stats is successfully saved');
						 $scope.refreshShareholders() ;
					 }
				 });			 
			 }
		}
	 $scope.updateRemaingNbOfShares=function(){
			var allDates=$scope.getDates($scope.dataAllShareholders);
			$scope.dataShareholdingStats.remainingNumberOfshares= $scope.dataShareholdingStats.totalNbOfShares;
			var maxDate=$scope.getMaxDate(allDates);
			for(var i = 0 ; i < $scope.dataAllShareholders.length ; i++) {
				 if($scope.dataAllShareholders[i].date === maxDate){
					 $scope.dataShareholdingStats.remainingNumberOfshares-=$scope.dataAllShareholders[i].sharesCount;
				 } 
			 }
			 spvFactory.saveShareholdingStats($scope.spvId,$scope.dataShareholdingStats).then(function(data){
				 $scope.shareholdingStats=data;
			 });
		}
	
	
	
	 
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
});