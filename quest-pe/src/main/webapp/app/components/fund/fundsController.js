app.controller('fundsController',function($scope, $uibModal,$window,uiGridConstants, Fund, $timeout, NotificationMsg) {
	/** * initialization ** */
	$scope.loaderPage = true;
	var fundFactory = new Fund();
	$scope.showGrid = false;
	$scope.itemPerPage = 20;
	$scope.currentPage = 1;
	$scope.creationDate = new Date();
	$scope.HasAddFundPermission = false;
	$scope.HasRemoveFundPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles == null){
		$scope.roles = JSON.parse(localStorage.getItem('roles'));
	}
	
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addFund"){
			$scope.HasAddFundPermission=true;
		}
		if($scope.roles[i]=="removeFund"){
			$scope.HasRemoveFundPermission=true;
		}
	}
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	 var myAwesomeSortFn = function(a, b, rowA, rowB, direction){
	        if (a === b) return 0;
	        if (a < b) return -1;
	        return srirachaSauce;
	    };
	    
	    $scope.options = {
				edit : function(entity) {
					
					if($scope.HasAddFundPermission){
						var link = "fundsIndex.html#/fundDetails/profile?id="
							+ entity.id;
						$window.open(link);
	     			}else{
	     				var message="Sorry you do not have permission to edit funds";
						var popupType = popupTypesEnum.WARNING;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertFundList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertFundListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
	     			}
				},
				add : function() {
				},
				remove : function(row){
	    			fundFactory.verifieFundExistence(row.id).then(function(data){
					if(!data.exist){
						if($scope.HasRemoveFundPermission){
							var message="Do you really want to delete this fund ?";
							var popupType = popupTypesEnum.CONFIRMATION;
			    			var modalInstance = $uibModal.open({
			    				templateUrl: 'alertFundList.html',
			    				backdrop : false,
			    				windowClass: 'modal-1',
			    				controller : 'alertFundListController',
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
			    				fundFactory.removeFund(row.id).then(function(data){
			    				$scope.run($scope.creationDate);
			    				})
			    			})
						}else{
							var message="Sorry you do not have permission to edit funds";
							var popupType = popupTypesEnum.WARNING;
			    			var modalInstance = $uibModal.open({
			    				templateUrl: 'alertFundList.html',
			    				backdrop : false,
			    				windowClass: 'modal-1',
			    				controller : 'alertFundListController',
			    				resolve :{
			    					message:function(){
			    						return message;
			    					},
			    					popupType: function(){
			    						return popupType;
			    					},
			    				}
			    			});
						}
					
						}else{
							var message="This fund can not be deleted!";
							var popupType = popupTypesEnum.WARNING;
			    			var modalInstance = $uibModal.open({
			    				templateUrl: 'alertFundList.html',
			    				backdrop : false,
			    				windowClass: 'modal-1',
			    				controller : 'alertFundListController',
			    				resolve :{
			    					message:function(){
			    						return message;
			    					},
			    					popupType: function(){
			    						return popupType;
			    					},
			    				}
			    			});
						}
	    		});
	    			},
				title : "funds",
				content : "fund",
				scrollable : true,
				headerGroupping : true,
		      	withFixedHeader: true,
		     
			};
			$scope.columnDefs = [
					{
						field : 'name',
						displayName : 'Fund Short Name ',
						type : 'string',
						minWidth : "170",
						visible : true,
						cellTooltip:true,
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Fund Short Name">Fund Short Name</span>',
						pinnedLeft: true,
						category : 'none',
						
					},
					{
						field : 'fundStatus.value',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Fund Status">Fund Status</span>',
						displayName : 'Fund Status',
						type : 'string',
						width : "120",
						cellTooltip:true,
						visible : true,
						category : 'none',
					},
					{
						field : 'totalCommitment',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Fund.Com">Fund.Com</span>',
						displayName : 'Fund.Com',
						type : 'number',
						minWidth : "110",
						  cellTooltip:true,
						visible : true,
						cellTemplate : '<span class="cell-height center-item">'+
									   '{{row.entity[col.field] | number}}'+
									   '</span>',
						category : 'none',
						footerCellTemplate: '<span class="cell-height center-item">'+
							'{{col.getAggregationValue() | number:2 }}'+
							'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum
					},
					{
						field : 'fundPerformance.paidIn',
						name : 'paidIn',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Paid-In">Paid-In</span>',
						displayName : 'Paid-In',
						type : 'number',
						minWidth : "100",
						  cellTooltip:true,
						visible : true,
						enableColumnResizing : false,
						category : 'Net Performance',
						cellClass:"delimiter-lft",
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item">'+
									   '{{row.entity.fundPerformance[col.name] | number}}'+
									   '</span>',
						footerCellTemplate: '<span class="cell-height center-item">'+
										'{{col.getAggregationValue() | number:2 }}'+
										'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum
					},
					{
						field : 'fundPerformance.distributed',
						name : 'distributed',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Distributed">Dist</span>',
						displayName : 'Distributed',
						type : 'number',
						minWidth : "95",
						  cellTooltip:true,
						visible : true,
						enableColumnResizing : false,
						category : 'Net Performance',
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item">'+
						   			   '{{row.entity.fundPerformance[col.name] | number}}'+
						   			   '</span>',
			   			footerCellTemplate: '<span class="cell-height center-item">'+
						'{{col.getAggregationValue() | number:2 }}'+
						'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum   		
					},
					{
						field : 'fundPerformance.residualValue',
						name : 'residualValue',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Residual Value">Res.Val</span>',
						displayName : 'Residual Value',
						type : 'number',
						minWidth : "95",
						  cellTooltip:true,
						visible : true,
						enableColumnResizing : false,
						category : 'Net Performance',
					    headerCellClass: 'header-col-item',
					    cellTemplate : '<span class="cell-height center-item">'+
						   			   '{{row.entity.fundPerformance[col.name] | number}}'+
						   			   '</span>',
			   			footerCellTemplate: '<span class="cell-height center-item">'+
						'{{col.getAggregationValue() | number:2 }}'+
						'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum
					},
					{
						field : 'fundPerformance.dpi',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="DPI">DPI</span>',
						displayName : 'DPI',
						type : 'number',
						minWidth : "75",
						visible : true,
						  cellTooltip:true,
						enableColumnResizing : false,
						category : 'Net Performance',
						headerCellClass: 'header-col-item',
					},
					{
						field : 'fundPerformance.rvpi',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="RVPI">RVPI</span>',

						displayName : 'RVPI',
						type : 'number',
						minWidth : "80",
						  cellTooltip:true,
						visible : true,
						enableColumnResizing : false,
						category : 'Net Performance',
						headerCellClass: 'header-col-item',
					},
					{
						field : 'fundPerformance.tvpi',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="TVPI">TVPI</span>',
						displayName : 'TVPI',
						type : 'number',
						minWidth : "80",
						  cellTooltip:true,
						visible : true,
						enableColumnResizing : false,
						category : 'Net Performance',
						headerCellClass: 'header-col-item',
					},
					{
						field : 'netIrr',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Net IRR">Net IRR</span>',
						  cellTooltip:true,
						displayName : 'Net IRR',
						type : 'number',
						minWidth : "100",
						visible : true,
						enableColumnResizing : false,
						category : 'Net Performance',
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item" ng-show="row.entity.id">'+
						   '{{grid.getCellValue(row, col)==null?"-":grid.getCellValue(row, col)+"%"}}'+
						   '</span>',
						footerCellTemplate: '<span class="cell-height center-item">'+
						'{{grid.appScope.getTotal("netIrr")==null?"-":grid.appScope.getTotal("netIrr")+"%"}}'+
						'</span>',
					},
					{
						field : 'investedCapital',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Invested Capital">Inv.Cap</span>',
						  cellTooltip:true,
						displayName : 'Invested Capital',
						type : 'number',
						minWidth : "90",
						visible : true,
						enableColumnResizing : false,
						category : 'Gross Performance',
						cellClass: 'delimiter-lft',
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item">'+
						   			   '{{row.entity[col.field] | number}}'+
						   			   '</span>',
						footerCellTemplate: '<span class="cell-height center-item">'+
									'{{col.getAggregationValue() | number:2 }}'+
									'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum
					},
					{
						field : 'realizedValue',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Realised Value">Re.Val</span>',
						displayName : 'Realised Value',
						type : 'number',
						minWidth : "90",
						  cellTooltip:true,
						visible : true,
						enableColumnResizing : false,
						category : 'Gross Performance',
						headerCellClass: 'header-col-item delimter-header',
						cellTemplate : '<span class="cell-height center-item">'+
						   			   '{{row.entity[col.field] | number}}'+
						   			   '</span>',
						footerCellTemplate: '<span class="cell-height center-item">'+
										'{{col.getAggregationValue() | number:2 }}'+
										'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum
					},
					{
						field : 'unrealizedValue',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Unrealised Value">Unr.Val</span>',
						displayName : 'Unrealized Value',
						type : 'number',
						minWidth : "90",
						visible : true,
						  cellTooltip:true,
						enableColumnResizing : false,
						category : 'Gross Performance',
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item">'+
						   			   '{{row.entity[col.field] | number}}'+
						               '</span>',
		               footerCellTemplate: '<span class="cell-height center-item">'+
						'{{col.getAggregationValue() | number:2 }}'+
						'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum
					},
					{
						field : 'totalValue',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Total Value">Tot.Val</span>',
						displayName : 'Total Value',
						type : 'number',
						minWidth : "90",
						visible : true,
						  cellTooltip:true,
						enableColumnResizing : false,
						category : 'Gross Performance',
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item">'+
						   			   '{{row.entity[col.field] | number}}'+
						   			   '</span>',
			   			footerCellTemplate: '<span class="cell-height center-item">'+
						'{{col.getAggregationValue() | number:2 }}'+
						'</span>',
						aggregationType: uiGridConstants.aggregationTypes.sum
					},
					{
						field : 'grossMoic',
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Gross MOIC">G.MOIC</span>',
						displayName : 'Gross MOIC',
						type : 'number',
						minWidth : "90",
						visible : true,
						enableColumnResizing : false,
						category : 'Gross Performance',
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item">'+
						   '{{grid.getCellValue(row, col)}}'+
						   '</span>',
					},
					{
						field : 'grossIrr',
						  cellTooltip:true,
						headerCellLabel: '<span class="ui-grid-header-cell-label " title="Gross IRR">GIRR</span>',
						displayName : 'Gross IRR',
						type : 'number',
						minWidth : "90",
						visible : true,
						enableColumnResizing : false,
						category : 'Gross Performance',
						headerCellClass: 'header-col-item',
						cellTemplate : '<span class="cell-height center-item" ng-show="row.entity.id">'+
						   '{{grid.getCellValue(row, col)==null?"-":grid.getCellValue(row, col)+" %"}}'+
						   '</span>',
					    footerCellTemplate: '<span class="cell-height center-item">'+
						'{{grid.appScope.getTotal("grossIrr")==null?"-":grid.appScope.getTotal("grossIrr")+"%"}}'+
						'</span>',
					} ];
			
	$scope.showGrid = false;
	$scope.run = function(date) {
	$scope.loaderPage = true;
	fundFactory.getFundsByPage($scope.currentPage, date.getTime(),$scope.itemPerPage).then(function(data) {
			$scope.data = data.results;
			$scope.totals = data.totals;
			/** * contacts grid initialization ** */
			$scope.paginationOptions = {
				totalItems : data.count,
				getPage : function(newPage,pageSize) {
					$scope.currentPage = newPage;
					fundFactory.getFundsByPage(newPage,date.getTime(),$scope.paginationOptions.itemsPerPage).then(function(pageData) {
						$scope.data = pageData.results;
					},
					function(error) {
						console.log(error);
					});
				},
				itemsPerPage : $scope.itemPerPage
			}
			$scope.showGrid = true;
			$scope.loaderPage = false;

		}, function(error) {
			console.log(error);
		});
}
	$scope.run($scope.creationDate);
})
