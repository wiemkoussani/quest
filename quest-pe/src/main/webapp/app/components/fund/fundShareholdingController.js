app.controller('fundShareholdingController',function($scope,$uibModal,uiGridConstants, $timeout, $location, $filter,FundShareholding,NotificationMsg){
	
	/** Intialization **/
	var fundShareholdingFactory = new FundShareholding();
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.fundToSave = {};
	$scope.itemPerPage=20;
	$scope.showGrid = false ;
	$scope.dataShareholders = [];
	$scope.creationDate = new Date();
	$scope.refreshGrid = function(page,date){
//		$scope.showGrid = false ;
		$scope.loaderPage = true ;
		var creationDate = date.setHours(0,0,0,0);
		 fundShareholdingFactory.getFundShareholdingByFundId($scope.id,creationDate,page).then(function(data){
			 $scope.dataShareholders = data.results;	
			/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(page){
//    					currentPage = page;
    					$scope.refreshGrid(page,$scope.creationDate) ;
    				},
    				itemsPerPage : $scope.itemPerPage
    		};
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.run = function(date){
		$scope.refreshGrid(1,date);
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
 		field: 'investor.shortName',
 		displayName: 'Investor',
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
 		displayName: 'Closing Type',
 	    headerCellLabel : 'Closing Type',
 	    type: 'string',
 	    minWidth:'120',
 	},
 	{
 		field: 'commitment',
 		displayName:'Commitment FCY',
 	    headerCellLabel : 'Commitment FCY',
 	    type : 'number',
 	    minWidth:'180',
 	    cellTemplate : '<span class="cell-height center-item">'+
		   	'{{row.entity[col.field] | number}}'+
		   '</span>',
	   footerCellTemplate: '<span class="cell-height center-item">'+
		'{{col.getAggregationValue() | number:2 }}'+
		'</span>',
	   aggregationType: uiGridConstants.aggregationTypes.sum
 	},
 	{
 		field: 'stats.commitmentPortion', 
 		displayName:'% Commitment',
 	    headerCellLabel : '% Commitment',
 	    type : 'number',
 	    minWidth:'150',
 	},
 	{
 		field: 'stats.paidIn',
 	    headerCellLabel : 'Paid In FCY ',
 	    name : 'paidIn',
 	    type : 'number',
 	    minWidth:'90',
 	    cellTemplate : '<span class="cell-height center-item">'+
	   	'{{row.entity.stats[col.name] | number}}'+
	   '</span>',
	   footerCellTemplate: '<span class="cell-height center-item">'+
		'{{col.getAggregationValue() | number:2 }}'+
		'</span>',
		aggregationType: uiGridConstants.aggregationTypes.sum
 	},
 	{
 		field: 'stats.distributed',
 	    headerCellLabel : 'Distributed FCY (In Mln)',
 	    type : 'number',
 	    name : 'distributed',
 	    minWidth:'190',
 	    cellTemplate : '<span class="cell-height center-item">'+
	   	'{{row.entity.stats[col.name] | number}}'+
	   '</span>',
	   footerCellTemplate: '<span class="cell-height center-item">'+
		'{{col.getAggregationValue() | number:2 }}'+
		'</span>',
		aggregationType: uiGridConstants.aggregationTypes.sum
 	},
 	{
 		field: 'stats.residualValue', 
 	    headerCellLabel : 'Residual Value',
 	    type : 'number',
 	    minWidth:'150',
 	    name : 'residualValue',
 	    cellTemplate : '<span class="cell-height center-item">'+
	   	'{{row.entity.stats[col.name] | number}}'+
	   '</span>',
	   footerCellTemplate: '<span class="cell-height center-item">'+
		'{{col.getAggregationValue() | number:2 }}'+
		'</span>',
		aggregationType: uiGridConstants.aggregationTypes.sum
 	},
 	{
 		field: 'stats.dpi', 
 	    headerCellLabel : 'DPI',
 	    type : 'number',
 	    minWidth:'60',
 	    name : 'dpi',
 	    cellTemplate : '<span class="cell-height center-item">'+
	   	'{{row.entity.stats[col.name] | number}}'+
	   '</span>',
	   footerCellTemplate: '<span class="cell-height center-item">'+
		'{{col.getAggregationValue() | number:2 }}'+
		'</span>',
		aggregationType: uiGridConstants.aggregationTypes.sum
 	},
 	{
 		field: 'stats.rvpi', 
 	    headerCellLabel : 'RVPI',
 	    type : 'number',
 	    minWidth:'60',
 	    name : 'rvpi',
 	    cellTemplate : '<span class="cell-height center-item">'+
	   	'{{row.entity.stats[col.name] | number}}'+
	   '</span>',
	   footerCellTemplate: '<span class="cell-height center-item">'+
		'{{col.getAggregationValue() | number:2 }}'+
		'</span>',
		aggregationType: uiGridConstants.aggregationTypes.sum
 	},
 	{
 		field: 'stats.tvpi', 
 	    headerCellLabel : 'TVPI',
 	    type : 'number',
 	    minWidth:'60',
 	    name : 'tvpi',
 	    cellTemplate : '<span class="cell-height center-item">'+
	   	'{{row.entity.stats[col.name] | number}}'+
	   '</span>',
	   footerCellTemplate: '<span class="cell-height center-item">'+
		'{{col.getAggregationValue() | number:2 }}'+
		'</span>',
		aggregationType: uiGridConstants.aggregationTypes.sum
 	}
	];
	
	
	
	/** Modal Add new FundShareholding **/
	$scope.addFundShareholding = function(entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundShareholding.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
		        entity : function(){
		        	return angular.copy(entity) ;
		        },
		        id : function(){
	        		return $scope.id;
	        	},
	        },
	        controller : 'addFundShareholdingController',
	      });
		  modalInstance.result.then(function(result){
//				fundShareholdingFactory.getFundShareholdingByFundId($scope.id,$scope.creationDate.getTime(),1).then(function(data){
//					$scope.data = data.results ;
//				});
					$scope.run($scope.creationDate) ; 
					NotificationMsg.successMsg('Success','Your changes are saved with success');
			});
    }
	
	
	$scope.options = { 
     		edit : function(entity){
     			$scope.addFundShareholding(entity);
     		},
     		add : function(){
     			$scope.addFundShareholding();
     		},
     		remove : function(row){
				var message="Do you really want to delete this Fund Shareholding ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertFundList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertFundListController',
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
    				fundShareholdingFactory.removeFundShareholding(row.id).then(function(data){
    				$scope.showGrid = false ;
    				$scope.run($scope.creationDate) ;
    				})
    			})
				
			},
     		title:"shareholders",
     		content:"shareholder",
     		scrollable:true,
     		withFixedHeader: true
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
});