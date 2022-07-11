package vn.paytech.notification;

import vn.paytech.commons.LogType;
import vn.paytech.utilities.FileLogger;

public class NotificationProcessor extends Thread {
	private String title = "[ProcessorJOB] Cảnh báo";
	private String sms;
	public NotificationProcessor(String title, String sms) {
		this.title = title;
		this.sms = sms;
	}
	public NotificationProcessor(String sms) {
		this.sms = sms;
	}
	public static long last_time_alerts	=	0;
	public static long number_of_alerts	=	0;
	public void run() {
		System.out.println("Send email ...");
		pushNotify();
		System.out.println("Send email OK! ...");
	}
	private void pushNotify() {
		try {
			System.out.println(">> SMS: " + sms);
			
			FileLogger.log("[titel: "+title+" | content: "+sms+"]", LogType.EMAIL);
			// Gmail.send(title, sms);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public static void main(String[] args) {
		NotificationProcessor sendEmail = new NotificationProcessor("Test", "Nội dung test");
		sendEmail.start();
	}
}
