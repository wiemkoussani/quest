app.controller('mainFundValuationController',function($scope,$uibModal,$timeout,Valuation,NotificationMsg){
	var valuationFactory = new Valuation();
	$scope.itemsPerPage = 20;
	$scope.columnDefs = [
        {
       	 field: 'calculationDate',
       	 headerCellLabel : 'Date ',
       	 type: 'date',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
       	 minWidth: '120'
        },
        {
       	 field: 'fund.name',
       	 displayName: 'Fund Name ',
       	 headerCellLabel : 'Fund Name ',
       	 type: 'string',
       	 minWidth: '130'
        },
        {
       	 field: 'totalCommitted',
       	 headerCellLabel : 'Total Committed',
       	 type : 'number',
       	 minWidth: '160',
       	 cellTemplate : '<span class="cell-height center-item">'+
			   		    '{{row.entity[col.field] | number}}'+
			   		    '</span>',
        },
        {
       	 field: 'paidIn',
       	 headerCellLabel : 'Paid-In',
       	 type: 'number',
       	 minWidth: '100',
       	 cellTemplate : '<span class="cell-height center-item">'+
			   			'{{row.entity[col.field] | number}}'+
			   			'</span>',
        },
        {
       	 field: 'fairValue',
       	 headerCellLabel: 'Fair value of portfolio',
       	 type: 'number',
       	 minWidth: '180',
       	cellTemplate : '<span class="cell-height center-item">'+
       				   '{{row.entity[col.field] | number}}'+
       				   '</span>',
        },
        {
       	 field: 'otherAssets',
       	 headerCellLabel: 'Other Assets',
       	 type: 'number',
       	 minWidth: '130',
       	 cellTemplate : '<span class="cell-height center-item">'+
			   			'{{row.entity[col.field] | number}}'+
			   			'</span>',
        },
        {
       	 field: 'otherLiabilities',
       	 headerCellLabel : 'Other Liabilities',
       	 type: 'number',
       	 minWidth: '150',
       	 cellTemplate : '<span class="cell-height center-item">'+
			   			'{{row.entity[col.field] | number}}'+
			   			'</span>',
        },
        {
       	 field: 'residualValue',
       	 headerCellLabel : 'Residual Value',
       	 type: 'number',
       	 minWidth: '140',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>',
       	 
        },
        {
       	 field: 'distributed',
       	 headerCellLabel : 'Distributed',
       	 type: 'number',
       	 minWidth: '120',
       	 cellTemplate : '<span class="cell-height center-item">'+
			   			'{{row.entity[col.field] | number}}'+
			   			'</span>',
        },
        {
       	 field: 'totalValue', 
       	 headerCellLabel : 'Total Value',
       	 type: 'number',
       	 minWidth: '120',
       	 cellTemplate : '<span class="cell-height center-item">'+
       	 				'{{row.entity[col.field] | number}}'+
       	 				'</span>',
        },
        {
       	 field: 'grossIrr',
       	 headerCellLabel : 'Gross IRR',
       	 type: 'number',
       	 minWidth: '110'
        },
        {
       	 field: 'rvpi', 
       	 headerCellLabel : 'RVPI',
       	 type : 'number',
       	 minWidth:'100'
        },
        {
       	 field: 'dpi',
       	 headerCellLabel : 'DPI',
       	 type : 'number',
       	 minWidth:'100'
        },
        {
       	 field: 'tvpi',
       	 headerCellLabel : 'TVPI',
       	 type: 'number',
       	 minWidth:'100'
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
	$scope.showGrid = false ;
	$scope.refresh = function(page,itemsPerPage){
		$scope.loaderPage = true;
		valuationFactory.getAllValuation(page,itemsPerPage).then(function(data){
		$scope.data = data.results;
		$scope.paginationOptions={
				totalItems: data.count,
				getPage:function(newPage,pageSize){
					$scope.refresh(newPage,$scope.paginationOptions.itemsPerPage);
				},
				itemsPerPage :itemsPerPage
		};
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
				content:'valution',
				scrollable:true,
				headerGroupping:false,
				withFixedHeader: true
		}
	}
	$scope.data=[];
	$scope.refresh(1,$scope.itemsPerPage);
	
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
			$scope.refresh(1,$scope.itemsPerPage);
					NotificationMsg.successMsg('Success','Your changes are saved with success');
			})
	}
	

});