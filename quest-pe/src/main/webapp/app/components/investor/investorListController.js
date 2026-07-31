app.controller('investorListController',function($scope,$uibModal,$window,uiUploader,Investor,$timeout,ROOT){
	$scope.showLastLevelCountry=false;
	var investorFactory = new Investor();
	$scope.filterElement = false;
	$scope.filter = {};
	$scope.itemsPerPage = 20;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	var investorStatusMap = {
			CURRENT_INVESTOR: "Current investor",
			PROSPECTIVE_INVESTOR: "Prospective investor",
	};
	
	$scope.statusInvestor = ["CURRENT_INVESTOR","PROSPECTIVE_INVESTOR"];
	
	$scope.HasAddInvestorPermission = false;
	$scope.HasRemoveInvestorPermission = false;
	$scope.HasExportInvestorsPermission = false;
	$scope.HasImportInvestorsPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addInvestor"){
			$scope.HasAddInvestorPermission=true;
		}
		if($scope.roles[i]=="removeInvestor"){
			$scope.HasRemoveInvestorPermission=true;
		}
		if($scope.roles[i]=="exportInvestorsToExcel"){
			$scope.HasExportInvestorsPermission=true;
		}
		if($scope.roles[i]=="importInvestorsFromExcel"){
			$scope.HasImportInvestorsPermission=true;
		}
	}
	
	/***** display Deal Status in the multiselect ***/
	$scope.displayInvestorStatus = function(type){
		return investorStatusMap[type];
	}
	
	/*** Sort ***/
	var sortCategoriesMap = {
			"creationDate": "Default sort",
			"status": "Investor Status",
	};
	$scope.sortParam = "";
	$scope.sortCategories = ["creationDate","status"];
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	/***/
	investorFactory.getSearchParam().then(function(data){
		$scope.investorParameter = data;
	})
	
	$scope.columnDefs=[
					{
						field: 'shortName',
						headerCellLabel : 'Short name',
						type:'string',
						minWidth:"130"
					},
					{
						field: 'category.value',
						displayName:'Category',
						headerCellLabel : 'Category',
						type:'string',
						minWidth:'100'
					},
					{
						field: 'adress',
						headerCellLabel : 'Adress',
						type:'string',
						minWidth:'100',
				        cellFilter: 'htmlToPlaintext',
					},
					{
						field: 'about',
						headerCellLabel : 'About',
						type:'string',
						minWidth:'100',
				        cellFilter: 'htmlToPlaintext',
					},
					{
						field : 'countries',
				    	isMultiple: true,
				    	headerCellLabel :'Countries',
				    	type: 'object',
				    	minWidth:'100',
				    	cellClass:'multiple-col',
						cellTemplate : '<div class="content-participant">'+
						   			   '	<span class="{{col.field}} row-col">'+
						   			   '		<span ng-repeat="item in row.entity[col.field]">'+
								   	   '			{{grid.appScope.countries(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}' +
								   	   '		</span>'+
								   	   '	</span>'+
								   	   '</div>'+
								   	   '<div class="content-popover">'+
								       '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'contriesTpl.html\'" popover-placement="bottom-left"></i>'+
							           '	<script type="text/ng-template" id="contriesTpl.html">'+
							           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
							           '	</script>'+
							           '</div>',
						 columnFunctions :	{
						 	countries : function(item){
						         	return item.name;
						 	}
						 }		  
					}
					
					];
	
	$scope.showGrid=false ;
	var refresh = function(page,itemsPerPage,sortParam) {
		$scope.isDataFiltered = false;
		$scope.loaderPage = true;
			investorFactory.getAllInvestors(page,itemsPerPage,sortParam).then(function(data){
				$scope.data = data.results ;
				$scope.paginationOptions={
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							refresh(newPage,$scope.paginationOptions.itemsPerPage,sortParam);
						},
						itemsPerPage : itemsPerPage
				}
				$scope.loaderPage = false;
				$scope.showGrid=true ;
			})
	}
	refresh(1,$scope.itemsPerPage,$scope.sortParam);
	
	$scope.investorsOptions={
			edit : function(entity){
			    if($scope.HasAddInvestorPermission){
			    	link = "investorsIndex.html#/investorManagement/editProfile/main?id="+entity.id;
				    $window.open(link);	
     			}else{
     				var message="Sorry you do not have permission to edit investors";
					var popupType = popupTypesEnum.WARNING;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertInvestorList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertInvestorListController',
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
			},
			remove : function(row){
				investorFactory.verifieInvestorExistence(row.id).then(function(data){
				if(!data.exist){
					if($scope.HasRemoveInvestorPermission){
						var message="Do you really want to delete this investor ?";
						var popupType = popupTypesEnum.CONFIRMATION;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertInvestorList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertInvestorListController',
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
		    				investorFactory.removeInvestor(row.id).then(function(data){
		    				refresh($scope.currentPage,$scope.itemsPerPage) ;
		    				})
		    			})
					}else{
						var message="Sorry you do not have permission to delete investors";
						var popupType = popupTypesEnum.WARNING;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertInvestorList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertInvestorListController',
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
						var message="This investor can not be deleted!";
						var popupType = popupTypesEnum.WARNING;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertInvestorList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertInvestorListController',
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
    			})
    		},
			scrollable:true,
			title : "investors",
			content : "investor",
			withFixedHeader: true
		
	}
	
	$scope.getContactParameters= function(){
		$scope.filterElement = !$scope.filterElement;
	}
	
	
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered=true;
			investorFactory.getFilteredInvestors($scope.filter,1,itemsPerPage).then(function(data){
				$scope.showGrid=false ;
				$scope.loaderPage = true ;
				$scope.data=data.results;
				$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.currentPage = newPage;
						investorFactory.getFilteredInvestors($scope.filter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
							$scope.data = pageData.results ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : itemsPerPage
				}
				$scope.showGrid=true;
				$scope.loaderPage = false ;
			})
	}
	
	$scope.resetFilter = function(){
		$scope.filter={'locations':[],'categories':[]};
	}
	
	/**************************************		File uploading 	***********************************************/
	 $scope.filesToUpload = [];
	 $scope.uploadedFile = undefined ; 
	 
 	$scope.uploadFiles = function() {
        uiUploader.startUpload({
            url: ROOT+'rest/erp/investors/sendFileToImportService',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
//	                if(!$scope.company.documents)
//	                	$scope.company.documents=[];
//	                file.documentDto = JSON.parse(response);
//	                $scope.company.documents.push(JSON.parse(response));
//            	console.log(file);
//            	$scope.uploadedFile = JSON.parse(response);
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
    		console.log(e);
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
	
	$scope.exportData = function(){
		$scope.loaderPage = true ;
    	if($scope.isDataFiltered){
    		investorFactory.exportFilteredInvestors($scope.filter).then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}else{
    		investorFactory.exportAllInvestors().then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}
    }
	
	$scope.sort = function(){
		$scope.showGrid=false ;
		refresh(1,$scope.itemsPerPage,$scope.filter.sortParam);
	}
	    
})