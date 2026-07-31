app.controller('valuationController', function($scope,Valuation){
	$scope.showGrid = false ;
	$scope.itemsPerPage = 20;
	var valuationFactory = new Valuation();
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
	       	 type : 'string',
	       	 minWidth:'160'
        },
        {
	       	 field: 'paidIn',
	       	 headerCellLabel : 'Paid-In',
	       	 type : 'string',
	       	 minWidth:'120'
        },
        {
	       	 field: 'fairValue',
	       	 headerCellLabel : 'Fair value of portfolio',
	       	 type: 'string',
	       	 minWidth:'180'
        },
        {
	       	 field: 'otherAssets',
	       	 headerCellLabel : 'Other Assets',
	       	 type : 'string',
	       	 minWidth:'140'
        },
        {
	       	 field: 'otherLiabilities',
	       	 headerCellLabel : 'Other Liabilities',
	       	 type : 'string',
	       	 minWidth:'140'
        },
        {
	       	 field: 'residualValue',
	       	 headerCellLabel : 'Residual Value',
	       	 type : 'string',
	       	 minWidth:'140'
        },
        {
	       	 field: 'distributed',
	       	 headerCellLabel : 'Distributed',
	       	 type : 'string',
	       	 minWidth:'130'
        },
        {
	       	 field: 'totalValue', 
	       	 headerCellLabel : 'Total Value',
	       	 type : 'string',
	       	 minWidth:'120'
        },
        {
	       	 field: 'grossIrr',
	       	 headerCellLabel : 'Gross IRR',
	       	 type : 'string',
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
	       	 type : 'string',
	       	 minWidth:'75'
        },
        {
	       	 field: 'tvpi',
	       	 headerCellLabel : 'TVPI',
	       	 type: 'string',
	       	 minWidth:'90'
        },
        {
	       	 field: 'netIrr',
	       	 headerCellLabel : 'Net IRR',
	       	 type : 'string',
	       	 minWidth:'100'
        },
        {
	       	 field: 'mainMail',
	       	 headerCellLabel : 'Net IRR (after carried)',
	       	 type : 'string',
	       	 minWidth:'175'
        }
	];
	
	$scope.refresh = function(page,itemsPerPage){
		$scope.loaderPage = true ;
		valuationFactory.getValuationByInvestor(page).then(function(data){
			$scope.data = data.results;
			$scope.paginationOptions = {
					totalItems: data.count,
					getPage:function(newPage){
						$scope.refresh(newPage, $scope.paginationOptions.itemsPerPage);
					},
					itemsPerPage :itemsPerPage
			}
			$scope.showGrid = true ;
			$scope.loaderPage = false ;
		},function(error){
			console.log(error);
		});
	}
	
	$scope.options = {
			add: function(){
     		},
			titles :'valuation',
			scrollable:true
	}
	$scope.refresh(1,$scope.itemsPerPage);
	
	
})