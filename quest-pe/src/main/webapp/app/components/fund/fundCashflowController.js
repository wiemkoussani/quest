app.controller('fundCashflowController',function($scope,$uibModal,uiGridConstants,FundCashflow,$timeout,NotificationMsg,uiUploader,ROOT,AfricinvestEntity){
	
	/***	initialization	***/
	$scope.fundCashflowToSave = {};
	$scope.itemPerPage=20;
	$scope.isDataFiltered = false;
	$scope.loaderPage = true ;
	var fundCashflowFactory = new FundCashflow();
	var africinvestFactory = new AfricinvestEntity();
	$scope.showGrid=false ;
	$scope.filter = {"transactions" : [],"funds" : [], "company" : []};
	
	$scope.columnDefs = [
        {
       	 field: 'company.name',
       	 displayName: 'Company',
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
       	displayName: 'Tansaction Nature',
       	 headerCellLabel : 'Tansaction Nature',
       	 type : 'string',
       	 minWidth:'160',
        },
        {
          	 field: 'amountInFcy',
          	 headerCellLabel : 'Amount in Fcy',
          	 type : 'number',
          	 minWidth:'140',
       	 cellTemplate : '<span class="cell-height center-item">'+
   		   	'{{row.entity[col.field] | number}}'+
   		   	'</span>',
   		   	footerCellTemplate: '<span class="cell-height center-item">'+
   	         '{{col.getAggregationValue() | number}}'+
   	         '</span>',
   	         aggregationType: uiGridConstants.aggregationTypes.sum
        },
        {
       	 field: 'amountInLcy',
       	 headerCellLabel : 'Amount in Lcy',
       	 type : 'number',
       	 minWidth:'140',
    	 cellTemplate : '<span class="cell-height center-item">'+
		   	'{{row.entity[col.field] | number}}'+
		   	'</span>',
		   	footerCellTemplate: '<span class="cell-height center-item">'+
	         '{{col.getAggregationValue() | number}}'+
	         '</span>',
	         aggregationType: uiGridConstants.aggregationTypes.sum
        },
        {
       	 field: 'exchangeRate',
       	 headerCellLabel : 'Exchange Rate',
       	 type : 'number',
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
	$scope.showGrid=false ;
	var refresh = function(page,itemPerPage) {
//		$scope.showGrid = false;
		$scope.loaderPage = true;
			fundCashflowFactory.getFundCashflowByFundId($scope.id,page,itemPerPage).then(function(data){
				$scope.data = data.results;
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
             			$scope.addFundCashflow(entity);
             		},
             		add: function () {
             			$scope.addFundCashflow();
             		},
             		remove : function(row){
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
        						refresh();
        					});
        				});
            		},
             		scrollable:true,
             		title : "funds cashflow",
             		content: "fund cashflow",
    				withFixedHeader: true
             		
             };
	
	/** Modal Add new Capital Call **/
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
	        		return $scope.id;
	        	},
	        	temporary : function(){
	        		return false;
	        	}
	        },
	        controller : 'addFundCashflowController',
	      });
		
		modalInstance.result.then(function(result){
		        if($scope.isDataFiltered){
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
		            url: ROOT+'rest/erp/fundCashflows/sendFileToImportService',
		            concurrency: 2,
		            onProgress: function(file) {
		                $scope.$apply();
		            },
		            onCompleted: function(file, response) {
//		                if(!$scope.company.documents)
//		                	$scope.company.documents=[];
//		                file.documentDto = JSON.parse(response);
//		                $scope.company.documents.push(JSON.parse(response));
//		            	console.log(file);
//		            	$scope.uploadedFile = JSON.parse(response)
//		            	console.log($scope.uploadedFile) ;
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
		    }
		    
		    /***	add Contacts From CSV file	***/
//		    $scope.addContactsFromCSVfile=function(){
//		    	console.log($scope.uploadedFile) ;
//		    	$scope.uploadedFile = undefined ; 
//		    	$scope.filesToUpload = [];
//		    	if($scope.uploadedFile){
//		    		contactFactory.addContactsFromCSVFile($scope.uploadedFile.id).then(function(data){
//		    			console.log('success') ;
//		    		})
//		    	}
//		    }
		    
		    
		    $scope.getParameters = function(){
				$scope.filterElement = !$scope.filterElement
				if($scope.filterElement){
					fundCashflowFactory.getFilterParameters().then(function(data){
						$scope.filterParameters = data;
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
			$scope.resetFilter = function(){
				$scope.filter = {"transactions" : [],"funds" : [],"companies":[]};
				$scope.filterDto = {"locations" : [],"sector" : [],"funds" : [],"companies":[]};
				$scope.pageFilter = 1;
			}
			$scope.filterResult = function(itemsPerPage){
				$scope.isDataFiltered = true;
				$scope.loaderPage = true ;
				$scope.filter.funds.push($scope.fund);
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
})