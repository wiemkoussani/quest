app.controller('aboutCompanyController',function(ROOT,$scope,uiUploader,$uibModal,$window,$document,$timeout,Company,$location,NotificationMsg,AfricinvestEntity){
	
	$scope.showLastLevelSector=true;
	$scope.showPercentage=true;
	$scope.showLastLevelCountry=true;
	$scope.isFullPercentageLocation= false ;
	$scope.isFullPercentageSector=false;
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	$scope.isPristine = true;
	
	/** initialization **/
	$scope.company = { statusCompany : undefined , parentGroup : undefined};
	$scope.countries = [];
	$scope.data = [];
	$scope.companyStatus = {
			PIPELINE : "Pipeline Company",
			IN_PORTFOLIO : "In Portfolio Company",
			EXITED : "Exited Company",
			DEAD : "Dead Company"
	};
	
	var dealStatusMap = {
			IDENTIFIED: "Identified",
			SCREENING_COMMITTEE: "Screening Commitee",
			TERM_SHEET: "Term Sheet",
			DUE_DILIGENCE: "Due Diligence",
			SIGNING: "Signing",
			IN_PORTFOLIO: "In Portfolio",
			EXITED: "Exited",
			DEAD: "Dead"
	};
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	$scope.statusDeal = ["IDENTIFIED","SCREENING_COMMITTEE","TERM_SHEET","DUE_DILIGENCE","SIGNING","IN_PORTFOLIO","EXITED","DEAD"];
	
	/** Tmp Static Data UI-select **/
	var companyFactory = new Company();
	var africinvestEntityFactory = new AfricinvestEntity() ;
	$scope.loaderPage= true ; 
	
	companyFactory.getCompanyParameters().then(function(data){
		$scope.companyParameters = data ; 
		for(var i = 0; i<$scope.companyParameters.countries.length;i++){
			var regionDto = $scope.companyParameters.countries[i];
			var region= {id:regionDto.id, name: regionDto.name } ;
			for(var j=0;j<regionDto.subRegions.length;j++){
				if(regionDto.subRegions[j].active){
					var subRegion = {id:regionDto.subRegions[j].id, name:regionDto.subRegions[j].name };
					var countries = regionDto.subRegions[j].countries;
					for(var k=0; k< countries.length;k++){
						if(countries[k].active){
    						var country = {id:countries[k].id , name:countries[k].name };
    						$scope.countries.push(country);
						}
					}
					$scope.countries.push(subRegion);
				}
			}
			$scope.countries.push(region);	    					
		}
		
		if($scope.dealId){
			companyFactory.getCompanyByDealId($scope.dealId).then(function(data){
				$scope.company = data ;
				
				var sumPercentSector=0;
				for(var i=0; i<$scope.company.sectors.length;i++){
				     $scope.company.sectors[i]={id:$scope.company.sectors[i].sectorDto.id,name:$scope.company.sectors[i].sectorDto.name,percent:$scope.company.sectors[i].percent};				     
				     sumPercentSector+=$scope.company.sectors[i].percent;
				}
				if(sumPercentSector==100)
					$scope.isFullPercentageSector=true;
				
				var sumPercentLocation=0;
				for(var i=0; i<$scope.company.countriesOfOperations.length;i++){
				     $scope.company.countriesOfOperations[i]={id:$scope.company.countriesOfOperations[i].locationDto.id,name:$scope.company.countriesOfOperations[i].locationDto.name,percent:$scope.company.countriesOfOperations[i].percent};
				     sumPercentLocation+=$scope.company.countriesOfOperations[i].percent;
				}
				if(sumPercentLocation==100)
					$scope.isFullPercentageLocation=true;
				
	    		angular.forEach(data.deals, function(item){
	    			var modifiedDeal = item;
	    			modifiedDeal.totalDealSize = 0;
	    			if(item.investmentEntities){
	    			if(item.investmentEntities.firstInvestment)
	    				modifiedDeal.totalDealSize += item.investmentEntities.firstInvestment.investmentSize;
	    			if(item.investmentEntities.secondInvestment)
	    				modifiedDeal.totalDealSize += item.investmentEntities.secondInvestment.investmentSize;
	    			}
	    			modifiedDeal['generatedStatus'] = dealStatusMap[item.dealStatus];
	    			$scope.data.push(modifiedDeal);
	    		});
	    		$scope.loaderPage= false ; 
			});
		}
		
	});
	
	$scope.$on('isFullPercentageLocationChanged', function (event, data) {
		  $scope.isFullPercentageLocation=data;
		});
	$scope.$on('isFullPercentageSectorChanged', function (event, data) {
		  $scope.isFullPercentageSector=data;
		});
	
	/***	Save function 	***/
	$scope.save = function(){
		if($scope.dealId){
			$scope.loaderPage= true ; 
			$scope.company.deals = $scope.data;
			for(var i=0; i<$scope.company.sectors.length;i++){
			     if(typeof($scope.company.sectors[i].percent) == "undefined"){
			    	 $scope.company.sectors[i].percent=0;
			     }
			     if(typeof($scope.company.sectors[i].sectorDto)==="undefined")
			     $scope.company.sectors[i]={id:"",sectorDto:{id:$scope.company.sectors[i].id,name:$scope.company.sectors[i].name},percent:$scope.company.sectors[i].percent};
			}
			for(var i=0; i<$scope.company.countriesOfOperations.length;i++){
			     if(typeof($scope.company.countriesOfOperations[i].percent) == "undefined"){
			    	 $scope.company.countriesOfOperations[i].percent=0;
			     }
			     $scope.company.countriesOfOperations[i]={id:"",locationDto:{id:$scope.company.countriesOfOperations[i].id,name:$scope.company.countriesOfOperations[i].name},percent:$scope.company.countriesOfOperations[i].percent};
			}
			companyFactory.saveDealCompany($scope.dealId, $scope.company).then(function(data){
				$scope.company = data ;
				//$scope.company.deals = data.deals;
				for(var i=0; i<$scope.company.sectors.length;i++){
				     $scope.company.sectors[i]={id:$scope.company.sectors[i].sectorDto.id,name:$scope.company.sectors[i].sectorDto.name,percent:$scope.company.sectors[i].percent};				     
				}
				
				for(var i=0; i<$scope.company.countriesOfOperations.length;i++){
				     $scope.company.countriesOfOperations[i]={id:$scope.company.countriesOfOperations[i].locationDto.id,name:$scope.company.countriesOfOperations[i].locationDto.name,percent:$scope.company.countriesOfOperations[i].percent};
				
				}
				$scope.loaderPage= false ; 
				NotificationMsg.successMsg('Success','Company details are successfully saved');
			})
		}
	}
	
	/***	initialize grid		***/
	$scope.options = { 
			add: function() {
				$scope.addDeal();
			},
			scrollable:true,
			title:"deals",
			content:"deal",
			withFixedHeaderSmall: true	
	};
	/***	grid initialization 	***/
	$scope.columnDefs = [
	                     {
	                    	 field: 'companyShortName',
	                    	 headerCellLabel : 'Company name',
	                    	 type : 'string',
	                    	 minWidth: '130'
	                     },
	                     {
	                    	 field: 'generatedStatus',
	                    	 headerCellLabel : 'Status',
	                    	 type: 'string',
	                    	 cellTemplate : '<span class="label" ng-class="{\'label-primary\': row.entity[col.field] == \'Identified\',\'label-info\': row.entity[col.field] == \'Screening Commitee\' || row.entity[col.field] == \'Term Sheet\',\'label-success\': row.entity[col.field] == \'Due Diligence\',\'label-danger\': row.entity[col.field] == \'Signing\',\'label-warning\': row.entity[col.field] == \'In Portfolio\',\'label-default\': row.entity[col.field] == \'Exited\' || row.entity[col.field] == \'Dead\', }">'+
	              		   					'{{row.entity[col.field]}}'+
	              		   					'</span>',
	                    	 minWidth: '150'
	                     },
	                     {
	                    	 field: 'subStatus.value',
	                    	 displayName:'Sub status',
	                    	 headerCellLabel : 'Sub status',
	                    	 type : 'string',
	                    	 minWidth: '130'
	                     },
	                     {
	                    	 field: 'investmentEntities',
	                    	 headerCellLabel : 'Funds(s)',
	                    	 type : 'string',
	                    	 minWidth:'130',
	                    	 cellClass:'multiple-col',
	                       	 cellTemplate : '<div class="content-participant">'+
			   								'	<span class="{{col.field}} row-col">'+
			                       		 	'		<span class="cell-height">'+
			         	 					'			{{row.entity[col.field].firstInvestment.investmentEntity.name}}{{row.entity[col.field].secondInvestment?", ":"" }}'+
			         	 					'		</span>'+
			         	 					'		<span ng-if="row.entity[col.field].secondInvestment" class="cell-height">'+
			         	 					'			{{row.entity[col.field].secondInvestment.investmentEntity.name}}'+
			         	 					'		</span>' +
			         	 					'   </span>'+
		         	 						'</div>' +
		         	 						'<div class="content-popover">'+
	                    	 				'	<i ng-show="grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundsTpl.html\'" popover-placement="bottom-left"></i>'+
		                    	 			'	<script type="text/ng-template" id="fundsTpl.html">'+
		                    	 			'		<span class="item-popover" >{{row.entity[col.field].firstInvestment.investmentEntity.name +"."}}</span>' +
		                    	 			'		<span class="item-popover" ng-if="row.entity[col.field].secondInvestment" >{{row.entity[col.field].secondInvestment.investmentEntity.name +"."}}</span>' +
		                    	 			'	</script>'+
		                    	 			'</div>'
	                     },
	                     {
	                    	 field: 'totalDealSize',
	                    	 headerCellLabel : 'Deal Size(Total)',
	                    	 type : 'string',
	                    	 minWidth: '140',
	                       	 cellTemplate : '<span class="cell-height center-item">'+
	         	 							'{{row.entity[col.field] | number}}'+
	         	 							'</span>'
	                     },
	                     {
	                    	 field: 'currency.name',
	                    	 headerCellLabel : 'Currency',
	                    	 displayName:'Currency',
	                    	 minWidth: '100',
	                    	 type : 'string'
	                     },
	                     {
	                    	 field: 'closingProbability.value', 
	                    	 displayName:'Probability',
	                    	 headerCellLabel : 'Probability',
	                    	 minWidth: '110',
	                    	 type : 'string'
	                     },
	                     {
	                    	 field: 'office.officeName', 
	                    	 displayName:'Office',
	                    	 headerCellLabel : 'Office',
	                    	 minWidth: '110',
	                    	 type : 'string'
	                     },
	                     {
	                    	 field: 'country.name', 
	                    	 displayName:'Region',
	                    	 headerCellLabel : 'Region',
	                    	 type : 'string',
	                    	 minWidth:'100'
	                     },
	                     {
	                    	 field: 'sourceName', 
	                    	 headerCellLabel : 'Deal source',
	                    	 type : 'string',
	                    	 minWidth:'130',
	                     },
	                     {
	                    	 field: 'identifiedDate', 
	                    	 headerCellLabel : 'Start date',
	                    	 type : 'date',
	                    	 minWidth: '150',
	                    	 cellFilter: 'date:\'dd/MM/yyyy\'',
	                     },
	                     ];
	
	/** Add deal Popup **/
	$scope.addDeal = function(deal) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedDeal.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addSummarizedDealController',
	        resolve : {
	    	 	companyId: function(){
		        	return $scope.company.id ;
		        },
	        },
	 });
	 modalInstance.result.then(function(result){
		 if(result){
			 if(!deal){
		    			var modifiedDeal = result;
		    			modifiedDeal.totalDealSize = 0;
		    			if(result.investmentEntities){
			    			if(result.investmentEntities.firstInvestment && result.investmentEntities.firstInvestment.investmentSize && 
			    					result.investmentType == "CROSSINV"){
			    				modifiedDeal.totalDealSize += result.investmentEntities.firstInvestment.investmentSize;
			    				$scope.data.push(modifiedDeal);
			    			}else if(result.investmentEntities.firstInvestment && result.investmentEntities.firstInvestment.investmentSize && 
			    					result.investmentType == "FOLLOWONINV"){
			    				 for(var i = 0;i<$scope.data.length;i++){
			    					 if($scope.data[i].investmentEntities.firstInvestment !=null && $scope.data[i].investmentEntities.secondInvestment == null
			    							 && angular.equals($scope.data[i].investmentEntities.firstInvestment.investmentEntity, result.investmentEntities.firstInvestment.investmentEntity)){
			    						 $scope.data[i].relatedInvestments.push(result.investmentEntities.firstInvestment);
			    					 }
			    				 }
			    			
			    			}
			    			else{
			    				alert("ERROR");
			    			}
			    		}
			 }else{
				 for(var i = 0;i<$scope.data.length;i++){
					 if($scope.data[i]===deal){
						 $scope.data[i] =  result;
						 break ;
					 }
				 }
			 }
		 }
	 });
		
	}
	
	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 78 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 78 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	$scope.dealControl = {addFunction: $scope.addDeal}

	//***	refresh parent group	****
	$scope.parentGroupParameters = [];
	$scope.refreshParentGroup = function(word){
		$scope.parentGroupParameters = [];
		if(word){
			$scope.showParentGroupSpinner = true;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.parentGroupParameters = data ;
				$scope.showParentGroupSpinner = false;
			})
		}
	}

	
	$scope.addCompanyAndRefreshParentGroup= function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	    });
		modalInstance.result.then(function(result){
			if(result){
				var addedCompany = {id:result.id, name:result.name, type:"OTHER_COMPANY"};
				$scope.parentGroupParameters.push(addedCompany);
				$scope.company.parentGroup= addedCompany;
			}
		})
    }
	//***	refresh Auditors	****

	$scope.auditorsParameters = [];
	$scope.refreshAuditors = function(word){
		$scope.auditorsParameters = [];
		if(word){
			$scope.showAuditorsSpinner = true;
			africinvestEntityFactory.getFoundCompaniesOtherCompaniesContacts(word).then(function(data){
				$scope.auditorsParameters = data ;
				$scope.showAuditorsSpinner = false;
			})
		}
	}

	
	$scope.addCompanyAndRefreshAuditors= function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	    });
		modalInstance.result.then(function(result){
			if(result){
				var addedCompany = {id:result.id, name:result.name, type:"OTHER_COMPANY"};
				$scope.auditorsParameters.push(addedCompany);
				$scope.company.auditors= addedCompany;
			}
		})
    }
	/******************************************************************************************************************************************	
	 * **************************************************************************************************
	 * ***************************************************************************************************************************************/
	$scope.getTextEditor = function(field){
		$scope.isPristine = false;
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.company[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.company[field] = result;
		})
	}
	
	/***	Up loading files 	****/
	$scope.filesToUpload = [];
    $scope.uploadFiles = function() {
        uiUploader.startUpload({
        	url: ROOT+'rest/erp/files/upload',
            concurrency: 2,
            onProgress: function(file) {
                $scope.$apply();
            },
            onCompleted: function(file, response) {
                if(!$scope.company.legalFiles)
                	$scope.company.legalFiles=[];
                file.documentDto = JSON.parse(response);
                $scope.company.legalFiles.push(JSON.parse(response));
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
    
    /***	delete document***/
    $scope.deleteDocument=function(documentId){
    	var filtredArray = $scope.company.legalFiles.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.company.legalFiles = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
});