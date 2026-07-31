app.controller("profileFundsSummaryController",function($scope,$uibModal,Investor,NotificationMsg){
	
	var investorFactory = new Investor();
	$scope.itemsPerPage = 20;
	$scope.creationDate=new Date();
	$scope.summaryColumnDefs=[
		{
			field : 'fund.name',
			type : 'string',
		    headerCellLabel :'Fund name',
		    minWidth:'110'
		},
		{
	 		field: 'stats.commitmentPortion', 
	 	    headerCellLabel : '% Commitment',
	 	    type : 'number',
	 	    minWidth:'120'
	 	},
	 	{
	 		field: 'commitment',
	 	    headerCellLabel : 'Com.FCY (In Min)',
	 	    type : 'number',
	 	    minWidth:'130',
	 	    cellTemplate : '<span class="left-item">'+
			   			   '{{row.entity[col.field] | number}}'+
			   			   '</span>'
	 	},
	 	{
	 		field: 'stats.paidIn',
	 	    headerCellLabel : 'Paid.FCY (In Min)',
	 	    name : 'paidIn',
	 	    type : 'number',
	 	    minWidth:'130',
	 	    cellTemplate : '<span class="left-item">'+
			   '{{row.entity.stats[col.name] | number}}'+
			   '</span>'
	 	},
	 	{
	 		field: 'stats.distributed',
	 	    headerCellLabel : 'Dist.FCY (In Min)',
	 	    type : 'number',
	 	    minWidth:'130',
	 	    name : 'distributed',
	 	    cellTemplate : '<span class="left-item" >'+
		   '{{row.entity.stats[col.name] | number}}'+
		   '</span>'
	 	},
	 	{
	 		field: 'stats.residualValue', 
	 	    headerCellLabel : 'Residual Value',
	 	    type : 'number',
	 	    minWidth:'120',
	 	    name : 'residualValue',
	 	    cellTemplate : '<span class="left-item">'+
		   '{{row.entity.stats[col.name] | number}}'+
		   '</span>'
	 	},
		{
			field : 'stats.dpi',
			type : 'number',
		    headerCellLabel :'DPI',
		    minWidth:'60',
	 	    name : 'dpi',
	 	    cellTemplate : '<span class="left-item">'+
		   '{{row.entity.stats[col.name] | number:2}}'+
		   '</span>'
		},
		{
			field : 'stats.rvpi',
			type : 'number',
		    headerCellLabel :'RVPI',
		    minWidth:'70',
	 	    name : 'rvpi',
	 	    cellTemplate : '<span class="cell-height left-item">'+
		   '{{row.entity.stats[col.name] | number:2}}'+
		   '</span>'
		},
		{
			field : 'stats.tvpi',
			type : 'number',
		    headerCellLabel :'TVPI',
		    minWidth:'80',
	 	    name : 'tvpi',
	 	    cellTemplate : '<span class="cell-height left-item">'+
		   '{{row.entity.stats[col.name] | number:2}}'+
		   '</span>'
		},
		];

		$scope.refreshGrid = function(page,itemsPerPage){
			investorFactory.getSummary($scope.investorId,page,itemsPerPage,$scope.creationDate.getTime()).then(function(data){
				$scope.data = data.results;
				$scope.paginationOptions={
						totalItems: data.count,
						getPage:function(newPage){
							$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) 
						},
						itemsPerPage : itemsPerPage
				}
				$scope.showGrid=true ;
				$scope.loaderPage = false;
			})
		}
		
		$scope.refreshGrid(1,$scope.itemsPerPage) ;
		
		$scope.summaryOptions= {
				add : function () {
				},
				scrollable:true,
				title : "summary",
		}
});