app.controller('mainFundCashflowController',function($scope,$window,$uibModal,uiGridConstants,Fund,AfricinvestEntity,FundCashflow,$timeout,NotificationMsg){
	
	/***	initialization	***/
	$scope.fundCashflowToSave = {};
	$scope.itemsPerPage = 20;
	$scope.isDataFiltered = false;
	var fundCashflowFactory = new FundCashflow();
	var fundFactory = new Fund();
	$scope.loaderPage = true ;
	$scope.showGrid=false ;
	$scope.filter = {"transactions" : [],"funds" : [], "company" : []};
	var africinvestFactory= new AfricinvestEntity();
	

	$scope.HasAddFundCashflowsPermission = false;
	$scope.HasExportFundCashflowPermission = false;
	$scope.HasRemoveFundCashflowPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addFundCashflow"){
			$scope.HasAddFundCashflowsPermission=true;
		}
		if($scope.roles[i]=="exportFundCashflowToExcel"){
			$scope.HasExportFundCashflowPermission=true;
		}
		if($scope.roles[i]=="removeFundCashflow"){
			$scope.HasRemoveFundCashflowPermission=true;
		}
	}
	
	
	
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.isDataFiltered = false;
		//$scope.showGrid=false ;
			$scope.loaderPage = true ;
			fundCashflowFactory.getFundCashflowByPage(page,itemsPerPage).then(function(data){
				$scope.data = data.results ;
				/***	cashflow grid initialization	***/

				$scope.paginationOptions={
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							$scope.currentPage = newPage;
							fundCashflowFactory.getFundCashflowByPage(newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								$scope.data = pageData.results ;
							},function(error){
								console.log(error);
							});
							addFundCashflow				},
						itemsPerPage : $scope.itemsPerPage
				}
				$scope.options = { 
	             		edit : function(entity){
	             			if($scope.HasAddFundCashflowsPermission){
		             			$scope.addFundCashflow(entity);
	             			}else{
	             				var message="Sorry you do not have permission to edit fund cashflows";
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
	             		add : function () {
	             			$scope.addFundCashflow()
	             		},
	             		remove : function(row){
	             			if($scope.HasRemoveFundCashflowPermission){
	             				var message="Do you really want to delete this Fund Cashflow ?";
		        				var modalInstance = $uibModal.open({
		        		    		templateUrl: 'alertDeleteFund.html',
		        		    		backdrop : false,
		        		    		windowClass: 'modal-1',
		        		    		controller : 'alertDeleteFundController',
		        		    		resolve :{
		        		    			message:function(){
		        		    				return message;
		        		    			}
		        		    		}
		        		    	});
		        				modalInstance.result.then(function(){
		        					fundCashflowFactory.removeFundCashflow(row.id).then(function(){
		        						$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage) ;
		        					});
		        				});
	             			}else{
	             				var message="Sorry you do not have permission to delete fund cashflows";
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
	             		scrollable:true,
	             		title: "funds cashflow",
	             		content: "fund cashflow",
	             		withFixedHeader:true,
	             };
				
				$scope.columnDefs = [
				                     {
				                    	 field: 'company.name',
				                    	 displayName : 'Company ',
				                    	 headerCellLabel : 'Company',
				                    	 type : 'string',
				                    	 minWidth:'90'
				                     },
				                     {
				                    	 field: 'fundName.name',
				                    	 displayName : 'Fund ',
				                    	 headerCellLabel : 'Fund',
				                    	 type : 'string',
				                    	 minWidth:'87'
				                     },
				                     {
				                    	 field: 'date',
				                    	 headerCellLabel : 'Date',
				                    	 type : 'date',
				                    	 cellFilter: 'date:\'dd/MM/yyyy\'',	
				                    	 minWidth:'93'
				                     },
				                     {
				                    	 field: 'transactionNature.code',
				                    	 headerCellLabel : 'Transaction Nature',
				                    	 displayName : 'Transaction Nature ',
				                    	 type : 'string',
				                    	 minWidth:'160'
				                     },
				                     {
				                    	 field: 'amountInFcy',
				                    	 headerCellLabel : 'Amount in Fcy',
				                    	 type : 'number',
				                    	 cellTemplate : '<span class="cell-height center-item">'+
					  	    			   				'{{row.entity[col.field] | number}}'+
					  	    			   				'</span>',
					  	    			 minWidth:'150',
					  	    			footerCellTemplate: '<span class="cell-height center-item">'+
						  	 	         '{{col.getAggregationValue() | number}}'+
						  	 	         '</span>',
						  	 	         aggregationType: uiGridConstants.aggregationTypes.sum
				                     },
				                     {
				                    	 field: 'amountInLcy',
				                    	 headerCellLabel : 'Amount in Lcy',
				                    	 type : 'number',
				                    	 cellTemplate : '<span class="cell-height center-item">'+
					  	    			   				'{{row.entity[col.field] | number}}'+
					  	    			   				'</span>',
					  	    			 minWidth:'150',
					  	    			footerCellTemplate: '<span class="cell-height center-item">'+
						  	 	         '{{col.getAggregationValue() | number}}'+
						  	 	         '</span>',
						  	 	         aggregationType: uiGridConstants.aggregationTypes.sum
				                     },
				                     {
				                    	 field: 'exchangeRate',
				                    	 headerCellLabel : 'Exchange Rate',
				                    	 type : 'number',
				                    	 minWidth:'130',
				                    	 cellTemplate : '<span class="cell-height center-item">'+
				        	 							'{{row.entity[col.field] | number:3}}'+
				        	 							'</span>'
				                     },
				                     {
				                    	 field: 'numberOfShares',
				                    	 headerCellLabel : 'Number Of Shares',
				                    	 type : 'number',
				                    	 minWidth:'150',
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
				                    	 minWidth:'130'
				                     }
				                     ];
				                 	
				$scope.showGrid=true ;
				$scope.loaderPage = false ;
				
			},function(error){
				console.log(error);
			});
	}
	$scope.refreshGrid(1,$scope.itemsPerPage) ;
	
	
	$scope.getParameters = function(){
		$scope.filterElement = !$scope.filterElement
		if($scope.filterElement){
			fundFactory.getFilterParameters().then(function(data){
				$scope.filterParameters = data;
			})
		}
	}
	
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
			$scope.funds =[];
			if(word){
				$scope.showFundyLoader = true;
				africinvestFactory.getFoundFunds(word).then(function(data){
					$scope.funds = data;
					$scope.showFundyLoader = false;
				})
			}
		} 
	//***	refresh companies 	****
		$scope.refreshCompanyParameters = function(word){
				$scope.companies =[];
				if(word){
					$scope.showCompanyLoader = true;
					africinvestFactory.getFoundCompanies(word).then(function(data){
						$scope.companies = data;
						$scope.showCompanyLoader = false;
					})
				}
			} 
		
	
	$scope.getParameters = function(){
		$scope.filterElement = !$scope.filterElement
		if($scope.filterElement){
			fundCashflowFactory.getFilterParameters().then(function(data){
				$scope.filterParameters = data;
			})
		}
	}
	
	
	$scope.resetFilter = function(){
		$scope.filter = {"transactions" : [],"funds" : [],"companies":[]};
		$scope.filterDto = {"locations" : [],"sector" : [],"funds" : [],"companies":[]};
		$scope.pageFilter = 1;
	}
	
	fundCashflowFactory.getFundCashflowParameters().then(function(data){
		$scope.fundCashflowParameters = data;
	});
	
	$scope.showGrid=false ;
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.loaderPage = true ;
		fundCashflowFactory.getFilteredFundCashflow($scope.filter,1,itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.currentPage = newPage;
						$scope.loaderPage = true ;
						fundCashflowFactory.getFilteredFundCashflow($scope.filter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
							$scope.data = pageData.results ;
							
							$scope.loaderPage = false ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : itemsPerPage
			};
				
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
				
		});
	}
	
	
	/** Modal Add new fund cashflow **/
	$scope.addFundCashflow = function(entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundCashflow.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        size: 'lg',
	        resolve : {
		        entity : function(){
		        	return entity ;
		        },
		        id : function(){
	        		return -1;
	        	},
	        	temporary : function(){
	        		return false;
	        	}
	        },
	        controller : 'addFundCashflowController',
	      });
		
		modalInstance.result.then(function(result){
			if($scope.isDataFiltered) {
								$scope.filterResult($scope.itemPerPage);
			}else{
			    fundCashflowFactory.getFundCashflowByPage($scope.currentPage,$scope.itemPerPage).then(function(pageData){
				$scope.data = pageData.results ;
					NotificationMsg.successMsg('Success','Your changes are saved with success');
				},function(error){
					console.log(error);
				});
							}
			})
			
    }
	
	$scope.exportData = function(){
		$scope.loaderPage = true ;
    	if($scope.isDataFiltered){
    		fundCashflowFactory.exportFilteredFundCashflow($scope.filter).then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}else{
    		fundCashflowFactory.exportAllFundCashflow().then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}
    }
})