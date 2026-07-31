app.controller('investmentAndCashflowsController', function($scope,Deal,FundCashflow,$uibModal,$timeout,NotificationMsg,uiGridConstants){
	/***	initialize grid	Cashflow ***/
	var dealFactory = new Deal();
	$scope.loaderPage = true ;
	$scope.showGrid=false ;
	var fundCashflowFactory = new FundCashflow();
	$scope.dealId = $scope.getId();
	var refresh=function(){
		$scope.loaderPage = true ;
		$scope.showGrid=false ;
		$timeout(function(){
			dealFactory.getDealById($scope.dealId).then(function(data){
					$scope.deal = data;
					$scope.fundId = data.fund.id;
					$scope.companyId = data.company.id;
					dealFactory.getDealInvestementsAndCashflows($scope.fundId,$scope.companyId ).then(function(data){
						$scope.data = data;
						$scope.options = { 
			             		edit : function(entity){
			             			$scope.addInvestmentCashflows(entity);
			             		},
			             		add : function () {
			             			$scope.addInvestmentCashflows();
			             		},
			             		remove : function(row){
			        				var message="Do you really want to delete this Cashflow ?";
			        				var modalInstance = $uibModal.open({
			        		    		templateUrl: 'alertDeleteDeal.html',
			        		    		backdrop : false,
			        		    		windowClass: 'modal-1',
			        		    		controller : 'alertDeleteDealController',
			        		    		resolve :{
			        		    			message:function(){
			        		    				return message;
			        		    			}
			        		    		}
			        		    	});
			        				modalInstance.result.then(function(){
			        					fundCashflowFactory.removeFundCashflow(row.id).then(function(){
			        						refresh();
			        					});
			        				});
			            		},
			             		scrollable:true,
			             		title :"investements",
			            		content: "investement"
			             };
						
						$scope.columnDefs = [
						                     {
						                    	 field: 'company.shortName',
						                    	 displayName:'Company',
						                    	 headerCellLabel : 'Company',
						                    	 type : 'string',
						                    		minWidth:'120' 
						                     },
						                     {
						                    	 field: 'date',
						                    	 headerCellLabel : 'Date',
						                    	 type : 'date',
						                    	 cellFilter: 'date:\'dd/MM/yyyy\'',	  
						                    	 minWidth:'120'
						                     },
						                     {
						                    	 field: 'transactionNature.code',
						                    	 displayName:'Tansaction Nature',
						                    	 headerCellLabel : 'Tansaction Nature',
						                    	 type : 'string',
						                    	 minWidth:'155'	 
						                     },
						                     {
						                    	 field: 'amountInFcy',
						                    	 headerCellLabel : 'Amount in Fcy',
						                    	 type : 'string',
						                    	 cellTemplate : '<span class="cell-height center-item">'+
							  	    			   	'{{row.entity[col.field] | number}}'+
							  	    			   '</span>',
							  	    			 minWidth:'140'
							  	    			   	
						                     },
						                     {
						                    	 field: 'amountInLcy',
						                    	 headerCellLabel : 'Amount in Lcy',
						                    	 type : 'string',
						                    	 cellTemplate : '<span class="cell-height center-item">'+
							  	    			   				'{{row.entity[col.field] | number}}'+
							  	    			   				'</span>',
							  	    			 minWidth:'140'
							  	    			   	
						                     },
						                     {
						                    	 field: 'exchangeRate',
						                    	 headerCellLabel : 'Exchange Rate',
						                    	 type : 'string',
						                    	 minWidth:'140',
						                    	 cellTemplate : '<span class="cell-height center-item">'+
							  	    			   				'{{row.entity[col.field] | number:2}}'+
							  	    			   				'</span>'
						                     },
						                     {
						                    	 field: 'numberOfShares',
						                    	 headerCellLabel : 'Number Of Shares',
						                    	 type : 'number',
						                    	 minWidth:'160',
						                    	 cellTemplate : '<span class="cell-height center-item">'+
						                    	 	'{{row.entity[col.field] | number}}'+
						                    	 	'</span>',
						                    	 footerCellTemplate: '<span class="cell-height center-item">'+
						                    	 	'{{col.getAggregationValue() | number}}'+
						                    	 	'</span>',
						                    	 aggregationType: uiGridConstants.aggregationTypes.sum
						                     },
						                     {
						                    	 field: 'desciption',
						                    	 headerCellLabel : 'Description',
						                    	 type : 'string',
						                    	 minWidth:'120',
						         		         cellFilter: 'htmlToPlaintext',
						                     },
						                     {
						                     	field: 'documents',
						                     	headerCellLabel : 'Attachement',
						                     	type : 'button',
						                     	minWidth:'110',
						                     	cellClass:'multiple-col',
						                     	isMultiple: true,
						                     	cellTemplate : '<div class="content-participant">'+
						                 			   '<span class="{{col.field}} row-col">'+
						                 			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						                 			   '{{grid.appScope.documents(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
						                 			   '</span></span></div>'+
						                 			   '<div class="content-popover">'+
						                 			   '<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
						                 			   '<script type="text/ng-template" id="internalTpl.html">'+
						                 			   '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name}}<a class="btn btn-default btn-action" ng-class="{\'disable-upload\':!item}" title="Edit" ng-href="/africinvest-erp/rest/erp/files/download/{{item.id}}"><i class="fa fa-download" aria-hidden="true"></i></a></span>' +
						                 			   '</script>'+
						                 			   '</div>',
						                         columnFunctions : {
						                         	documents : function(document){
						                         		return document.name;
						                         		}
						                             }		 
						                     	}
						                     ];
						                 	
						$scope.showGrid=true ;
						$scope.loaderPage = false ;
						
					},function(error){
						console.log(error);
					});
				})
		})
	}
	refresh();
	
	/** Add Investment And Cashflows Modal **/
	$scope.addInvestmentCashflows = function(entity){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addInvestmentCashflows.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        size: 'lg',
	        resolve : {
		        entity : function(){
		        	return entity ;
		        },
		        dealDetails : function(){
	        		return $scope.deal;
	        	},
	        	temporary : function(){
	        		return false ;
	        	}
	        },
	        controller : 'addInvestmentCashflowsController',
	      });
		
		modalInstance.result.then(function(result){
			dealFactory.getDealInvestementsAndCashflows(result.fund.id,result.company.id ).then(function(data){
					$scope.data = data ;
					NotificationMsg.successMsg('Success','Your changes are saved with success');
				},function(error){
					console.log(error);
				});
			})
	}
	
});