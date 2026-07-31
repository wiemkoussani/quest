app.controller('addImpactController', function($scope,Company, Impact, Deal, $timeout, $uibModal, NotificationMsg, RedirectionFactory, $location) {
	/** Initialization **/

	var impactFactory = new Impact();
	var companyFactory = new Company();
	var dealFactory = new Deal();
	$scope.template = 'impactClassic.html' ;
	$scope.dealId = $scope.getId();
	$scope.idImpact = $scope.getImpactId();
	$scope.impactData = {
		'otherIndicators' : [],
		'impactAccidents' : []
	};
	$scope.froalaOptions = {
		key : '8SXSJ1LHAFJVCXCLS==',
		toolbarButtons : [],
		pluginsEnabled : null,
		toolbarSticky : false,
		charCounterCount : false,
		placeholderText : '',
	}
	$scope.accident = {
		'id' : '',
		'comment' : undefined,
		'numberOfAccident' : undefined,
		'indicator' : {}
	}
	$scope.indicatorColumnDefs = [
		{
			field : 'indicator.name',
			displayName : 'Name',
			headerCellLabel : 'Name',
			minWidth : '130'
		},
		{
			field : 'value',
			displayName : 'Value',
			headerCellLabel : 'Value',
			minWidth : '100'
		},
	];


	$scope.accidentColumnDefs = [
		{
			field : 'indicator.accidentType',
			displayName : 'Accident Type',
			headerCellLabel : 'Accident Type',
			minWidth : '130'
		},
		{
			field : 'numberOfAccident',
			displayName : 'Number Of Accident',
			headerCellLabel : 'Number Of Accident',
			minWidth : '100'
		},
		{
			field : 'comment',
			displayName : 'Comment',
			headerCellLabel : 'Comment',
			minWidth : '100'
		},
	];

	/** Get impactId Url Params**/
	$scope.getTemporary = function() {
		var params = $location.search();
		if (params && params.temporary) {
			return params.temporary;
		}
		return null;
	};
	
	$scope.setYearNavigation=function(data){
		if(data.previousImpactId!=data.id){
			$scope.hasPrev=true;
		}
		else 
			$scope.hasPrev=false;
		if(data.nextImpactId!=data.id){
			$scope.hasNext=true;
		}
		else 
			$scope.hasNext=false;
	}

	$scope.idImpact = $scope.getImpactId();
	$scope.years = [];
	$scope.getYears = function() {
		var year = 2027;
		for (var i = 1970; i <= year; i++) {
			$scope.years.push(i);
		}
	}
	$scope.getYears();
	var date = new Date();
	$scope.impactData.year = date.getFullYear() - 1;

	if ($scope.idImpact != null) {
		impactFactory.getImpactById($scope.idImpact).then(function(data) {
			$scope.impactData = data;
			$scope.setYearNavigation(data);
			$scope.originalImpact = data;
			$scope.changeTemplate($scope.impactData.financialSector.value);
			$scope.loaderPage = true ;
			if ($scope.impactData.financialSector.value.toLowerCase() == 'banking') {
				impactFactory.getImpactBankingById($scope.idImpact).then(function(data) {
					data.company = $scope.impactData.company;
					$scope.impactData = data;
					$scope.loaderPage = false ;
				})
			} else if ($scope.impactData.financialSector.value.toLowerCase() == 'insurance') {
				impactFactory.getImpactInsuranceById($scope.idImpact).then(function(data) {
					data.company = $scope.impactData.company;
					$scope.impactData = data;
					$scope.loaderPage = false ;
				})
			} else if ($scope.impactData.financialSector.value.toLowerCase() == 'classic') {
				impactFactory.getImpactClassicById($scope.idImpact).then(function(data) {
					data.company = $scope.impactData.company;
					$scope.impactData = data;
					$scope.loaderPage = false ;
				})
			}
			$scope.originalImpact = $scope.impactData;
			console.log($scope.originalImpact);
		})
	} else {
		dealFactory.getCompanyName($scope.dealId).then(function(data) {
			$scope.impactData.company = data;
			companyFactory.getFinancialAndImpactParameters($scope.dealId).then(function(data) {
				$scope.financialParameters = data;
				$scope.impactData.financialSector = $scope.financialParameters.financialSector;
				for (var i = 0; i < data.impactAccidentIndicators.length; i++) {
					$scope.accident.indicator = data.impactAccidentIndicators[i];
					$scope.impactData.impactAccidents.push($scope.accident);
					$scope.accident = {
						'id' : '',
						'comment' : undefined,
						'numberOfAccident' : undefined,
						'indicator' : {}
					}
				}
			})
		})
	}

	$scope.changeModel = function(year) {
		$scope.impactData.year = year ;
	}

	$scope.changeTemplate = function(sector) {
		if (sector.toLowerCase() == 'banking') {
			$scope.template = "impactBanking.html" ;

		} else if (sector.toLowerCase() == 'insurance') {
			$scope.template = 'impactInsurance.html' ;
		} else if (sector.toLowerCase() == 'classic') {
			$scope.template = 'impactClassic.html' ;
		}
		if (!$scope.originalImpact || $scope.originalImpact.financialSector.value != sector) {
			$scope.impactData.otherIndicators = [];
			impactFactory.getImpactIndicatorsByCompanyAndSector($scope.dealId, sector).then(function(data) {
				for (var i = 0; i < data.length; i++) {
					var indicatorValue = {
						'indicator' : {},
						'value' : undefined
					};
					indicatorValue.indicator = data[i];
					$scope.impactData.otherIndicators.push(indicatorValue);
				}
			})
		} else {
			$scope.impactData.otherIndicators = $scope.originalImpact.otherIndicators;
		}
	}

	$scope.refresh = function(entity) {
		RedirectionFactory.redirectToEditImpactPage($scope.dealId, entity.id);
	},

	$scope.save = function() {
		var exist=false;
		if(!$scope.originalImpact || $scope.originalImpact.year!=$scope.impactData.year){
			impactFactory.checkIfImpactExist($scope.dealId,$scope.impactData.year).then(function(data){
				exist=data.result;
				if(exist){
					var message="Impact already exist !";
					var modalInstance = $uibModal.open({
				        templateUrl: 'alertAddImpact.html',
				        backdrop : false,
				        windowClass: 'modal-1',
				        controller : 'alertAddImpactController',
				        resolve :{
	    					message:function(){
	    						return message;
	    					},
	    				}
				     });
					modalInstance.result.then(function(result){
						if(result == true){
							return;
						}
					})
				}else{
					$scope.saveImpact();
				}
			});
		}
		else{
			$scope.saveImpact();
		}
	}
	$scope.saveImpact=function(){
		$scope.loaderPage = true ;
		var temporary = $scope.getTemporary();
		if (temporary) {
			$scope.impactData.id = null;
		}
		if ($scope.impactData.financialSector.value.toLowerCase() == 'banking') {
			companyFactory.saveImpactBanking($scope.impactData).then(function(data) {
				$scope.originalImpact = angular.copy(data);;
				$scope.impactData = data ;
				$scope.idImpact=data.id;
				$scope.setYearNavigation(data);
				$scope.loaderPage = false ;
				$scope.refresh(data);
				NotificationMsg.successMsg('Success', 'Financial Banking was successfully saved');
			})
		} else if ($scope.impactData.financialSector.value.toLowerCase() == 'insurance') {
			companyFactory.saveImpactInsurance($scope.impactData).then(function(data) {
				$scope.originalImpact = angular.copy(data);
				$scope.impactData = data ;
				$scope.idImpact=data.id;
				$scope.setYearNavigation(data);
				$scope.loaderPage = false ;
				$scope.refresh(data);
				NotificationMsg.successMsg('Success', 'Financial Insurance was successfully saved');
			})
		} else if ($scope.impactData.financialSector.value.toLowerCase() == 'classic') {
			companyFactory.saveImpactClassic($scope.impactData).then(function(data) {
				$scope.originalImpact = angular.copy(data);
				$scope.impactData = data ;
				$scope.idImpact=data.id;
				$scope.setYearNavigation(data);
				$scope.loaderPage = false ;
				$scope.refresh(data);
				NotificationMsg.successMsg('Success', 'Classic Financial was successfully saved');
			})
		}
	}

	$scope.duplicate = function() {
		$scope.loaderPage = true;
		$timeout(function() {
			$scope.loaderPage = false;
		}, 500)
		$scope.impactData.year = null;
		RedirectionFactory.redirectToDuplicatedImpactPage($scope.dealId, $scope.idImpact);
	}
	
	$scope.previousImpact=function(){
		impactFactory.getImpactById($scope.idImpact).then(function(data) {
			RedirectionFactory.redirectToEditImpactPage($scope.dealId, data.previousImpactId);	
			window.location.reload();
		});
	}
	$scope.nextImpact=function(){
		impactFactory.getImpactById($scope.idImpact).then(function(data) {
			RedirectionFactory.redirectToEditImpactPage($scope.dealId, data.nextImpactId);	
			window.location.reload();
		});
	}
	$scope.cancel = function() {
		$scope.impactData = {};
		dealFactory.getCompanyName($scope.dealId).then(function(data) {
			$scope.impactData.company = data;
		})
		// refresh grids
		$scope.showGrid = false;
		$timeout(function() {
			$scope.showGrid = true;
		})
	}

	$scope.addIndicator = function(entity, index) {
		var modalInstance = $uibModal.open({
			templateUrl : 'addImpactIndicator.html',
			backdrop : false,
			windowClass : 'modal-1',
			controller : 'addImpactIndicatorController',
			resolve : {
				entity : function() {
					return angular.copy(entity);
				}
			},
		});
		modalInstance.result.then(function(result) {
			if (typeof index === 'undefined') {
				$scope.impactData.otherIndicators.push(result);
			} else {
				$scope.impactData.otherIndicators[index] = result;
			}
		})
	}

	$scope.addImpactAccident = function(entity, index) {
		var modalInstance = $uibModal.open({
			templateUrl : 'addImpactAccident.html',
			backdrop : false,
			windowClass : 'modal-1',
			controller : 'addImpactAccidentController',
			resolve : {
				entity : function() {
					return angular.copy(entity);
				}
			},
		});
		modalInstance.result.then(function(result) {
			if (typeof index === 'undefined') {
				$scope.impactData.impactAccidents.push(result)
			} else {
				$scope.impactData.impactAccidents[index] = result;
			}
		})
	}

	$scope.indicatorsControl = {
		addFunction : $scope.addIndicator
	};
	$scope.accidentsControl = {
		addFunction : $scope.addImpactAccident
	};

	$scope.options = {
		edit : function(entity) {
			var index;
			for (var i = 0; i < $scope.impactData.otherIndicators.length; i++) {
				if ($scope.impactData.otherIndicators[i].indicator.name == entity.indicator.name) {
					index = i;
					break
				}
			}
			$scope.addIndicator(entity, index);
		},
		add : function() {
			$scope.addIndicator();
		},
		scrollable : true,
		title : "Other indicator",
		content : "Other indicator",
		withFixedHeaderSmall: true

	};

	$scope.accidentOptions = {
    		edit : function(entity){
    			var index;
    			for(var i = 0 ; i < $scope.impactData.impactAccidents.length; i++){
					if ($scope.impactData.impactAccidents[i].indicator.accidentType == entity.indicator.accidentType){
						index = i;
						break
					}
				}
    			$scope.addImpactAccident(entity, index);
			},
		add : function() {
			$scope.addImpactAccident();
		},
		scrollable : true,
		title : "Impact Accident",
		content : "Impact Accident",
		withFixedHeaderSmall: true

	};

});