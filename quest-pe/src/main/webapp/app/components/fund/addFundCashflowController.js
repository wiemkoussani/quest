app.controller('addFundCashflowController', function (ROOT,uiUploader,$scope, $uibModalInstance,Fund,FundCashflow,$uibModal,AfricinvestEntity, $timeout,entity,id,temporary){
	if(entity && !temporary)
		$scope.showDuplicate=true;
	$timeout(function(){
		$scope.draggableModal = {handle: ".modal-header", scroll:false }
		$('.modal-dialog').draggable($scope.draggableModal);   
	},500);
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        toolbarSticky: false,
	        charCounterCount: false,
	        placeholderText: ''
	}
	/** Date Picker **/
	$scope.dateOptions = {
			showWeeks:false
	};
	$scope.titre = "Add new fund cashflow";
	/**Initialization **/
	$scope.numberOfShares =false;
	$scope.pricePerShare = false;
	$scope.nominalValue = false;
	$scope.avgCostPrice = false;
	$scope.numbertOfCb = false;
	$scope.pricePerCb = false;
	$scope.preMoneyValuation = false;
	$scope.postMoneyValuation = false;
	$scope.ebitda = false;
	$scope.PER = false;
	$scope.priceToBook = false;
	$scope.exitType = false;
	$scope.balanceLoan = false;
	$scope.isdisabled = false;
	$scope.isValuation = false;
	$scope.fundCashflowParameters = {} ;
	$scope.fundCashflowToSave = {};
	var fundCashflowFactory = new FundCashflow();
	var africinvestFactory = new AfricinvestEntity();
	var fundFactory = new Fund();
	fundCashflowFactory.getFundCashflowParameters().then(function(data){
		$scope.fundCashflowParameters = data;
	});
	if(entity){
		fundCashflowFactory.getFundCashflow(entity.id).then(function(data){
			$scope.fundCashflowToSave = data;
			$scope.checkFundAndCompanyValidation();
			$scope.selectMe();
			$scope.titre = "Edit cashflow";
		})
	}
	
	$scope.isdisabled = false;
	if(id != -1){
		$scope.isdisabled = !$scope.isdisabled;
		fundFactory.getFund(id).then(function(data){
			$scope.fundCashflowToSave.fund = data;
		})
	}
	$scope.fundCashflowToSave.transactionNature = {"code" : ""};
	
	$scope.selectMe = function () {
		$scope.numberOfShares =false;
		$scope.pricePerShare = false;
		$scope.nominalValue = false;
		$scope.avgCostPrice = false;
		$scope.numbertOfCb = false;
		$scope.pricePerCb = false;
		$scope.preMoneyValuation = false;
		$scope.postMoneyValuation = false;
		$scope.ebitda = false;
		$scope.PER = false;
		$scope.priceToBook = false;
		$scope.exitType = false;
		$scope.balanceLoan = false;
		$scope.isRequired = false;
		$scope.isValuation = false;
	switch ($scope.fundCashflowToSave.transactionNature.code) {
    case "SUBSHARE":
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.balanceLoan = true;
    	$scope.exitType = true;
    	$scope.isRequired = true;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
		$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "BUYSHARE":
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.balanceLoan = true;
    	$scope.exitType = true;
    	$scope.isRequired = true;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
		$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "SUBPREFSHARE":
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.balanceLoan = true;
    	$scope.exitType = true;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
		$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "SELLSHARE":
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.balanceLoan = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.isRequired = true;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
		$scope.fundCashflowToSave.valuationMethod = undefined;
    	break;
    case "RMBTSHARE":
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.balanceLoan = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "DISCONVLOAN":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "VAL LOAN":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.exitType = true;   
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.isValuation = true;
        break;
    case "VALEQUITY":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.exitType = true;   
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.isValuation = true;
        break;
    case "DIV":
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "INT":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;   
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
    	break;
    case "NCP":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;   
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
    	break;
    case "ALLOTSHARERSV":
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "ALLOTSHARESPLIT":
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "CONV":
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "BUYBOND":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true; 
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
    	break;
    case "SELLBOND":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "REDBOND":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;   
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "TANT":
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;   
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "FEE -":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;   
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "FEE +":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;   
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "VARINT":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true; 
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
    case "COUPON":
    	$scope.numberOfShares = true;
    	$scope.pricePerShare = true;
    	$scope.nominalValue = true;
    	$scope.avgCostPrice = true;
    	$scope.numbertOfCb = true;
    	$scope.pricePerCb = true;
    	$scope.preMoneyValuation = true;
    	$scope.postMoneyValuation = true;
    	$scope.ebitda = true;
    	$scope.PER = true;
    	$scope.priceToBook = true;
    	$scope.exitType = true;   
    	$scope.balanceLoan = true;
    	$scope.fundCashflowToSave.numberOfShares = undefined;
    	$scope.fundCashflowToSave.pricePerShare = undefined;
    	$scope.fundCashflowToSave.nominalValue = undefined;
    	$scope.fundCashflowToSave.averageCostPricePerShare = undefined;
    	$scope.fundCashflowToSave.numberOfCB = undefined;
    	$scope.fundCashflowToSave.pricePerCB = undefined;
    	$scope.fundCashflowToSave.preMoneyValuation = undefined;
    	$scope.fundCashflowToSave.postMoneyValuation = undefined;
    	$scope.fundCashflowToSave.ebitdaMultiple = undefined;
    	$scope.fundCashflowToSave.per = undefined;
    	$scope.fundCashflowToSave.priceToBook = undefined;
    	$scope.fundCashflowToSave.exitType = undefined;
    	$scope.fundCashflowToSave.balanceLoan = undefined;
    	$scope.fundCashflowToSave.valuationMethod = undefined;
        break;
}
	};
	
	
	$scope.fundCashflowToSave.date = (new Date()).setHours(0,0,0,0);
	
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
		$scope.funds =[];
		if(word){
			$scope.showSpinner = true ;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds = data;
				$timeout(function(){
					$scope.showSpinner = false ;
				},1500);
			})
		}
	} 
	
	//***	refresh Company 	****
	$scope.refreshCompanyParameters = function(word){
		$scope.companies =[];
		if(word){
			$scope.showSpinnerCompany = true ;
			africinvestFactory.getFoundInPortfolioCompanies(word).then(function(data){
				$scope.companies = data;
				$timeout(function(){
					$scope.showSpinnerCompany = false ;
				},1500);
			})
		}
	} 
	
	$scope.checkFundAndCompanyValidation =  function () {
			if($scope.fundCashflowToSave.fund && $scope.fundCashflowToSave.company){
				fundCashflowFactory.fundAndCompanyValidation($scope.fundCashflowToSave.fund.id,$scope.fundCashflowToSave.company.id).then(function(data){
					$scope.isDisabled = data.result;
				})
			}
	}
	
	/** Save new fund cashflow **/
	$scope.ok = function () {
		if (temporary) {
			$scope.fundCashflowToSave.id = null;
			$scope.fundCashflowToSave.temporary=true;
		}
		fundCashflowFactory.saveFundCashflow($scope.fundCashflowToSave).then(function(data){
			$uibModalInstance.close($scope.fundCashflowToSave);
		},function(error){
				console.log(error);
		})
    };
    /** cancel **/
    $scope.cancel = function () {
        $uibModalInstance.dismiss('cancel');
    }; 
    
    $scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.fundCashflowToSave[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.fundCashflowToSave[field] = result;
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
                if(!$scope.fundCashflowToSave.documents)
                	$scope.fundCashflowToSave.documents=[];
                file.documentDto = JSON.parse(response);
                $scope.fundCashflowToSave.documents.push(JSON.parse(response));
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
    	var filtredArray = $scope.fundCashflowToSave.documents.filter(function(item){
    		if (item.id != documentId)
    		 return  item;
    	});
    	 $scope.fundCashflowToSave.documents = filtredArray;
    }
    
    /***	remove from uploader	***/
    $scope.removeFromUploader = function(file) {
        uiUploader.removeFile(file);
    };
    
    /** duplicate **/
    $scope.duplicate = function() {
    	var modalInstance = $uibModal.open({
    		templateUrl: 'addFundCashflow.html',
    		backdrop : false,
    		windowClass: 'modal-1',
    		size: 'lg',
    		resolve : {
				entity : function(){
			    	return entity ;
				},
				dealDetails : function(){
		        	return $scope.deal;
				},
				id : function(){
					return -1;
				},
		    	temporary : function(){
		        	return true;
		    	}
    		},
    		controller : 'addFundCashflowController',
		});
    	modalInstance.result.then(function(result){
			$uibModalInstance.close(result);
		})
	}
    
})