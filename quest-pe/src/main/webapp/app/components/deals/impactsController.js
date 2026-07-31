app.controller('impactsController', function($scope,Company,$timeout,$uibModal,RedirectionFactory,uiUploader,ROOT,Impact,AfricinvestEntity){
	
	/**** initialization ****/
	$scope.filterElement = false;
	$scope.isDataFiltered = false;
	/***	initialize grid	impacts ***/
	var companyFactory = new Company();
	var impactFactory = new Impact();
	var africinvestFactory = new AfricinvestEntity();
	$scope.dealId = $scope.getId();
	$scope.filter = {
			companies : [],
			firstYear : undefined,
			lastYear : undefined,
			locations : [],
			fund : []
	}
	$scope.initialFilter = {
			companies : [],
			firstYear : '',
			lastYear : '',
			locations : [],
			fund : []
	}
	
	$scope.years  = [];
	$scope.getYears = function(){
		var year = 2027;
		for(var i=1970; i<=year;i++ ){
			$scope.years.push(i);
		}
	}
	$scope.getYears();
	$scope.refresh = function(){
		if($scope.dealId){
			$scope.loaderPage = true ;
			$scope.showGrid = false ;
			companyFactory.getDealCompanyImpacts($scope.dealId).then(function(data){
				$scope.data = data ;
				$scope.showGrid = true; 
				$scope.loaderPage = false ;
			},function(error){
				console.log(error);
			});
			
		}
	}
	
	$scope.options = { 
     		edit : function(entity){
     			RedirectionFactory.redirectToEditImpactPage($scope.dealId,entity.id);
     		},
     		add: function () {
     			$scope.add();
			},
			remove : function(row){
				var message="Do you really want to delete this Impact ?";
				var modalInstance = $uibModal.open({
		    		templateUrl: 'alertDeleteDeal.html',
		    		backdrop : false,
		    		windowClass: 'modal-1',
		    		controller : 'alertDeleteDealController',
		    		resolve :{
		    			message:function(){
		    				return message;
		    				//***	refresh funds 	****
		    					}
		    		}
		    	});
				modalInstance.result.then(function(){
					companyFactory.removeImpact(row.id).then(function(){
						$scope.refresh();
					});
				});
    		},
			
			scrollable:true,
			title : "impacts",
			content: "impact"
     };
	
	$scope.columnDefs = [
	{
		field: 'financialSector.value',
		displayName:'Type',
	    headerCellLabel : 'Type',
	    type : 'string',
	    minWidth:'110'
	},
	{
		field: 'year',
	    headerCellLabel : 'Year',
	    type : 'string',
	    minWidth:'110'
	},
	{
		field: 'currency.name',
		displayName:'Currency',
	    headerCellLabel : 'Currency',
	    type : 'string',
	    minWidth:'110'	
	}
	];
		
	$scope.refresh();
//	$scope.showGrid=false ;
//	$scope.loaderPage = true ; 
//	companyFactory.getDealCompanyImpacts($scope.dealId).then(function(data){
//		
//		$scope.data = data;
//		
//		$scope.showGrid=true ;
//		$scope.loaderPage = false ;
//						
//	},function(error){
//		console.log(error);
//	});
//	

	
	/** Add impact Modal **/
		$scope.add = function(){
			RedirectionFactory.redirectToAddImpactPage($scope.dealId);
		}
	
	
	
	/***************	FILTER    FUNCTIONS	 *************/
	/***	initialize filter with parameter	***/
	impactFactory.getimpactFilterParmeters().then(function(data){
		$scope.impactParam = data;
		
	});
	
	$scope.getimpactParameters = function(){
		$scope.filterElement = !$scope.filterElement  ;
	}
	
	/***	refresh employed by list in filter	****/
	$scope.companiesParameters = [] ;
	
	$scope.refreshcompaniesParameters = function(word){
		$scope.companiesParameters = [];
		if(word){
			$scope.companiesLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.companiesParameters= data ; 
				$timeout(function(){
					$scope.companiesLoader = false ;
				},1500);
			})
		}
	}
	/***	refresh related to in filter ***/
	$scope.fundParameters= [] ;
	
	$scope.showGrid=false ;
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.initialFilter.firstYear = $scope.filter.firstYear;
		$scope.initialFilter.lastYear = $scope.filter.lastYear;
		$scope.initialFilter.companies = $scope.filter.companies;
		$scope.initialFilter.fund = $scope.filter.fund;
		$scope.initialFilter.locations = $scope.filter.locations;
		$scope.loaderPage = true ;
		impactFactory.getFilteredImpacts($scope.initialFilter,1,itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	impacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						impactFactory.getFilteredimpacts($scope.initialFilter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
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
	
	$scope.resetFilter = function(){
		$scope.filter = {
				'companies' : [],
				'firstYear' : undefined,
				'lastYear' : undefined,
				'locations' : [],
				'fund' : []
		}}
	
	$scope.refreshFundParametecountriesrs = function(word){
		$scope.funds =[];
		if(word){
			$scope.showFundyLoader = true;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds = data;
				$scope.showFundyLoader = false;
			})
		}
	}
	/**************************************		File uploading 	***********************************************/
	 $scope.filesToUpload = [];
	 $scope.uploadedFile = undefined ; 
	 
	 $scope.uploadFiles = function() {
	        uiUploader.startUpload({
	            url: ROOT+'rest/erp/impacts/sendFileToImportService',
	            concurrency: 2,
	            onProgress: function(file) {
	                $scope.$apply();
	            },
	            onCompleted: function(file, response) {
//	                if(!$scope.company.documents)
//	                	$scope.company.documents=[];
//	                file.documentDtSigningo = JSON.parse(response);
//	                $scope.company.documents.push(JSON.parse(response));
//	            	console.log(file);
//	            	$scope.uploadedFile = JSON.parse(response)
//	            	console.log($scope.uploadedFile) ;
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
	    
	  //***	refresh funds 	****
		$scope.refreshFundParameters = function(word){
			$scope.funds =[];
			if(word){
				$scope.showFundyLoader = true ;
				africinvestFactory.getFoundFunds(word).then(function(data){
					$scope.funds = data;
					$timeout(function(){
						$scope.showFundyLoader = false ;
					},1500);
				})
			}
		} 
		
		/******/
	    
	    /***	add impacts From CSV file	***/
//	    $scope.addimpactsFromCSVfile=function(){
//	    	console.log($scope.uploadedFile) ;
//	    	$scope.uploadedFile = undefined ; 
//	    	$scope.filesToUpload = [];
//	    	if($scope.uploadedFile){
//	    		impactFactory.addimpactsFromCSVFile($scope.uploadedFile.id).then(function(data){
//	    			console.log('success') ;
//	    		})
//	    	}
//	    }
	    
});