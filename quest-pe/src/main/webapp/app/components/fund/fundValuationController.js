app.controller('fundValuationController',function($scope,$uibModal,$timeout,Valuation,NotificationMsg){
	$scope.itemPerPage = 20;
	var valuationFactory = new Valuation();

	$scope.showGrid = false ;
	$scope.refresh = function(page){
		$scope.showGrid=false;
		$scope.loaderPage = true;
		valuationFactory.getFundValuation($scope.id,page,$scope.itemPerPage).then(function(data){
		$scope.data = data.results;
		$scope.paginationOptions={
				totalItems: data.count,
				getPage:function(newPage,pageSize){
					$scope.refresh(newPage)
				},
				itemsPerPage : $scope.itemPerPage
		}
		$scope.showGrid = true ;
		$scope.loaderPage = false;
		},function(error){
			console.log(error);
		});
		
		$scope.options = {
				edit: function(entity){
					$scope.addFundValuation(entity);
	     		},
				add: function(){
					$scope.addFundValuation();
	     		},
				titles :'valuation',
				content:'valuation',
				scrollable:true,
				withFixedHeader: true,

		};
		$scope.columnDefs = [
	        {
	       	 	field: 'calculationDate',
	       	 	headerCellLabel : 'Date ',
	       	 	type : 'date',
	       	 	cellFilter: 'date:\'dd/MM/yyyy\'',
	       	 	minWidth:'120'
	        },
	        {
	       	 	field: 'totalCommitted',
	       	 	headerCellLabel : 'Total Committed',
	       	 	type : 'number',
	       	 	minWidth:'150',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'paidIn',
	       	 	headerCellLabel : 'Paid-In',
	       	 	type : 'number',
	       	 	minWidth:'120',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'fairValue',
	       	 	headerCellLabel : 'Fair value of portfolio',
	       	 	type: 'number',
	       	 	minWidth:'180',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'otherAssets',
	       	 	headerCellLabel : 'Other Assets',
	       	 	type : 'number',
	       	 	minWidth:'130',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'otherLiabilities',
	       	 	headerCellLabel : 'Other Liabilities',
	       	 	type : 'number',
	       	 	minWidth:'150',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'residualValue',
	       	 	headerCellLabel : 'Residual Value',
	       	 	type : 'number',
	       	 	minWidth:'140',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'distributed',
	       	 	headerCellLabel : 'Distributed',
	       	 	type : 'number',
	       	 	minWidth:'120',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'totalValue', 
	       	 	headerCellLabel : 'Total Value',
	       	 	type : 'number',
	       	 	minWidth:'120',
	       	 	cellTemplate : '<span class="cell-height center-item">'+
	       	 				   '{{row.entity[col.field] | number}}'+
	       	 				   '</span>',
	        },
	        {
	       	 	field: 'grossIrr',
	       	 	headerCellLabel : 'Gross IRR',
	       	 	type : 'number',
	       	 	minWidth:'120'
	        },
	        {
	       	 	field: 'rvpi', 
	       	 	headerCellLabel : 'RVPI',
	       	 	type : 'string',
	       	 	minWidth:'90'
	        },
	        {
	       	 	field: 'dpi',
	       	 	headerCellLabel : 'DPI',
	       	 	type : 'number',
	       	 	minWidth:'80'
	        },
	        {
	       	 	field: 'tvpi',
	       	 	headerCellLabel : 'TVPI',
	       	 	type: 'number',
	       	 	minWidth:'90'
	        },
	        {
	       	 	field: 'netIrr',
	       	 	headerCellLabel : 'Net IRR',
	       	 	type : 'number',
	       	 	minWidth:'100'
	        },
	        {
	        	field: 'netIrrAfterCarried',
	       	 	headerCellLabel : 'Net IRR (after carried)',
	       	 	type : 'number',
	       	 	minWidth:'180'
	        }
		];
	}
	$scope.refresh(1);
	
	$scope.addFundValuation = function (entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundValuation.html',
	        size:'lg',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	entity : function(){
		        	return entity ;
		        },
		        id : function(){
	        		return $scope.id;
	        	}
	        },
	        controller : 'addFundValuationController',
		});
		modalInstance.result.then(function(result){
			$scope.refresh(1);
					NotificationMsg.successMsg('Success','Your changes are saved with success');
			})
	}
	
});