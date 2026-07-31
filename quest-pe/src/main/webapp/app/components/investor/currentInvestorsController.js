app.controller('currentInvestorsController',function($scope,$uibModal,$window,uiUploader,Investor,$timeout,ROOT){
	$scope.showLastLevelCountry=true;
	var investorFactory = new Investor();
	$scope.filterElement = false;
	$scope.filter = {};
	$scope.itemsPerPage = 20;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	investorFactory.getSearchParam().then(function(data){
		$scope.investorParameter = data;
	})
	
	$scope.HasAddInvestorPermission = false;
	$scope.HasImportInvestorsPermission = false;
	$scope.HasRemoveInvestorPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addInvestor"){
			$scope.HasAddInvestorPermission=true;
		}
		if($scope.roles[i]=="importInvestorsFromExcel"){
			$scope.HasImportInvestorsPermission=true;
		}
		if($scope.roles[i]=="removeInvestor"){
			$scope.HasRemoveInvestorPermission=true;
		}
	}
	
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
	var refresh = function(page,itemsPerPage) {
		$scope.loaderPage = true;
			investorFactory.getCurrentInvestors(page,itemsPerPage).then(function(data){
				$scope.data = data.results ;
				$scope.paginationOptions={
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							refresh(newPage,$scope.paginationOptions.itemsPerPage);
						},
						itemsPerPage : itemsPerPage
				}
				$scope.loaderPage = false;
				$scope.showGrid=true ;
			})
	}
	refresh(1,$scope.itemsPerPage);
	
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
    				console.log(data)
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
			withFixedHeader: true,
		
	}
	
	$scope.getContactParameters= function(){
		$scope.filterElement = !$scope.filterElement;
	}
	
	
	$scope.filterResult = function(){
			$scope.filter.status = [];
			$scope.filter.status.push("CURRENT_INVESTOR");
			investorFactory.getFilteredInvestors($scope.filter,1).then(function(data){
				$scope.showGrid=false ;
				$scope.loaderPage = true ;
				$scope.data=data.results;
				$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.currentPage = newPage;
						investorFactory.getFilteredInvestors($scope.filter,newPage).then(function(pageData){
							$scope.data = pageData.results ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : 20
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
	    
})