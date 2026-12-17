function show() {
	//alert('show');
	PF('passN').show();
	var input = document.getElementById("inptPassword");
	var text = document.getElementById("text");
	 input.addEventListener("keyup", function(event) {

  	   if (event.getModifierState("CapsLock")) {
  	       //alert('caps');
  		   text.style.display = "block";
  	     } else {
  	       //alert('no caps')
  	    	 text.style.display = "none"
  	     }
  	   });

}



var text = document.getElementById("text");
var textu = document.getElementById("text1");
var textold = document.getElementById("textold");
var input = document.getElementById("inptPassword");
var input1 = document.getElementById("inptPassword1");
var inputold = document.getElementById("inptPasswordOld");



inputold.addEventListener("keyup", function(event) {

	   if (event.getModifierState("CapsLock")) {
	       //alert('caps');
		   textold.style.display = "block";
	     } else {
	       //alert('no caps')
	    	 textold.style.display = "none"
	     }
	   });

input.addEventListener("keyup", function(event) {

	   if (event.getModifierState("CapsLock")) {
	       //alert('caps');
		   text.style.display = "block";
	     } else {
	       //alert('no caps')
	    	 text.style.display = "none"
	     }
	   });
	   
input1.addEventListener("keyup", function(event) {

	   if (event.getModifierState("CapsLock")) {
	       //alert('caps');
		   text.style.display = "block";
	     } else {
	       //alert('no caps')
	    	 text.style.display = "none"
	     }
	   });
	   
	   function myFunction() {
		   alert('show');
		   //var x1 = document.getElementById("inptPassword1");
		   var x = document.getElementById("inptPassword");
		   if (x.type === "password") {
		     //alert('pass');
			   x.type = "text";
		   } else {
		     x.type = "password";
		   }
		   
		   
		 } 
	   
	   function myFunction1() {
		   //alert('show');
		   var x1 = document.getElementById("inptPassword1");
		   //var x = document.getElementById("inptPassword");
		   if (x1.type === "password") {
		     //alert('pass');
			   x1.type = "text";
		   } else {
			   //alert('text');
			   x1.type = "password";
		   }
		   
		   
		 } 
		 
		 function myFunction2() {
			   //alert('show');
			   var x1 = document.getElementById("inptPasswordOld");
			   //var x = document.getElementById("inptPassword");
			   if (x1.type === "password") {
			     //alert('pass');
				   x1.type = "text";
			   } else {
			     x1.type = "password";
			   }
			   
			   
			 }
