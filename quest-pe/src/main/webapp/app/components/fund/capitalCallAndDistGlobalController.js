app.controller('CapitalCallAndDistGlobalController',function($scope,$uibModal,uiGridConstants,CapitalCallAndDist,$timeout,NotificationMsg,uiUploader,ROOT,AfricinvestEntity){
	/***	initialization	***/
	var africinvestFactory = new AfricinvestEntity();
	$scope.capitalToSave = {};
	$scope.loaderPage = true ;
	$scope.isDataFiltered = false;
	var currentPage =1 ;
	$scope.itemPerPage = 20;
	var capitalCallAndDistFactory = new CapitalCallAndDist();
	$scope.filterElement = false ;
	$scope.filter = {
			investors : [],
			typeCashflow : [],
			funds : [],
			startDate : undefined,
			endDate : undefined,
	}
	$scope.initialFilter = {
			investors : [],
			typeCashflow : [],
			funds : [],
			startDate : undefined,
			endDate : undefined,
	}
	$scope.columnDefs = [
		  {
		       	 field: 'fund.name',
		       	 headerCellLabel : 'Fund',
		       	 type : 'string',
		       	 
		       	 minWidth:'130'
		        }, 
		{
       	 field: 'date',
       	 headerCellLabel : 'Date ',
       	 type : 'date',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
       	 minWidth:'130'
        },
        {
       	 field: 'investor.institutionName',
       	 displayName: 'Investor Name',
       	 headerCellLabel : 'Investor Name',
       	 type : 'string',
       	 minWidth:'130'
        },
        {
       	 field: 'typeCashflow.value',
       	 displayName: 'Type Cashflow',
       	 headerCellLabel : 'Type Cashflow',
       	 type: 'string',
       	 minWidth:'130'
        },
        {
       	 field: 'amount',
       	 headerCellLabel : 'Amount',
       	 type : 'number',
       	 cellTemplate : '<span class="cell-height center-item">'+
 			   				'{{row.entity[col.field] | number}}'+
 			   				'</span>',
 			 minWidth:'110',
 			footerCellTemplate: '<span class="cell-height center-item">'+
 			'{{col.getAggregationValue() | number:2 }}'+
 			'</span>',
 			aggregationType: uiGridConstants.aggregationTypes.sum
        },
        {
       	 field: 'description',
       	 headerCellLabel : 'Description',
       	 type : 'string',
       	 minWidth:'120',
	         cellFilter: 'htmlToPlaintext',
        },
        ];
	
	$scope.showGrid=false ;
	var refresh=function(page,itemPerPage){
		$scope.loaderPage = true ;
			capitalCallAndDistFactory.getCapitalCallAndDistsByPage(page,itemPerPage).then(function(data){
				$scope.data = data.results ;
				$scope.paginationOptions = {
						totalItems : data.count,
						getPage : function(newPage,pageSize) {
							refresh(newPage,$scope.paginationOptions.itemsPerPage);
						},
						itemsPerPage : itemPerPage
					}   	
				$scope.showGrid=true ;
				$scope.loaderPage = false ;
				
			},function(error){
				console.log(error);
			});
	}
	refresh(1,$scope.itemPerPage);
	
	$scope.options = { 
     		edit : function(entity){
     			$scope.addCapitalCall(entity);
     		},
     		add : function () {
     			$scope.addCapitalCall();
     		},
     		remove : function(row){
				var message="Do you really want to delete this Capital Call ?";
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
					capitalCallAndDistFactory.removeCapitalCallAndDist(row.id).then(function(){
						refresh();
					});
				});
    		},
     		scrollable:true,
     		title : "capital calls & dist",
     		content: "capital call",
			withFixedHeader: true
			};
	
	/** Modal Add new Capital Call **/
	$scope.addCapitalCall = function(entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addCapitalCallAndDist.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
		        entity : function(){
		        	return entity ;
		        },
		        id : function(){
	        		return $scope.id;
	        	},
	        },
	        controller : 'addCapitalCallAndDistController',
	      });
		
		modalInstance.result.then(function(result){
			if($scope.isDataFiltered) {
				$scope.filterResult($scope.itemPerPage);
			}else{
				refresh(1,$scope.itemPerPage);
			}
				NotificationMsg.successMsg('Success','Your changes are saved with success');
			})
		
    }
	/**************************************		File uploading 	***********************************************/
	 $scope.filesToUpload = [];
	 $scope.uploadedFile = undefined ; 
	 
	 $scope.uploadFiles = function() {
	        uiUploader.startUpload({
	            url: ROOT+'rest/erp/capitalCallAndDists/sendFileToImportService',
	            concurrency: 2,
	            onProgress: function(file) {
	                $scope.$apply();
	            },
	            onCompleted: function(file, response) {
	                $scope.filesToUpload = [];
	                uiUploader.files=[];
	                uiUploader.removeFile(file);
	                $scope.$apply();
	                
	            }
	        });
	    };

	    /*** to select files tp upload	****/
	    $timeout(function(){    	
	    	var element = document.getElementById('file');
	    	element.addEventListener('change', function(e) {
	    		var files = e.target.files;
	    		uiUploader.addFiles(files);
	    		$scope.filesToUpload = uiUploader.getFiles();
	    		$scope.$apply();
	    	});
	    });
	    
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
	    
	    $scope.requestPage = function (dirPage) {
	    	$scope.$broadcast('paginate',dirPage);
	    };
	    
	    /***	add Contacts From CSV file	***/
	    /***	initialize filter with parameter	***/
	    capitalCallAndDistFactory.getCapitalCallParameters().then(function(data){
			$scope.capitalCallParam = data;
			
		});
	    
	    $scope.getCapitalCallAndDistParameters = function(){
			$scope.filterElement = !$scope.filterElement  ;
		}
	    
	    $scope.resetFilter = function(){
			$scope.filter = {
					'investors' : [],
					'typeCashflow' : [],
					'funds' : [],
					'startDate' : undefined,
					'endDate' : undefined,
			}}
	    $scope.filterResult = function(itemsPerPage){
	    	console.log("itemsPerPage=>",itemsPerPage);
			$scope.isDataFiltered = true;
			$scope.initialFilter.startDate = $scope.filter.startDate;
			$scope.initialFilter.endDate = $scope.filter.endDate;
			$scope.initialFilter.investors = $scope.filter.investors;
			$scope.initialFilter.typeCashflow = $scope.filter.typeCashflow;
			$scope.initialFilter.funds = $scope.filter.funds;
			$scope.loaderPage = true ;
			capitalCallAndDistFactory.getFilteredCapitalCallAndDist($scope.initialFilter,1,$scope.itemPerPage).then(function(data){
				$scope.data = data.results ;
				$scope.paginationOptions={
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							$scope.loaderPage = true ;
							capitalCallAndDistFactory.getFilteredCapitalCallAndDist($scope.initialFilter,newPage,$scope.itemPerPage).then(function(pageData){
								$scope.data = pageData.results ;
								console.log("newPage==>",newPage);
								console.log("pageData==>",pageData);
								$scope.loaderPage = false ;
							},function(error){
								console.log(error);
							});
						},
						itemsPerPage : $scope.itemPerPage
				};
					
				$scope.showGrid=true ;
				$scope.loaderPage = false ;
					
			});
		}
	    
	    $scope.refreshInvestorsParameters = function(word){
	    	$scope.investors=[];
			if(word){
				$scope.showInvestorLoader = true;
				africinvestFactory.getFoundInvestors(word).then(function(data){
					$scope.investors = data;
					$timeout(function(){
						$scope.showInvestorLoader = false ;
					},1500);
				})
			}
		} 
	    $scope.refreshFundsParameters = function(word){
	    	$scope.funds=[];
			if(word){
				$scope.showFundLoader = true;
				africinvestFactory.getFoundFunds(word).then(function(data){
					$scope.funds = data;
					$timeout(function(){
						$scope.showFundLoader = false ;
					},1500);
				})
			}
		}  
	    $scope.exportData = function(){
	    	$scope.loaderPage = true ;
	    	if($scope.isDataFiltered){
	    		capitalCallAndDistFactory.exportFilteredCapitalCallAndDists($scope.initialFilter).then(function(data){
	    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
	    			window.location.href = url;
	    			$scope.loaderPage = false ;
	    		})
	    	}else{
	    		capitalCallAndDistFactory.exportAllCapitalCallAndDists().then(function(data){
	    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
	    			window.location.href = url;
	    			$scope.loaderPage = false ;
	    		})
	    	}
	    }
})