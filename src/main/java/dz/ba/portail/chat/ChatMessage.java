package dz.ba.portail.chat;

import java.util.List;

/**
 * Created by azzouz belattar on 24/07/20.
 */
public class ChatMessage {
    private MessageType type;
    private String content;
    private String sender;
    
    private String org;
    private String imgUrl;
    
    private List<String> liUser;
    private String time;

    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE,
        EVENT
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }



	public String getImgUrl() {
		return imgUrl;
	}

	public void setImgUrl(String imgUrl) {
		this.imgUrl = imgUrl;
	}

	public String getOrg() {
		return org;
	}

	public void setOrg(String org) {
		this.org = org;
	}

	public List<String> getLiUser() {
		return liUser;
	}

	public void setLiUser(List<String> liUser) {
		this.liUser = liUser;
	}

	public String getTime() {
		return time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	
}
