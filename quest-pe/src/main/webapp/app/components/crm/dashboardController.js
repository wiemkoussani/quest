app.controller('dashboardController',function($scope,$timeout,Dashboard, Contact, ROOT){
	
	var dashboardFactory= new Dashboard();
	$scope.date = (new Date()).setHours(0,0,0,0);
	$scope.dashboardParams={};
	
	dashboardFactory.getDashboard().then(function(data){
		$scope.dashboardParams=data;
		$scope.map=[];
		
		function getMap(d){
			var map=[];
			for (var i = 0; i < d.length; i++) {
				var city=d[i]['country']+" - "+d[i]['pipelineCompaniesNumber'];
				map.push({"latLng": [d[i]['latitude'],d[i]['longitude']], "name": city});
				}
	        return map;		
		};
		$scope.map=getMap($scope.dashboardParams.mapPipelineCompanies);
		
		function getHighchartDate(d){
	        var result=[];
	        var keys=Object.keys(d).sort();
	        for (var i = 0; i < keys.length; i++) {
	        	result.push([parseInt(keys[i]),d[keys[i]]]);
	        	}
	        console.log('result',result)
	        return result;
		};
		
		function getHighchartFund(d){
	        var result=[];
	        var categories=[];
	        var values=[];
	        var keys=Object.keys(d).sort();
	        for (var i = 0; i < keys.length; i++) {
	        	categories.push(keys[i]);
	        	values.push(d[keys[i]]);
	        	}
	      result.push(categories,values);
	        return result;
		}; 
		var funds=getHighchartFund($scope.dashboardParams.dashboardChartDto.paidInHistory)[0];
	    $timeout(function(){		
		// CSSMap;
	    	$("#map-africa").CSSMap({
	    		"size":430,
	    		mapStyle: "vintage",
	    		activateOnLoad:["afr10", "afr4", "afr59","afr1","afr2","afr15","afr51"]
	    	});
		
		// OWL Carousel
	    	$(".owl-carousel").owlCarousel({
	    		items:1,
	    		loop:true,
	    		autoplay:true,
	    		autoplayTimeout:3000,
	    		autoplayHoverPause:true
	    	});
		 
		    
	    	//Vector Map */
	    	var jvm_wm = new jvm.WorldMap(
	    			{container: $('#dashboard-map-seles'),
	    				map: 'world_mill_en', 
	    				backgroundColor: '#FFFFFF',                                      
	    				regionsSelectable: true,
	    				regionStyle: {selected: {fill: '#B64645'},
	    					initial: {fill: '#33414E'}},
	    					markerStyle: {initial: {fill: '#EE6B4B',
	    						stroke: '#EE6B4B'}},
	    						markers:getMap($scope.dashboardParams.mapPipelineCompanies)
	    			});
	    	
	    	
	    	// HighChart Gross and NetIRR
	    	Highcharts.chart('highchartGrossAndNetIrr',{
	    		chart: {
	    	        height: 240
	    	    },
	    		title: {
	    			text: ''
	            },
	            subtitle: {
	                text: ''
	            },
	            yAxis: {
	            	min: 0,
	            	max: 100,
	            	tickInterval: 25,
	                title: {
	                    text: ''
	                }
	            },
	            xAxis: {
	                type: 'datetime',
	                dateTimeLabelFormats: {
	                	month: '%b %y'
	                		}
	            },
	            plotOptions: {
	                series: {
	                    label: {
	                        connectorAllowed: false
	                    }
	                }
	            },
	            series: [
	            {
	                name:'Gross IRR',
	                data:
	                	getHighchartDate($scope.dashboardParams.dashboardChartDto.grossIrrHistory) ,
		    	        color : '#33414E'     
	            },
	            {
	                name:'Net IRR',
	                data: 
	                	getHighchartDate($scope.dashboardParams.dashboardChartDto.netIrrHistory),
	                	color:	'#66CCCC'
	            }
	            ],
	            responsive: {
	                rules: [{
	                    condition: {
	                        maxWidth: 500
	                    },
	                 chartOptions: {
	                        legend: {
	                            layout: 'horizontal',
	                            align: 'center',
	                            verticalAlign: 'bottom'
	                            	}
	                    }
	                    }]
	            }
	            });
	    	
	    	//Highchart Gross Multiple 
	    	Highcharts.chart('highchartGrossMultiple', {
	    		chart: {
	    	        height: 240
	    	    },
	    	
	    	    title: {
	    	        text: ''
	    	    },
	            yAxis: {
	            	min: 0,
	            	max: 200,
	            	tickInterval: 100,
	                title: {
	                    text: ''
	                }
	            },
	    	    xAxis: {
	    	        type: 'datetime',
	    	        dateTimeLabelFormats: {
	    	        month: '%b %y'
	    	        }
	    	        
	    	            },
	    	    labels: {
	    	        items: [{
	    	    
	    	            style: {
	    	                left: '50px',
	    	                top: '18px',
	    	                color: (Highcharts.theme && Highcharts.theme.textColor) || 'black'
	    	            }
	    	        }]
	    	    },
	    	    series: [{
	    	        type: 'column',
	    	        name: 'Gross Multiple',
	    	        data:getHighchartDate($scope.dashboardParams.dashboardChartDto.grossMultipleHistory),
	    	        color : '#33414E'
	    	    }, {
	    	        type: 'column',
	    	        name: 'Total Invested Capital',
	    	        data:getHighchartDate($scope.dashboardParams.dashboardChartDto.totalInvestedCapitalHistory) ,
	    	        color:	'#66CCCC'
	    	            
	    	    },  {
	    	        type: 'spline',
	    	        name: 'Total Value',
	    	        data: 
	    	        	getHighchartDate($scope.dashboardParams.dashboardChartDto.totalValueHistory)
	    	        	,
	    	            color:Highcharts.getOptions().colors[3],
	    	        marker: {
	    	            lineWidth: 2,
	    	            lineColor: Highcharts.getOptions().colors[3]
	    	        }
	    	    
	    	    }]
	    	});
	    	
	    	//highchart Net Multiple Chart
	    	Highcharts.chart('netMultipleChart', {

	    	    chart: {
	    	    	height: 240,
	    	        type: 'column'
	    	    },

	    	    title: {
	    	        text: ''
	    	    },

	    	    xAxis: {
	    	        categories: funds,
	    	        min:0,
	    	    },

	    	    yAxis: {
	    	        allowDecimals: false,
	    	        min: 0,
	    	        
	    	        title: {
	    	            text: ''
	    	        }
	    	    },

	    	    plotOptions: {
	    	        column: {
	    	            stacking: 'normal'
	    	        }
	    	    },

	    	    series: [{
	    	        name: 'Paid-In',
	    	        data: getHighchartFund($scope.dashboardParams.dashboardChartDto.paidInHistory)[1],
	    	        stack: 'one',
	    	        color : '#33414E'
	    	    } , {
	    	        name: 'Residual Value',
	    	        data: getHighchartFund($scope.dashboardParams.dashboardChartDto.residualValueHistory)[1],
	    	        stack: 'two'
	    	    }, {
	    	        name: 'Distributed',
	    	        data: getHighchartFund($scope.dashboardParams.dashboardChartDto.distributedHistory)[1],
	    	        stack: 'two',
	    	        color:	'#66CCCC'
	    	    },  {
	    	        type: 'spline',
	    	        name: 'TVPI',
	    	        data: 
	    	        	getHighchartFund($scope.dashboardParams.dashboardChartDto.tvpiHistory)[1]
	    	        	,
	    	            color:Highcharts.getOptions().colors[3],
	    	        marker: {
	    	            lineWidth: 2,
	    	            lineColor: Highcharts.getOptions().colors[3]
	    	        }
	    	    
	    	    }
	    	    ]
	    	}, function(chart) { // on complete
	    		  function noop(){};
	    		    chart.renderer.button('<', chart.plotLeft +410, chart.plotHeight + chart.plotTop+80, noop).addClass('left').add();


	    		    chart.renderer.button('>', chart.plotLeft + chart.plotWidth -20, chart.plotHeight + chart.plotTop+80, noop).addClass('right').add();

	    		    $('.left').click(function() {
	    		      chart.xAxis[0].setExtremes(0,Math.trunc(funds.length/2) -1);
	    		    });
	    		    $('.right').click(function() {
	    		      chart.xAxis[0].setExtremes(Math.trunc(funds.length/2),funds.length-1);
	    		    })
	    		  });
	    	
	    	
	    	});
	
	});
	
	
});