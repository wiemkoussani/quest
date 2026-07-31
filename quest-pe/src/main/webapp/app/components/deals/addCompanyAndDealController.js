app.controller('addCompanyAndDealController',function($scope,$rootScope,Deal,RedirectionFactory,NotificationMsg,$timeout,CompanyAndDeal,AfricinvestEntity){
	/***	initialization	***/
	$scope.isFullPercentageSector= false ;
	$scope.showLastLevelSector=true;
	$scope.showPercentage=true;

	$scope.companyAndDeal = { 
			company : { id : undefined, name : undefined, africinvestSector : undefined, businessDescription : undefined, statusCompany : undefined, office : undefined, parentGroup :undefined,
				country : undefined, sectors : [],identificationDate : (new Date()).setHours(0,0,0,0)
			}, 
			deal : {id : undefined, sourceName : undefined, sourceType : undefined, investmentType : undefined, 
				investments:{firstInvestment : {investmentEntity : undefined, investmentSize: undefined}, secondInvestment : {investmentEntity : undefined, investmentSize: undefined}}
			}
	} ;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: '',
	}
	$scope.countries = [];
	$scope.isPristine = true;
	
	$scope.investmentTypes = {COINV: 'Co Investment',INITIALINV: 'Initial Investment'};
	$scope.investmentTypesKeys = Object.keys($scope.investmentTypes);
	
	var companyAndDealFactory = new CompanyAndDeal();
	var africinvestEntityFactory = new AfricinvestEntity() ;
	
	companyAndDealFactory.getParameters().then(function(data){
		$scope.companyAndDealParameters = data;
//		for(var i = 0; i<$scope.companyAndDealParameters.countries.length;i++){
//			var regionDto = $scope.companyAndDealParameters.countries[i];
//			var region= {id:regionDto.id, name: regionDto.name } ;
//			for(var j=0;j<regionDto.subRegions.length;j++){
//				if(regionDto.subRegions[j].active){
//					var subRegion = {id:regionDto.subRegions[j].id, name:regionDto.subRegions[j].name };
//					var countries = regionDto.subRegions[j].countries;
//					for(var k=0; k< countries.length;k++){
//						if(countries[k].active){
//    						var country = {id:countries[k].id , name:countries[k].name };
//    						$scope.countries.push(country);
//						}
//					}
//					$scope.countries.push(subRegion);
//				}
//			}
//			$scope.countries.push(region);	    					
//		}
	});
	/****	Country List	****/
	$scope.countries = [];
	$scope.refreshCountryList = function(word){
		$scope.countries = [];
		if(word){
			$scope.countrySpinner = true;
			companyAndDealFactory.getCountryList(word).then(function(data){
				$scope.countries = data;
				$scope.countrySpinner = false;
			});
		}
	}
	
	
	/****	Parent group parameters	****/
	$scope.parentGroupParameters = [] ; 
	$scope.refreshParentGroupParameters = function(word){
		$scope.parentGroupParameters = [];
		if(word){
			$scope.parentGroupSpinner = true;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.parentGroupParameters = data ; 
				$scope.parentGroupSpinner = false;
			})
		}
	}
	
	$scope.$watch('countries.result',function(val){
	});
	$scope.$on('isFullPercentageSectorChanged', function (event, data) {
		  $scope.isFullPercentageSector=data;
		});
	
	/** Initialization **/
	$scope.divideInput = false ;
	
	
	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss()
	};
	
	/**	to enable modal draggable	**/
    setTimeout(function () {
    	$scope.draggableModal ={handle: ".modal-header", scroll:false } ;
    	$('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
    /** Select investement type and divide inputs **/
    $scope.selectInvestementType = function(investmentType) {
    	if (investmentType  == "COINV")
    		$scope.divideInput = true;
    	else
    		$scope.divideInput = false;
    }
    
    var dealFactory = new Deal() ;
	
	$scope.loaderPage = true ; 
	dealFactory.getDealTeamParameters().then(function(data){
		$scope.dealTeamParameters = data ; 
	}) 
//    
    $scope.save = function(){
		for(var i=0; i<$scope.companyAndDeal.company.sectors.length;i++){
		     if(typeof($scope.companyAndDeal.company.sectors[i].percent) == "undefined"){
		    	 $scope.companyAndDeal.company.sectors[i].percent=0;
		     }
		     $scope.companyAndDeal.company.sectors[i]={id:"",sectorDto:{id:$scope.companyAndDeal.company.sectors[i].id,name:$scope.companyAndDeal.company.sectors[i].name},percent:$scope.companyAndDeal.company.sectors[i].percent};
		}
		
    	companyAndDealFactory.save($scope.companyAndDeal).then(function(data){
//    		$rootScope.ShowSuccessNotification=true ;
    		//RedirectionFactory.redirectToDeals();
    		RedirectionFactory.redirectToAboutTheDeal(data.deal.id);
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
		        	var textToEdit = angular.copy($scope.companyAndDeal.company[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			if (result.length != 0) 
			$scope.isPristine = true;
			$scope.companyAndDeal.company[field] = result;
			
		})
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
				$scope.companyAndDeal.company.parentGroup= addedCompany;
			}
		})
    }
	
});