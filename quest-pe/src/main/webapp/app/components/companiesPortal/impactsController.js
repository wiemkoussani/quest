app.controller('impactsController', function($scope, Companies, $location,
		RedirectionCompaniesPortalFactory) {

	/** * initialize grid Contacts ** */
	$scope.showGrid = false;
	var companiesFactory = new Companies();
	$scope.itemPerPage = 20;

	$scope.columnDefs = [ {
		field : 'financialSector.value',
		headerCellLabel : 'Type',
		type : 'string'
	}, {
		field : 'year',
		headerCellLabel : 'Year',
		type : 'string',
	}, {
		field : 'currency.name',
		headerCellLabel : 'Currency',
		type : 'string',
	}, ];

	/** Get Fund Url Params* */
	$scope.getId = function() {
		var params = $location.search();
		if (params && params.id) {
			return Number(params.id);
		}
		return null;
	};
	$scope.dealId = $scope.getId();

	$scope.refresh = function(page) {
		companiesFactory.getImpactsByCompany($scope.dealId, page,
				$scope.itemPerPage).then(function(data) {
			$scope.data = data.results;
			$scope.paginationOptions = {
				totalItems : data.count,
				getPage : function(newPage, pageSize) {
					$scope.refresh(newPage)
				},
				itemsPerPage : $scope.itemPerPage
			}
			$scope.showGrid = true;
		}, function(error) {
			console.log(error);
		});

		$scope.options = {
			edit : function(entity) {
				RedirectionCompaniesPortalFactory.redirectToEditImpactPage(
						$scope.dealId, entity.id);
			},
			add : function() {

			},
			title : "impact data",
			scrollable : true
		}
	}
	$scope.data = [];
	$scope.refresh(1);
	/** Add Impact Modal * */
	$scope.add = function() {
		RedirectionCompaniesPortalFactory
				.redirectToAddImpactPage($scope.dealId);
	}

})