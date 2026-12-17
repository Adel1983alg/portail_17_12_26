'use strict';



var stompClient = null;
var username = null;
var us = null;
var imgUrl = null;
var org = null;
var colors = [
    '#2196F3', '#32c787', '#00BCD4', '#ff5652',
    '#ffc107', '#ff85af', '#FF9800', '#39bbb0'
];

function connect() {
    
    

     us=document.getElementById('us99').value;
     org=document.getElementById('orgID').value;
     
alert('user: '+us);
alert('org: '+org);
        document.getElementById('usernamepage').classList.add('hidden');
        document.getElementById('chatpage').classList.remove('hidden');
        
   

        var socket = new SockJS('http://localhost:8080/portailBA/chat');
        stompClient = Stomp.over(socket);
alert('connect stomp: '+stompClient);
        stompClient.connect({sender: us, org: org}, onConnected, onError);
    
    event.preventDefault();
  
    
}


function onConnected(response) {
    // Subscribe to the Public Topic
     console.log(response);
alert('on connect');
    stompClient.subscribe('/topic/public', onMessageReceived);

    // Tell your username to the server
    stompClient.send("/app/addUser",
        {},
        JSON.stringify({sender: us, type: 'JOIN', org: org})
    )
document.getElementById('connecting').classList.add('hidden');
  
}


function onError(error) {
    document.getElementById('connecting').innerHTML = 'Could not connect to WebSocket server. Please refresh this page to try again!';
    document.getElementById('connecting').style.color = 'red';
   
}


function sendMessage() {
    alert('send');
    var messageContent = document.getElementById('message').value.trim();
     
alert('ms : '+messageContent+' org: '+org);
alert('stomp: '+stompClient);
    if(messageContent && stompClient) {
        var chatMessage = {
            sender: us,
            content: document.getElementById('message').value,
            type: 'CHAT',
            org: org
        };
alert('before send');
        stompClient.send("/app/sendMessage", {}, JSON.stringify(chatMessage));
        document.getElementById('message').value = '';
    }
    event.preventDefault();
}


function onMessageReceived(payload) {
    alert('receive');
    var message = JSON.parse(payload.body);
alert('receive payloq: '+message.type+ ' ---- org : '+org+ ' org message: '+message.org);
    var messageElement = document.createElement('div');

    if(message.type === 'JOIN') {
        messageElement.classList.add('event-message');
        
        var avatarElement1 = document.createElement('div');
            
        var img = document.createElement('img');
            img.src = 'resources/images/banq/'+message.org+'_S.png ';
            
            avatarElement1.appendChild(img);
        message.content = message.sender + ' joined!';        
        
        messageElement.appendChild(avatarElement1);
        
        var textElement = document.createElement('p');
	    var messageText = document.createTextNode(message.content);
	        textElement.appendChild(messageText);
             messageElement.appendChild(textElement);
    } else if (message.type === 'LEAVE') {
        messageElement.classList.add('event-message');
       
        var avatarElement1 = document.createElement('div');
            
        var img = document.createElement('img');
            img.src = 'resources/images/banq/'+message.org+'_S.png ';
            
            avatarElement1.appendChild(img);
        message.content = message.sender + ' left!';        
        
        messageElement.appendChild(avatarElement1);
        
        var textElement = document.createElement('p');
	    var messageText = document.createTextNode(message.content);
	        textElement.appendChild(messageText);
	        messageElement.appendChild(textElement);
    } else {
        messageElement.classList.add('chat-message');

        var avatarElement2 = document.createElement('div');
            if(document.getElementById('orgID').value === message.org){
                alert('meme org');
               
                avatarElement2.className = "container1";
            }else{
                alert('not org');
                avatarElement2.classList.add('darker1');
            }
            
        var img2 = document.createElement('img');
            img2.src = 'resources/images/banq/'+message.org+'_S.png ';
           if(document.getElementById('orgID').value === message.org){
                
               
            }else{
                
                img2.classList.add('right1');
                alert('not img');
            }


            avatarElement2.appendChild(img2);

        var textElement = document.createElement('p');
	    var messageText = document.createTextNode(message.content);
	        textElement.appendChild(messageText);
	        avatarElement2.appendChild(textElement);
        messageElement.appendChild(avatarElement2);

        
    }

   
document.getElementById('messageArea1').appendChild(messageElement);
document.getElementById('messageArea1').scrollTop = document.getElementById('messageArea1').scrollHeight;
   
}


function getAvatarColor(messageSender) {
    var hash = 0;
    for (var i = 0; i < messageSender.length; i++) {
        hash = 31 * hash + messageSender.charCodeAt(i);
    }

    var index = Math.abs(hash % colors.length);
    return colors[index];
}



