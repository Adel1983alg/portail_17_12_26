
var stompClient = null;
var username = null;
var us = null;
var imgUrl = null;
var org = null;
var enabledSettings = [];
var cooki;
var chat=null;

 $(document).ready(function () {
	//alert('doc');
	var a=  document.getElementById('link-home');
      //alert('a: '+a.href);
         var origin1=window.location.origin;
          var ctx1 = window.location.pathname.substring(0, window.location.pathname.indexOf("/",2));         

          a.setAttribute('href', origin1+ctx1+'/Welcome.ba');
          // a.removeAttribute("onclick");
	      a.onclick = null;
	      try { 
	    	 
	   chat=document.getElementById('chatID').value; 	 
	    	               //connectP();
	    	  if(chat === 'o'){
	    	     connect();
	    	  }
	    	  
	    	  
	    	
	        } catch (error) {
	            console.log("ERROR: " + error.toString());
	        }
	   }); 


    function connect() {
       // alert('connect: '+Math.floor(millis / 1000));
    	us=document.getElementById('us99').value;
        org=document.getElementById('orgID').value;
       //cooki=getJSessionId();
       //alert('cookie: '+cooki);
          
           //var socket = new SockJS('http://localhost:8080/portailBA/chat');
          
          //alert('window: '+window.location.origin+"${request.contextPath}/chat");
          
          var origin=window.location.origin;
          var ctx = window.location.pathname.substring(0, window.location.pathname.indexOf("/",2));
          //alert('ctx : '+origin+ctx+'/chat' );
          
          //window: http://localhost:8080${request.contextPath}/chat
           // var socket = new SockJS(window.location.origin +'${request.contextPath}/chat');
           
           var socket = new SockJS(origin+ctx+'/chat');
           stompClient = Stomp.over(socket);
   //alert('connect stomp: '+stompClient);
           stompClient.connect({sender: us, org: org}, onConnected, onError);
       
           stompClient.onclose = function (event) {
        	    log('Client connection closed: ' + event.code);
        	};
     
       
   }


   function onConnected(response) {
       // Subscribe to the Public Topic
    //    console.log(response);
  //alert('on connect');
  
  document.getElementById('idCon').disabled = true;
  document.getElementById('idDisco').disabled = false;
  
       /* stompClient.subscribe('/topic/public', onMessageReceived); */
       
       stompClient.subscribe('/users/'+us+'/queue/public', onMessageReceived);
       
       stompClient.subscribe("/users/queue/errors", function(message) {
           alert("Error Tchat " + message.body);
       });
       
       // Tell your username to the server
        stompClient.send("/app/addUser",
           {},
           JSON.stringify({sender: us, type: 'JOIN', org: org})
       ) 
       
       /* stompClient.send("/app/addUserPrivate4",
           {},
           JSON.stringify({sender: us, type: 'JOIN', org: org})
       ) */
   
       
       updateUsers(us,org);
       
       // setConnected(true);  revoir la fonction setconnected
       
       
     
   }    /*   end on connected  */


   
   function updateUsers(us,org) {

       // console.log('List of users : ' + userList);               
var ctx = window.location.pathname.substring(0, window.location.pathname.indexOf("/",2));
     
     //var url = '#{request.contextPath}/connected';
     
var url = ctx+'/connected';
       $.ajax({

           type: 'GET',

           url: url,

           // data: data, 

           dataType: 'json', // ** ensure you add this line **

           success: function(userList) {

               if (userList.length == 0) {
                    console.log('No connected users on Chat');
                   //alert('0');

               }

               else {

                   //alert('users');
                   
                   

                   $.each(userList, function(k, v) {
                	   console.log(k +" "+v);
                       //now you can access properties using dot notation
                           createListUsers(k,v)
                   }); 

                   

               }

           },

           error: function(XMLHttpRequest, textStatus, errorThrown) {
//console.log('erreur creation liste users connected');
               //alert("error create list tchat occurred");
               console.error('Error fetching connected users:', textStatus, errorThrown);

           }

       });

   }
   
   
   function createListUsers(k,v){
	   //alert('create list');
	   var existNode=document.getElementById(k);
	       if(existNode){
	    	  //alert('existe k: '+k);
	    	 var x = document.getElementById(k);
	      var aid=k+"a";
	      var iid=k+"i";
	   var cid=k+"c";
	      //document.getElementById(aid)
	      var c = document.getElementById(aid).childNodes.length;
	    	     
	      document.getElementById(iid).classList.remove('text-danger1');
	      document.getElementById(iid).classList.add('text-success1');
	     
	      //var xc = document.getElementById(aid).lastChild.nodeName;
	      var xc = document.getElementById(aid).childNodes[1].nodeValue;
	            	 
   	     //document.getElementById(aid).lastChild.text='Offline';
   	  document.getElementById(aid).childNodes[1].nodeValue='Online';
       	  //document.getElementById(aid).text='Offline';
       	  //alert('new: '+document.getElementById(aid).text);
   	      //document.getElementById(aid).innerHTML='Offline'; 
   	 document.getElementById(aid).title='Online';
   	document.getElementById(cid).disabled=false;
   	 
	       }else{
	    	   
	    	   //alert('non');
	    	   
	    	  var li=document.createElement('li');
 	       var di=document.createElement('div');
 	             di.classList.add('pull-left', 'image');
 	       var imgLi = document.createElement('img');
                 imgLi.src = 'resources/images/banq/'+v+'_S.png ';
                 imgLi.classList.add('img-circle');
                 di.appendChild(imgLi);
       li.append(di);
           var di1=document.createElement('div');
                  di1.classList.add('pull-left','info');
                  di1.id=k;
              var p=document.createElement('p');
                  p.id=k+"p";
              var senderText = document.createTextNode(k);
                  p.appendChild(senderText);
                  di1.appendChild(p);
              var a=document.createElement('a');
                  a.setAttribute('href', '#');
                  a.id=k+"a";
              var i=document.createElement('i');
                  i.id=k+"i";
                  i.classList.add('fa','fa-circle','text-success1');
                  a.appendChild(i);
               a.title = " Online"; 
            var link = document.createTextNode("Online");
         
         // Append the text node to anchor element.
         a.appendChild(link);
         a.style.color = 'white';
         
         var inp = document.createElement("INPUT");
             inp.setAttribute("type", "checkbox");
             inp.id=k+"c";
             //inp.name="s";
                a.appendChild(inp);
                  di1.appendChild(a);
           li.append(di1);    
                  
        document.getElementById('ulContacts').appendChild(li);       
    // var c = document.getElementById(message.sender+'a').childNodes;

	       }
	   
	   
   }
   
   function onError(error) {
       document.getElementById('errorMessage').innerHTML = 'Chat disconnected. Please refresh this page to try again!';
       document.getElementById('errorMessage').style.color = 'white';
      
   } 



   function onMessageReceived(payload) {
	    //alert('receive');
	    var message = JSON.parse(payload.body);
	//alert('receive payloq: '+message.type+ ' ---- org : '+org+ ' org message: '+message.org);
	    var messageElement = document.createElement('div');
if(message.type === 'EVENT'){
	//alert('event');
	today = new Date();
	//alert('to day: '+today.toISOString().split('T')[0]);

	var notif=$('#snot').text();
//  alert('notif: '+notif);
  notif++;
  //alert('new notif: '+notif)
  $('#snot').text(notif);

  document.getElementById('snot').classList.add('heart');
  var hnotif=$('#hnotif').text();
  hnotif++;
  $('#hnotif').text(hnotif);
  
  $('#spanHeader').text(hnotif);
	        
	        
	        var avatarElement2 = document.createElement('div');
	            avatarElement2.className = "direct-chat-info clearfix";
	            
	            var span1=document.createElement('span');   
	            var span2=document.createElement('span');
	            if(document.getElementById('orgID').value === message.org){
	          //      alert('meme org');
	                messageElement.classList.add('direct-chat-msg');  
	                span1.classList.add('direct-chat-name', 'pull-left','bg-down'); 
	                span2.classList.add('direct-chat-timestamp','pull-right');
	                
	            }else{
	            //    alert('not org');
	                messageElement.classList.add('direct-chat-msg','right'); 
	                span1.classList.add('direct-chat-name','pull-right','bg-down'); 
	                span2.classList.add('direct-chat-timestamp','pull-left');
	            }
	                        
	            var messageText1 = document.createTextNode(message.sender);   
	            span1.appendChild(messageText1);  
		        var messageText2 = document.createTextNode(message.time);          
		        span2.appendChild(messageText2);
		        
		        avatarElement2.appendChild(span1);  
		        avatarElement2.appendChild(span2);
	            
		        messageElement.appendChild(avatarElement2);
	            
	        var img2 = document.createElement('img');
	            img2.src = 'resources/images/banq/'+message.org+'_S.png ';
	           img2.classList.add('direct-chat-img');
	           
	        // avatarElement2.appendChild(img2);
	           messageElement.appendChild(img2);
	           
	           var buttonEvent;
	           var avatarElement3 = document.createElement('div');
	               avatarElement3.classList.add('direct-chat-text');
	           
	               if(today.toISOString().split('T')[0] === message.time){
	            	  //alert('same date');
	            	   //message.content= message.content+ <button type="button" class="btn btn-warning btn-xs" onclick="events()">Event</button>;
	            	   buttonEvent= '<button type="button" class="btn btn-success btn-xs" onclick="events()">Join Event</button>';
	            	   //avatarElement3.appendChild();
	            	   message.content=buttonEvent+'    '+message.content;
	            	   avatarElement3.innerHTML=message.content;
	              }else{
	               var messageText3 = document.createTextNode(message.content);
	               avatarElement3.appendChild(messageText3);
	               
	               }
	               
	               // now avatarElement2.appendChild(avatarElement3);
	               messageElement.appendChild(avatarElement3);
	               
	               // now 1 document.getElementById('chatM').appendChild(avatarElement2);
	               document.getElementById('chatM').appendChild(messageElement);

}
else if(message.type === 'JOIN') {
	        
	             
	             //$("#Mnotif").append('<li>you are connected</li>');

	             var notif=$('#snot').text();
	  //           alert('notif: '+notif);
	             notif++;
	    //         alert('new notif: '+notif)
	             $('#snot').text(notif);

	             document.getElementById('snot').classList.add('heart');
	             var hnotif=$('#hnotif').text();
	             hnotif++;
	             
	             //$('#hnotif').text(hnotif+' messages');
	             $('#hnotif').text(hnotif);
	             
	             $('#spanHeader').text(hnotif);
	             
	             
	             var avatarElement1 = document.createElement('div');
	                 avatarElement1.classList.add('event-message');
	             var img = document.createElement('img');
	                 img.src = 'resources/images/banq/'+message.org+'_S.png ';
	                 img.style.padding='10px';
	                 avatarElement1.appendChild(img);
	             message.content = message.sender + '  joined! at : '+message.time;        
	                          
	             var textElement = document.createElement('p');
	                 
	                 textElement.classList.add('label','label-success');
	     	    var messageText = document.createTextNode(message.content);
	     	        textElement.appendChild(messageText);
	     	       avatarElement1.appendChild(textElement);
	     	      
	     	      document.getElementById('chatM').appendChild(avatarElement1);
	     	       
	     	       /*********              create list chat contact          ************/
	     	       
	     	      var existNode=document.getElementById(message.sender);
	     	       if(existNode){
	     	    	  //alert('existe');
	     	    	 var x = document.getElementById(message.sender);
	       	      var aid=message.sender+"a";
	       	      var iid=message.sender+"i";
	       	   var cid=message.sender+"c";
	       	      //document.getElementById(aid)
	       	      var c = document.getElementById(aid).childNodes.length;
	       	    	     
	       	      document.getElementById(iid).classList.remove('text-danger1');
	       	      document.getElementById(iid).classList.add('text-success1');
	       	     
	       	      //var xc = document.getElementById(aid).lastChild.nodeName;
	       	      var xc = document.getElementById(aid).childNodes[1].nodeValue;
	       	            	 
	           	     //document.getElementById(aid).lastChild.text='Offline';
	           	  document.getElementById(aid).childNodes[1].nodeValue='Online';
	   	        	  //document.getElementById(aid).text='Offline';
	   	        	  //alert('new: '+document.getElementById(aid).text);
	   	    	      //document.getElementById(aid).innerHTML='Offline'; 
	   	    	 document.getElementById(aid).title='Online';
	   	    	document.getElementById(cid).disabled=false;
	   	    	 
	     	       }else{
	     	    	   
	     	    	   //alert('non');
	     	    	   
	     	    	  var li=document.createElement('li');
		     	       var di=document.createElement('div');
		     	             di.classList.add('pull-left', 'image');
		     	       var imgLi = document.createElement('img');
			                 imgLi.src = 'resources/images/banq/'+message.org+'_S.png ';
			                 imgLi.classList.add('img-circle');
			                 di.appendChild(imgLi);
			       li.append(di);
			           var di1=document.createElement('div');
	   	                   di1.classList.add('pull-left','info');
	   	                   di1.id=message.sender;
	   	               var p=document.createElement('p');
	   	                   p.id=message.sender+"p";
	   	               var senderText = document.createTextNode(message.sender);
	   	                   p.appendChild(senderText);
	   	                   di1.appendChild(p);
	   	               var a=document.createElement('a');
	   	                   a.setAttribute('href', '#');
	   	                   a.id=message.sender+"a";
	   	               var i=document.createElement('i');
	   	                   i.id=message.sender+"i";
	   	                   i.classList.add('fa','fa-circle','text-success1');
	   	                   a.appendChild(i);
	   	                a.title = " Online"; 
	   	             var link = document.createTextNode("Online");
	                 
	                 // Append the text node to anchor element.
	                 a.appendChild(link);
	                 a.style.color = 'white';
	                 
	                 var inp = document.createElement("INPUT");
	                     inp.setAttribute("type", "checkbox");
	                     inp.id=message.sender+"c";
	                     //inp.name="s";
	   	                 a.appendChild(inp);
	   	                   di1.appendChild(a);
	   	            li.append(di1);    
	   	                   
	   	         document.getElementById('ulContacts').appendChild(li);       
	   	     // var c = document.getElementById(message.sender+'a').childNodes;

	     	       }
	     	       
	     	          	   
	     	       
	             
	    } else if (message.type === 'LEAVE') {
	    	var notif=$('#snot').text();
          //  alert('notif: '+notif);
            notif++;
            //alert('new notif: '+notif)
            $('#snot').text(notif);

            document.getElementById('snot').classList.add('heart');
            var hnotif=$('#hnotif').text();
            hnotif++;
            $('#hnotif').text(hnotif);
            
            $('#spanHeader').text(hnotif);
            var avatarElement1 = document.createElement('div');
                avatarElement1.classList.add('event-message');
            var img = document.createElement('img');
                img.src = 'resources/images/banq/'+message.org+'_S.png ';
                img.style.padding='10px';
                avatarElement1.appendChild(img);
            message.content = message.sender + '   left! at: '+message.time;        
                         
            var textElement = document.createElement('p');
            textElement.classList.add('label','label-danger');
    	    var messageText = document.createTextNode(message.content);
    	        textElement.appendChild(messageText);
    	       avatarElement1.appendChild(textElement);
    	       
    	      document.getElementById('chatM').appendChild(avatarElement1);
    	      
    	      /*  change chat list  leave*/
    	      
    	      var x = document.getElementById(message.sender);
    	      var aid=message.sender+"a";
    	      var iid=message.sender+"i";
    	      var cid=message.sender+"c";
    	      //document.getElementById(aid)
    	      var c = document.getElementById(aid).childNodes.length;
    	    	     
    	      document.getElementById(iid).classList.remove('text-success1');
    	      document.getElementById(iid).classList.add('text-danger1');
    	     
    	      //var xc = document.getElementById(aid).lastChild.nodeName;
    	      var xc = document.getElementById(aid).childNodes[1].nodeValue;
    	            	 
        	     //document.getElementById(aid).lastChild.text='Offline';
        	  document.getElementById(aid).childNodes[1].nodeValue='Offline';
	        	  //document.getElementById(aid).text='Offline';
	        	  //alert('new: '+document.getElementById(aid).text);
	    	      //document.getElementById(aid).innerHTML='Offline'; 
	    	 document.getElementById(aid).title='Offline';
	    	 document.getElementById(cid).checked=false;//	 $(cid).prop('checked',false);  	 $(cid).trigger('change');
	    	 
	    	 document.getElementById(cid).disabled=true;
    	      
	    } else {
	    	
//alert('chat');	    	
var notif=$('#snot').text();
//  alert('notif: '+notif);
  notif++;
  //alert('new notif: '+notif)
  $('#snot').text(notif);

  document.getElementById('snot').classList.add('heart');
  var hnotif=$('#hnotif').text();
  hnotif++;
  $('#hnotif').text(hnotif);
  
  $('#spanHeader').text(hnotif);
	        
	        
	        var avatarElement2 = document.createElement('div');
	            avatarElement2.className = "direct-chat-info clearfix";
	            
	            var span1=document.createElement('span');   
	            var span2=document.createElement('span');
	            if(document.getElementById('orgID').value === message.org){
	          //      alert('meme org');
	                messageElement.classList.add('direct-chat-msg');  
	                span1.classList.add('direct-chat-name', 'pull-left','bg-down'); 
	                span2.classList.add('direct-chat-timestamp','pull-right');
	                
	            }else{
	            //    alert('not org');
	                messageElement.classList.add('direct-chat-msg','right'); 
	                span1.classList.add('direct-chat-name','pull-right','bg-down'); 
	                span2.classList.add('direct-chat-timestamp','pull-left');
	            }
	                        
	            var messageText1 = document.createTextNode(message.sender);   
	            span1.appendChild(messageText1);  
		        var messageText2 = document.createTextNode(message.time);          
		        span2.appendChild(messageText2);
		        
		        avatarElement2.appendChild(span1);  
		        avatarElement2.appendChild(span2);
	            
		        messageElement.appendChild(avatarElement2);
	            
	        var img2 = document.createElement('img');
	            img2.src = 'resources/images/banq/'+message.org+'_S.png ';
	           img2.classList.add('direct-chat-img');
	           
	        // avatarElement2.appendChild(img2);
	           messageElement.appendChild(img2);
	           
	           var avatarElement3 = document.createElement('div');
	               avatarElement3.classList.add('direct-chat-text');
	           var messageText3 = document.createTextNode(message.content);
	               avatarElement3.appendChild(messageText3);
	               
	               // now avatarElement2.appendChild(avatarElement3);
	               messageElement.appendChild(avatarElement3);
	               
	               // now 1 document.getElementById('chatM').appendChild(avatarElement2);
	               document.getElementById('chatM').appendChild(messageElement);
	        
	    }  // end chat message

	   
	   
	//document.getElementById('Mnotif').scrollTop = document.getElementById('Mnotif').scrollHeight;
	   
} // end en Message Received

function sendMessage() {
   // alert('send');  
    var messageContent = document.getElementById('message').value.trim();
  var  enabledSettings =[] ;
  enabledSettings=priv();
  // alert('ms : '+messageContent+' org: '+org);
// alert('stomp: '+stompClient);
    if(messageContent && stompClient) {
        var chatMessage = {
            sender: us,
            content: document.getElementById('message').value,
            type: 'CHAT',
            org: org,
            liUser:enabledSettings
        };
//alert('before send '+enabledSettings.length);
        if(enabledSettings.length == 0){
        	/*stompClient.send("/app/sendMessage", {}, JSON.stringify(chatMessage)); remove 5/12/21 */
        }else{
        	stompClient.send("/app/sendMessageI2", {}, JSON.stringify(chatMessage));
        }
        
        
        document.getElementById('message').value = '';
    }
    event.preventDefault();
}
   


function priv(){
	//var checkboxes = document.querySelectorAll("input[type=checkbox][name=s]");
	 var checkboxes = document.querySelectorAll("a > input");
		
		//alert('j: '+checkboxes);
		//alert('len: '+enabledSettings.length);
	var	enabledSettings1 = [];
		//alert('len: '+enabledSettings.length);
		
		/*
		For IE11 support, replace arrow functions with normal functions and
		use a polyfill for Array.forEach:
		https://vanillajstoolkit.com/polyfills/arrayforeach/
		*/

		// Use Array.forEach to add an event listener to each checkbox.
		var j=0;
		for (i = 0; i < checkboxes.length; i++) {
		  //alert('x: '+checkboxes[i].id);
		  var c1=checkboxes[i].id;
		  //alert('c1: '+c1);
		  
		  var c2=document.getElementById(c1);
		  //alert('c2: '+c2);
		  if(c2.checked){
			  //alert('checked j: '+j);
			  var sl= c1.slice(0, -1);
			  enabledSettings1[j]=sl;
			  j++;
		  }else{
			  //alert('not cheeckrde');
		  }
		  
			//x[i].style.border = "10px solid red";
		}


		//alert('len: '+enabledSettings1.length);
		//alert('first: '+enabledSettings1[0]);

        return enabledSettings1;

} 




function closeConnection () {
	//alert('disc');
	
	if (stompClient != null) {
		stompClient.disconnect();
		stompClient = null;
		document.getElementById('idDisco').disabled = true;
		document.getElementById('idCon').disabled = false; 
		
		var Iam=document.getElementById('us99').value;
        org=document.getElementById('orgID').value;
		var xIam = document.getElementById('us99').value;//document.getElementById(message.sender);
    	     
    	      var aid=xIam+"a";
    	     //alert('x iam: '+xIam+'  aid: '+aid);
    	      var iid=xIam+"i";
    	      var cid=xIam+"c";
    	      //document.getElementById(aid)
    	      var c = document.getElementById(aid).childNodes.length;
    	    	     
    	      document.getElementById(iid).classList.remove('text-success1');
    	      document.getElementById(iid).classList.add('text-danger1');
    	     
    	      //var xc = document.getElementById(aid).lastChild.nodeName;
    	      var xc = document.getElementById(aid).childNodes[1].nodeValue;
    	            	 
        	     //document.getElementById(aid).lastChild.text='Offline';
        	  document.getElementById(aid).childNodes[1].nodeValue='Offline';
	        	  //document.getElementById(aid).text='Offline';
	        	  //alert('new: '+document.getElementById(aid).text);
	    	      //document.getElementById(aid).innerHTML='Offline'; 
	    	 document.getElementById(aid).title='Offline';
	    	 document.getElementById(cid).checked=false;//	 $(cid).prop('checked',false);  	 $(cid).trigger('change');
	    	 
	    	 document.getElementById(cid).disabled=true;
		
	   }
}


function getJSessionId(){
    var jsId = document.cookie.match('/JSESSIONID=[^;]+/');
    if(jsId != null) {
        if (jsId instanceof Array)
            jsId = jsId[0].substring(11);
        else
            jsId = jsId.substring(11);
    }
    return jsId;
}



/*   private connection  
 */

 
 function connectP() {
     // alert('connect: '+Math.floor(millis / 1000));
  	us=document.getElementById('us99').value;
      org=document.getElementById('orgID').value;
     //alert('conn p');
         //var socket = new SockJS('http://localhost:8080/portailBA/chat');
   //     alert('window: '+window.location.origin+"${request.contextPath}/chat");
         var socket = new SockJS(window.location.origin +'${request.contextPath}/chat');
         stompClient = Stomp.over(socket);
 //alert('connect stomp: '+stompClient);
         stompClient.connect({sender: us, org: org}, onConnectedP, onErrorP);
     
         
        
   
     
 }


 function onConnectedP(response) {
     // Subscribe to the Public Topic
  //    console.log(response);
alert('on connect P');
     stompClient.subscribe('/users/'+us+'/queue/public', onMessageReceivedP);

     stompClient.subscribe("/queue/errors", function(message) {
         alert("Error " + message.body);
     });
     // Tell your username to the server
     stompClient.send("/app/addUserPrivate4",
         {},
         JSON.stringify({sender: us, type: 'JOIN', org: org})
     )
 
     
     
     
   
 }


 function onErrorP(error) {
     document.getElementById('errorMessage').innerHTML = 'Chat disconnected. Please refresh this page to try again!';
     document.getElementById('errorMessage').style.color = 'red';
    
 }


 function onMessageReceivedP(payload) {
	    alert('receive');
	    var message = JSON.parse(payload.body);
	//alert('receive payloq: '+message.type+ ' ---- org : '+org+ ' org message: '+message.org);
	    var messageElement = document.createElement('div');

	    if(message.type === 'JOIN') {
	        
	             
	             //$("#Mnotif").append('<li>you are connected</li>');

	             var notif=$('#snot').text();
	  //           alert('notif: '+notif);
	             notif++;
	    //         alert('new notif: '+notif)
	             $('#snot').text(notif);

	             document.getElementById('snot').classList.add('heart');
	             var hnotif=$('#hnotif').text();
	             hnotif++;
	             $('#hnotif').text(hnotif+' messages');
	             //$('#hnotif').text(hnotif);
	             
	             $('#spanHeader').text(hnotif);
	             var avatarElement1 = document.createElement('div');
	                 avatarElement1.classList.add('event-message');
	             var img = document.createElement('img');
	                 img.src = 'resources/images/banq/'+message.org+'_S.png ';
	                 
	                 avatarElement1.appendChild(img);
	             message.content = message.sender + ' joined!';        
	                          
	             var textElement = document.createElement('p');
	     	    var messageText = document.createTextNode(message.content);
	     	        textElement.appendChild(messageText);
	     	       avatarElement1.appendChild(textElement);
	     	      
	     	      document.getElementById('chatM').appendChild(avatarElement1);
	     	       
	     	       /*   create list chat contact */
	     	      var existNode=document.getElementById(message.sender);
	     	       if(existNode){
	     	    	  alert('existe');
	     	    	 var x = document.getElementById(message.sender);
	       	      var aid=message.sender+"a";
	       	      var iid=message.sender+"i";
	       	      //document.getElementById(aid)
	       	      var c = document.getElementById(aid).childNodes.length;
	       	    	     
	       	      document.getElementById(iid).classList.remove('text-danger1');
	       	      document.getElementById(iid).classList.add('text-success1');
	       	     
	       	      //var xc = document.getElementById(aid).lastChild.nodeName;
	       	      var xc = document.getElementById(aid).childNodes[1].nodeValue;
	       	            	 
	           	     //document.getElementById(aid).lastChild.text='Offline';
	           	  document.getElementById(aid).childNodes[1].nodeValue='Online';
	   	        	  //document.getElementById(aid).text='Offline';
	   	        	  //alert('new: '+document.getElementById(aid).text);
	   	    	      //document.getElementById(aid).innerHTML='Offline'; 
	   	    	 document.getElementById(aid).title='Online';
	     	    	  
	     	       }else{
	     	    	   alert('non');
	     	    	   
	     	    	  var li=document.createElement('li');
		     	       var di=document.createElement('div');
		     	             di.classList.add('pull-left', 'image');
		     	       var imgLi = document.createElement('img');
			                 imgLi.src = 'resources/images/banq/'+message.org+'_S.png ';
			                 imgLi.classList.add('img-circle');
			                 di.appendChild(imgLi);
			       li.append(di);
			           var di1=document.createElement('div');
	   	                   di1.classList.add('pull-left','info');
	   	                   di1.id=message.sender;
	   	               var p=document.createElement('p');
	   	               var senderText = document.createTextNode(message.sender);
	   	                   p.appendChild(senderText);
	   	                   di1.appendChild(p);
	   	               var a=document.createElement('a');
	   	                   a.setAttribute('href', '#');
	   	                   a.id=message.sender+"a";
	   	               var i=document.createElement('i');
	   	                   i.id=message.sender+"i";
	   	                   i.classList.add('fa','fa-circle','text-success1');
	   	                   a.appendChild(i);
	   	                a.title = " Online"; 
	   	             var link = document.createTextNode("Online");
	                 
	                 // Append the text node to anchor element.
	                 a.appendChild(link);
	                 a.style.color = 'white';
	   	                
	   	                   di1.appendChild(a);
	   	            li.append(di1);    
	   	                   
	   	         document.getElementById('ulContacts').appendChild(li);       
	   	     // var c = document.getElementById(message.sender+'a').childNodes;

	     	       }
	     	       
	     	          	   
	     	       
	             
	    } else if (message.type === 'LEAVE') {
	    	var notif=$('#snot').text();
        //  alert('notif: '+notif);
          notif++;
          //alert('new notif: '+notif)
          $('#snot').text(notif);

          document.getElementById('snot').classList.add('heart');
          var hnotif=$('#hnotif').text();
          hnotif++;
          $('#hnotif').text('you have : '+hnotif);
          $('#hnotif').text(hnotif);
          
          $('#spanHeader').text(hnotif);
          var avatarElement1 = document.createElement('div');
              avatarElement1.classList.add('event-message');
          var img = document.createElement('img');
              img.src = 'resources/images/banq/'+message.org+'_S.png ';
              
              avatarElement1.appendChild(img);
          message.content = message.sender + ' left!';        
                       
          var textElement = document.createElement('p');
  	    var messageText = document.createTextNode(message.content);
  	        textElement.appendChild(messageText);
  	       avatarElement1.appendChild(textElement);
  	       
  	      document.getElementById('chatM').appendChild(avatarElement1);
  	      
  	      /*  change chat list  leave*/
  	      
  	      var x = document.getElementById(message.sender);
  	      var aid=message.sender+"a";
  	      var iid=message.sender+"i";
  	      //document.getElementById(aid)
  	      var c = document.getElementById(aid).childNodes.length;
  	    	     
  	      document.getElementById(iid).classList.remove('text-success1');
  	      document.getElementById(iid).classList.add('text-danger1');
  	     
  	      //var xc = document.getElementById(aid).lastChild.nodeName;
  	      var xc = document.getElementById(aid).childNodes[1].nodeValue;
  	            	 
      	     //document.getElementById(aid).lastChild.text='Offline';
      	  document.getElementById(aid).childNodes[1].nodeValue='Offline';
	        	  //document.getElementById(aid).text='Offline';
	        	  //alert('new: '+document.getElementById(aid).text);
	    	      //document.getElementById(aid).innerHTML='Offline'; 
	    	 document.getElementById(aid).title='Offline';
  	      
	    } else {
	    	
	    	
	        var avatarElement2 = document.createElement('div');
	            avatarElement2.className = "direct-chat-info clearfix";
	            
	            var span1=document.createElement('span');   
	            var span2=document.createElement('span');
	            if(document.getElementById('orgID').value === message.org){
	          //      alert('meme org');
	                messageElement.classList.add('direct-chat-msg');  
	                span1.classList.add('direct-chat-name', 'float-left','bg-down'); 
	                span2.classList.add('direct-chat-timestamp','float-right');
	                
	            }else{
	            //    alert('not org');
	                messageElement.classList.add('direct-chat-msg','right'); 
	                span1.classList.add('direct-chat-name','float-right','bg-down'); 
	                span2.classList.add('direct-chat-timestamp','float-left');
	            }
	                        
	            var messageText1 = document.createTextNode(message.sender);   
	            span1.appendChild(messageText1);  
		        var messageText2 = document.createTextNode('12:00');          
		        span2.appendChild(messageText2);
		        
		        avatarElement2.appendChild(span1);  
		        avatarElement2.appendChild(span2);
	            
		        messageElement.appendChild(avatarElement2);
	            
	        var img2 = document.createElement('img');
	            img2.src = 'resources/images/banq/'+message.org+'_S.png ';
	           img2.classList.add('direct-chat-img');
	           
	        // avatarElement2.appendChild(img2);
	           messageElement.appendChild(img2);
	           
	           var avatarElement3 = document.createElement('div');
	               avatarElement3.classList.add('direct-chat-text');
	           var messageText3 = document.createTextNode(message.content);
	               avatarElement3.appendChild(messageText3);
	               
	               // now avatarElement2.appendChild(avatarElement3);
	               messageElement.appendChild(avatarElement3);
	               
	               // now 1 document.getElementById('chatM').appendChild(avatarElement2);
	               document.getElementById('chatM').appendChild(messageElement);
	        
	    }  // end chat message

	   
	   
	//document.getElementById('Mnotif').scrollTop = document.getElementById('Mnotif').scrollHeight;
	   
} // end en Message Received

function sendMessageP() {
 // alert('send');
  var messageContent = document.getElementById('message').value.trim();
   
//alert('ms : '+messageContent+' org: '+org);
//alert('stomp: '+stompClient);
  if(messageContent && stompClient) {
      var chatMessage = {
          sender: us,
          content: document.getElementById('message').value,
          type: 'CHAT',
          org: org
      };
//alert('before send');
      stompClient.send("/app/sendMessagePrivate2", {}, JSON.stringify(chatMessage));
      document.getElementById('message').value = '';
  }
  //event.preventDefault();
}


function setConnected(connected) {
    document.getElementById('connect').disabled = connected;
    document.getElementById('disconnect').disabled = !connected;
    document.getElementById('conversationDiv').style.visibility 
      = connected ? 'visible' : 'hidden';
    document.getElementById('response').innerHTML = '';
}





/* $("form").on('submit', function (e) {   // important
    e.preventDefault();
});
 */


document.addEventListener("DOMContentLoaded", function(){

	
    
});

function get(name) {
    if (typeof (Storage) !== 'undefined') {
        return localStorage.getItem(name)
    } else {
        window.alert('Please use a modern browser to properly view this template!')
    }
}
