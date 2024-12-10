/**
 * 
 */
package vn.paytech.entities;

/**
 * 
 */
public class Telegram {

	private int botID;
	private int chatID;
	private String text;

	public Telegram() {
	}

	public Telegram(int botID, int chatID, String text) {
		this.botID = botID;
		this.chatID = chatID;
		this.text = text;
	}

	public int getBotID() {
		return botID;
	}

	public void setBotID(int botID) {
		this.botID = botID;
	}

	public int getChatID() {
		return chatID;
	}

	public void setChatID(int chatID) {
		this.chatID = chatID;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

}
