app.controller('mainFundRaisingController',function($scope,$uibModal,$window,FundRaising,Fund,$timeout,NotificationMsg,RedirectionFactory,AfricinvestEntity){
	
	/***	initialization	***/
	$scope.fundRaisingToSave = {};
	var currentPage =1 ;
	$scope.itemsPerPage = 20;
	$scope.isDataFiltered = false;
	var fundRaisingFactory = new FundRaising();
	var fundFactory = new Fund();
	var africinvestFactory= new AfricinvestEntity();
	$scope.filter = {"fund" : [],"investor" : [],"fundRaisingStatus" : []};
	
	$scope.HasAddFundRaisingPermission = false;
	$scope.HasremoveFundRaisingPermission = false;
	$scope.HasExportFundRaisingPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addFundRaising"){
			$scope.HasAddFundRaisingPermission=true;
		}
		if($scope.roles[i]=="removeFundRaising"){
			$scope.HasremoveFundRaisingPermission=true;
		}
		if($scope.roles[i]=="exportFundRaisingToExcel"){
			$scope.HasExportFundRaisingPermission=true;
		}
	}
	
	
	$scope.columnDefs = [
        {
       	 field: 'fundName.name',
       	 displayName: 'Fund Name ',
       	 headerCellLabel : 'Fund Name ',
       	 type : 'string',
       	 minWidth: '120'
        },
        {
       	 field: 'investor.shortName',
       	 displayName:'Investor',
       	 headerCellLabel : 'Investor',
       	 type : 'string',
       	 minWidth: '100'
        },
        
        {
       	 field: 'temperature.value',
       	 displayName:'Temperature',
       	 headerCellLabel : 'Temperature',
       	 type : 'string',
       	 minWidth: '160'
        },
        {
       	 field: 'fundRaisingStatus.value',
       	 displayName:'Fund Raising Status',
       	 headerCellLabel : 'Fund Raising Status',
       	 type: 'string',
       	 minWidth: '150'
        },
        {
       		field: 'amount',
       		displayName: 'Amount',
       		headerCellLabel : 'Amount',
       		type: 'number',
       		cellTemplate : '<span class="cell-height info-item">'+
			   '{{row.entity[col.field] | number}}'+
			   '</span>',
       		minWidth:'180'
        },
        {
       	 field: 'source',
       	 headerCellLabel : 'Africinvest Leads',
       	 isMultiple: true,
       	 type: 'object',
       	 cellClass:'multiple-col',
       	 minWidth: '120',
       	 cellTemplate : '<div class="content-participant">'+
			   				'	<span class="{{col.field}} row-col">'+
			   				'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			   				'			{{grid.appScope.source(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
			   				'		</span>'+
			   				'	</span>'+
			   				'</div>'+
			   				'<div class="content-popover">'+
			   				'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'sourceTpl.html\'" popover-placement="bottom-left"></i>'+
			   				'	<script type="text/ng-template" id="sourceTpl.html">'+
			   				'		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName+" "+item.lastName +"."}}</span><br>' +
			   				'	</script>'+
			   				'</div>',
				columnFunctions :	{
					source : function(member){
						return member.firstName+" "+member.lastName; 
    			}
       	 }	
        }
        ];
    	
	/*** Sort ***/
	var sortCategoriesMap = {
			"creationDate": "Default sort",
			"investor.shortName": "Investor",
			"fundName.shortName": "Fund",
			"fundRaisingStatus.value": "Fund Rasing Status",
	};
	$scope.sortParam = {};
	$scope.sortCategories = ["creationDate","investor.shortName","fundName.shortName","fundRaisingStatus.value"];
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	/****/
	$scope.showGrid=false;
	var refresh = function(sortParam){
		$scope.isDataFiltered = false;
		$scope.loaderPage = true ;
			
			fundRaisingFactory.getFundRaisingByPage(1,$scope.itemsPerPage,sortParam).then(function(data){
				
				$scope.data = data.results ;
				
				/***	contacts grid initialization	***/
				$scope.paginationOptions = {
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							fundRaisingFactory.getFundRaisingByPage(newPage,$scope.paginationOptions.itemsPerPage,sortParam).then(function(pageData){
								$scope.data = pageData.results ;
								currentPage = newPage;
							},function(error){
								console.log(error);
							});
						},
						itemsPerPage : $scope.itemsPerPage 
				}
				$scope.showGrid=true ;
				$scope.loaderPage = false ;
			
		},function(error){
			console.log(error);
		});
		
	}
	refresh($scope.sortParam.value);
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
			
			$scope.options = { 
             		edit : function(entity){
             			
             			if($scope.HasAddFundRaisingPermission){
             				RedirectionFactory.redirectToFundRaisingDetails(entity.fundName.id,entity.id) ; 
             			}else{
    						var message="Sorry you do not have permission to edit fund raising";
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
             			$scope.addFundRaising();
             		},
             		remove : function(row){
             			if($scope.HasremoveFundRaisingPermission){
             				var message="Do you really want to delete this FundRaising ?";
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
            					fundRaisingFactory.removeFundRaising(row.id).then(function(){
            						refresh($scope.sortParam.value);
            					});
//            					fundRaisingFactory.getFundRaisingByPage(currentPage,$scope.itemPerPage).then(function(pageData){
//            						$scope.data = pageData.results ;});
            				});
             			}else{
             				var message="Sorry you do not have permission to delete fund raising";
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
             		title: "funds raising",
             		content : "fund raising",
             		withFixedHeader: true
             };
			

	$scope.getParameters = function(){
		$scope.filterElement = !$scope.filterElement
		if($scope.filterElement){
			fundRaisingFactory.getFilterParameters().then(function(data){
				$scope.filterParameters = data;
			})
		}
	}
	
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
	
	//***	refresh investors 	****
	$scope.refreshInvestorParameters = function(word){
			$scope.investors =[];
			if(word){
				$scope.showInvestorLoader = true;
				africinvestFactory.getFoundInvestors(word).then(function(data){
					$scope.investors = data;
					$scope.showInvestorLoader = false;
				})
			}
		}
	
	$scope.resetFilter = function(){
		$scope.filter = {"fund" : [],"investor" : [],"fundRaisingStatus" : []};
		$scope.pageFilter = 1;
	}
	
	$scope.showGrid=false ;
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.loaderPage = true ;
		fundRaisingFactory.getFilteredFundRaising($scope.filter,1,itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						fundRaisingFactory.getFilteredFundRaising($scope.filter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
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
	
	/** Modal Add Fund Raising Call **/
	$scope.addFundRaising = function(entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundRaising.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	  		    entity : function(){
		        	return entity ;
		        },
		        id : function(){
	        		return -1;
	        	},
	        },
	        controller : 'addFundRaisingController',
	      });
		
		modalInstance.result.then(function(result){
			
			if($scope.isDataFiltered){
				$scope.filterResult($scope.itemPerPage);
			}else{
				fundRaisingFactory.getFundRaisingByPage(currentPage,$scope.itemPerPage).then(function(pageData){
					$scope.data = pageData.results ;
				},function(error){
					console.log(error);
				})
				
			}
			NotificationMsg.successMsg('Success','Your changes are saved with success');				
			})
    }
	
	$scope.exportData = function(){
		$scope.loaderPage = true ;
    	if($scope.isDataFiltered){
    		fundRaisingFactory.exportFilteredFundRaising($scope.filter).then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}else{
    		fundRaisingFactory.exportAllFundRaising().then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}
    }
	
	$scope.sort = function(){
		$scope.showGrid=false ;
		refresh($scope.sortParam.value);
	}
})