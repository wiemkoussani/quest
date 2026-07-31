app.controller('investorPortalDashboardController',function($scope,$timeout,ROOT){
	$timeout(function(){		
		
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
                    markers: [                                         
                              {latLng: [30.04, 31.23], name: 'Egypt - 2'},
                              {latLng: [48.85, 2.35], name: 'France - 4'},                                            
                              {latLng: [36.78, 10.18], name: 'Tunisia - 8'},                                                                                                      
                              {latLng: [33.58, -7.61], name: 'Morocco - 3'},
                              {latLng: [36.66, 3.28], name: 'Algeria - 5'},
                              {latLng: [-1.14, 36.99], name: 'Kenya - 3'}]
		    });    
		    
	});
});