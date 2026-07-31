app.controller("activeFundController",function($scope,$uibModal,Fund,$timeout,NotificationMsg){
	/***	initialization	***/
	$scope.loaderPage = true;
	var fundFactory = new Fund();
	$scope.showGrid=false ;
	$scope.itemPerPage = 20;
	$scope.creationDate = new Date();
	$scope.run = function(date){
		
		fundFactory.getFundsByInvestor(1,date.getTime(),$scope.itemPerPage).then(function(data){
			$scope.data = data.results ;
			
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						fundFactory.getFundsByInvestor(newPage,date.getTime(),$scope.itemPerPage).then(function(pageData){
							$scope.data = pageData.results ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : $scope.itemPerPage
			}
			$scope.options = { 
             		edit : function(entity){
             			var link = "investorPortalIndex.html#/fundDetails/profile?id="+entity.id;
             			$window.open(link);
             		},
             		add : function () {
             			
             		},
             		title: "funds",
             		content: "fund",
             		scrollable: true,
             		headerGroupping:true,
             };
			
			$scope.columnDefs = [
			                     {
			                    	 field: 'name',
			                    	 headerCellLabel : 'Fund Short Name ',
			                    	 displayName : 'Fund Short Name ',
			                    	 type : 'string',
			                    	 minWidth:"200",
			                    	 visible:true,
			                    	 category:'none',
			                     },
			                     {
			                    	 field: 'fundStatus.value',
			                    	 headerCellLabel : 'Fund Status',
			                    	 displayName : 'Fund Status',
			                    	 type : 'string',
			                    	 minWidth:"140",
			                    	 visible:true,
			                    	 category:'none',
			                     },
			                     {
			                    	 field: 'totalCommitment',
			                    	 headerCellLabel : 'Fund Commitments',
			                    	 displayName : 'Fund Commitments',
			                    	 type: 'string',
			                    	 minWidth:"160",
			                    	 visible:true,
			                    	 cellTemplate : '<span class="cell-height center-item">'+
									   				'{{row.entity[col.field] | number}}'+
									   				'</span>',
			                    	 category:'none',
			                     },
			                     {
			                    	 field: 'paidIn',
			                    	 headerCellLabel : 'Paid-In',
			                    	 displayName : 'Paid-In',
			                    	 type : 'string',
			                    	 minWidth:"100",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 cellClass:"delimiter-lft",
									 headerCellClass: 'header-col-item',
									 cellTemplate : '<span class="cell-height center-item">'+
									   				'{{row.entity.fundPerformance[col.field] | number}}'+
									   				'</span>',
			                     },
			                     {
			                    	 field: 'distributed',
			                    	 headerCellLabel : 'Distributed',
			                    	 displayName : 'Distributed',
			                    	 type : 'string',
			                    	 minWidth:"120",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 headerCellClass: 'header-col-item',
			                    	 cellTemplate : '<span class="cell-height center-item">'+
						   			   				'{{row.entity.fundPerformance[col.field] | number}}'+
						   			   				'</span>',
			                     },
			                     {
			                    	 field: 'residualValue',
			                    	 headerCellLabel : 'Residual Value',
			                    	 displayName : 'Residual Value',
			                    	 type : 'string',
			                    	 minWidth:"150",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 headerCellClass: 'header-col-item',
			                    	 cellTemplate : '<span class="cell-height center-item">'+
						   			   				'{{row.entity.fundPerformance[col.field] | number}}'+
						   			   				'</span>',
			                     },
			                     {
			                    	 field: 'fundPerformance.dpi',
			                    	 headerCellLabel : 'DPI',
			                    	 displayName : 'DPI',
			                    	 type : 'string',
			                    	 minWidth:"100",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 headerCellClass: 'header-col-item'
			                     },
			                     {
			                    	 field: 'fundPerformance.rvpi', 
			                    	 headerCellLabel : 'RVPI',
			                    	 displayName : 'RVPI',
			                    	 type : 'string',
			                    	 minWidth:"100",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 headerCellClass: 'header-col-item'
			                     },{
			                    	 field: 'fundPerformance.tvpi',
			                    	 headerCellLabel : 'TVPI',
			                    	 displayName : 'TVPI',
			                    	 type: 'string',
			                    	 minWidth:"100",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 headerCellClass: 'header-col-item'
			                     },
			                     {
			                    	 field: 'netIrr',
			                    	 headerCellLabel : 'Net IRR',
			                    	 displayName : 'Net IRR',
			                    	 type : 'string',
			                    	 minWidth:"100",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 headerCellClass: 'header-col-item'
			                     },
			                     {
			                    	 field: 'investedCapital',
			                    	 headerCellLabel : 'Invested Capital',
			                    	 displayName : 'Invested Capital',
			                    	 type : 'string',
			                    	 minWidth:"150",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Net Performance',
			                    	 headerCellClass: 'header-col-item',
			                    	 cellTemplate : '<span class="cell-height center-item">'+
						   			   				'{{row.entity[col.field] | number}}'+
						   			   				'</span>',
			                     },
			                     {
			                    	 field: 'realisedValue',
			                    	 headerCellLabel : 'Realised Value',
			                    	 displayName : 'Realised Value',
			                    	 type : 'string',
			                    	 minWidth:"140",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Gross Performance',
			                    	 cellClass: 'delimiter-lft',
									 headerCellClass: 'header-col-item delimter-header',
									 cellTemplate : '<span class="cell-height center-item">'+
						   			   				'{{row.entity[col.field] | number}}'+
						   			   				'</span>',
			                    	
			                     },
			                     {
			                    	 field: 'unrealizedValue',
			                    	 headerCellLabel : 'Unrealized Value',
			                    	 displayName : 'Unrealized Value',
			                    	 type : 'string',
			                    	 minWidth:"160",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Gross Performance',
			                    	 headerCellClass: 'header-col-item',
			                    	 cellTemplate : '<span class="cell-height center-item">'+
						   			   				'{{row.entity[col.field] | number}}'+
						   			   				'</span>',
			                    	 
			                     },
			                     {
			                    	 field: 'totalValue', 
			                    	 headerCellLabel : 'Total Value',
			                    	 displayName : 'Total Value',
			                    	 type : 'string',
			                    	 minWidth:"120",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Gross Performance',
			                    	 headerCellClass: 'header-col-item',
			                    	 cellTemplate : '<span class="cell-height center-item">'+
						   			   				'{{row.entity[col.field] | number}}'+
						   			   				'</span>',
			                    	 
			                     },
			                     {
			                    	 field: 'mainMail',
			                    	 headerCellLabel : 'Gross MOIC',
			                    	 displayName : 'Gross MOIC',
			                    	 type : 'string',
			                    	 minWidth:"120",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category : 'Gross Performance',
									 headerCellClass: 'header-col-item'
			                    	 
			                     },
			                     {
			                    	 field: 'grossIrr',
			                    	 headerCellLabel : 'Gross IRR',
			                    	 displayName : 'Gross IRR',
			                    	 type : 'string',
			                    	 minWidth:"120",
			                    	 visible:true,
			                    	 enableColumnResizing:false,
			                    	 category:'Gross Performance',
			                    	 category : 'Gross Performance',
									 headerCellClass: 'header-col-item'
			                     }
			                     ];
			                 	
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
			
		},function(error){
			console.log(error);
		});
	}
	
	$scope.run($scope.creationDate);
	
	
})