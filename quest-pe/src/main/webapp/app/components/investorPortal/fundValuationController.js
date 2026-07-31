app.controller('fundValuationController', function($scope,Fund){
	$scope.showGrid = false ;
	$scope.itemPerPage = 20;
	var valuationFactory = new Fund();
	$scope.columnDefs = [
        {
       	 field: 'calculationDate',
       	 headerCellLabel : 'Date ',
       	 type : 'date',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
       	 width:'120'
        },
        {
       	 field: 'totalCommitted',
       	 headerCellLabel : 'Total Committed',
       	 type : 'string',
       	 width:'130',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'paidIn',
       	 headerCellLabel : 'Paid-In',
       	 type : 'string',
       	 width:'120',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'fairValue',
       	 headerCellLabel : 'Fair value of portfolio',
       	 type: 'string',
       	 width:'150',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'otherAssets',
       	 headerCellLabel : 'Other Assets',
       	 type : 'string',
       	 width:'120',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'otherLiabilities',
       	 headerCellLabel : 'Other Liabilities',
       	 type : 'string',
       	 width:'130',
       	cellTemplate : '<span class="cell-height center-item">'+
       				   '{{row.entity[col.field] | number}}'+
       				   '</span>'
        },
        {
       	 field: 'residualValue',
       	 headerCellLabel : 'Residual Value',
       	 type : 'string',
       	 width:'120',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'distributed',
       	 headerCellLabel : 'Distributed',
       	 type : 'string',
       	 width:'100'
        },
        {
       	 field: 'totalValue', 
       	 headerCellLabel : 'Total Value',
       	 type : 'string',
       	 width:'120',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>'
        },
        {
       	 field: 'grossIrr',
       	 headerCellLabel : 'Gross IRR',
       	 type : 'string',
       	 width:'120'
        },
        {
       	 field: 'rvpi', 
       	 headerCellLabel : 'RVPI',
       	 type : 'string',
       	 width:'75'
        },
        {
       	 field: 'dpi',
       	 headerCellLabel : 'DPI',
       	 type : 'string',
       	 width:'75'
        },
        {
       	 field: 'tvpi',
       	 headerCellLabel : 'TVPI',
       	 type: 'string',
       	 width:'75'
        },
        {
       	 field: 'netIrr',
       	 headerCellLabel : 'Net IRR',
       	 type : 'string',
       	 width:'100'
        },
        {
       	 field: 'mainMail',
       	 headerCellLabel : 'Net IRR (after carried)',
       	 type : 'string',
       	 width:'150'
        }
	];
	
	$scope.refresh = function(page){
		valuationFactory.getFundValuation($scope.id,page,$scope.itemPerPage).then(function(data){
		console.log(data);
		$scope.data = data.results;
		$scope.paginationOptions={
				totalItems: data.count,
				getPage:function(newPage,pageSize){
					$scope.refresh(newPage)
				},
				itemsPerPage : $scope.itemPerPage
		}
		$scope.showGrid = true ;
		},function(error){
			console.log(error);
		});
		
		$scope.options = {
				add: function(){
	     		},
				titles :'valuation',
				scrollable:true
		}
	}
	$scope.refresh(1);
	
	
})