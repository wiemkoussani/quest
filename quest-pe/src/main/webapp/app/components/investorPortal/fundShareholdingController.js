app.controller("fundShareholdingController",function($scope, $timeout, $location, $filter,Fund){
	
	/** Intialization **/
	var fundShareholdingFactory = new Fund();
	
	$scope.fundToSave = {};
	$scope.showGrid = false ;
	$scope.dataShareholders = [];
	$scope.creationDate = new Date();
	$scope.run = function(date){
		 fundShareholdingFactory.getFundShareholdingByFundId($scope.id,date.getTime()).then(function(data){
			 $scope.dataShareholders = data;
//			 $scope.shareholdersDates = [...$scope.dataShareholders];
//			 $scope.allDates = $scope.getDates($scope.dataShareholders);
//			 $scope.allShareholdersDates = [...$scope.allDates];
//			 $scope.dataShareholders = [];
//			 for(var i = 0 ; i < $scope.allShareholdersDates.length ; i++) {
//				 var max = $scope.getMaxDate($scope.allShareholdersDates);
//				 i--;
//				 $scope.filterShareholders(max);
//			 }
		 });
		 
		 $scope.showGrid = true ;
	 }
	$scope.run($scope.creationDate) ; 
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
	 
	
	$scope.columnDefs = [
 	{
 		field: 'investor.institutionName',
 	    headerCellLabel : 'Investor',
 	    type : 'string',
 	    minWidth:'130'
 	},
 	{
 		field: 'closingDate',
 		headerCellLabel : 'Date',
 		type : 'date',
 		cellFilter: 'date:\'dd/MM/yyyy\'',
 		minWidth:'100'
 	},
 	{
 		field: 'closingType.value',
 	    headerCellLabel : 'Closing Type',
 	    type: 'string',
 	    minWidth:'120'
 	},
 	{ 
 		field: 'investorVehicle.name',
 	    headerCellLabel : 'Vehicle',
 	    type : 'string',
 	    minWidth:'100'
 	},
 	{
 		field: 'commitment',
 	    headerCellLabel : 'Commitment FCY (In Mln)',
 	    type : 'string',
 	    minWidth:'200',
 	    cellTemplate : '<span class="cell-height center-item">'+
		  			   '{{row.entity[col.field] | number}}'+
		  			   '</span>'
 	},
 	{
 		field: 'paidIn',
 	    headerCellLabel : 'Paid In FCY (In Mln)',
 	    type : 'string',
 	    minWidth:'190',
 	    cellTemplate : '<span class="cell-height center-item">'+
					  '{{row.entity.stats[col.field] | number}}'+
					  '</span>'
 	},
 	{
 		field: 'distributed',
 	    headerCellLabel : 'Distributed FCY (In Mln)',
 	    type : 'string',
 	    minWidth:'190',
 	    cellTemplate : '<span class="cell-height center-item">'+
		  			   '{{row.entity.stats[col.field] | number}}'+
		  			   '</span>'
 	},
 	{
 		field: 'residualValue', 
 	    headerCellLabel : 'Residual Value',
 	    type : 'string',
 	    minWidth:'140',
 	    cellTemplate : '<span class="cell-height center-item">'+
		  			   '{{row.entity.stats[col.field] | number}}'+
		  			   '</span>'
 	},
 	{
 		field: 'stats.commitmentPortion', 
 	    headerCellLabel : '% Commitment',
 	    type : 'string',
 	    minWidth:'180'
 	}
	];
	
	$scope.options = { 
     		add : function(){
     		},
     		scrollable:true,
     		title:"Shareholding",
    };
	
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
		  var dateOfItem = item.closingDate;
		  
		  if (dateOfItem == dateToSearch) {
			  return item;
		  }
	  });
	  for(var i = 0 ; i < $scope.filteredDates.length ; i++) {
		  if(!$scope.existingName($scope.filteredDates[i]))
			  $scope.dataShareholders.push($scope.filteredDates[i]) ;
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
			if($scope.dataShareholders[i].investor.id === item.investor.id){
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
			dates.push(dataOfDates[i].closingDate);
		}
		return dates;
	};
	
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