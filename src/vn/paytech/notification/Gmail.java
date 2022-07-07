
package vn.paytech.notification;

/**
 * @author laitienhoc
 */
import java.util.Properties;

import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.utilities.FileLogger;


public class Gmail {

	public static void main(String[] args) {
		System.out.println("Start");
		send("Gmail", "Sent email ...");
		System.out.println("End");
	}
	
    public static boolean send(String subject, String content) {
    	
    	boolean result	=	false;
    	try {
    		System.out.println("Sending ...");
	        Properties props = new Properties();
	        props.put("mail.smtp.host", MainConfig.ALERT_HOST);
	        props.put("mail.smtp.socketFactory.port", String.valueOf(MainConfig.ALERT_PORT));
	        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
	        props.put("mail.smtp.auth", "true");
	        props.put("mail.smtp.port", String.valueOf(MainConfig.ALERT_PORT));
	        //
	        Session session = Session.getInstance(props,
	                new javax.mail.Authenticator() {
	                    protected PasswordAuthentication getPasswordAuthentication() {
	                        return new PasswordAuthentication(MainConfig.ALERT_USER, MainConfig.ALERT_PASS);
	                    }
	                });
	        //
	        MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(MainConfig.ALERT_USER, MainConfig.ALERT_NAME));
            InternetAddress[] receives = new InternetAddress[MainConfig.ALERT_EMAIL_RECEIVERS.size()];
			for(int i = 0; i < MainConfig.ALERT_EMAIL_RECEIVERS.size(); i ++){
				receives[i] = new InternetAddress(MainConfig.ALERT_EMAIL_RECEIVERS.get(i));
			}
            message.setRecipients(Message.RecipientType.TO, receives);
            // message.setRecipients(Message.RecipientType.CC, InternetAddress.parse("hoclt@vnptepay.com.vn, hoclt@vnptepay.com.vn"));
            message.setSubject(subject, "UTF-8");
            //
            Multipart multipart = new MimeMultipart();
            //
            BodyPart messageBodyPart1 = new MimeBodyPart();
            messageBodyPart1.setContent(content, "text/html; charset=utf-8");
            multipart.addBodyPart(messageBodyPart1);
            // BM_BC_biendong_sanluong_247_11h_26_08_2017
            // String reportFile	=	"BM_BC_biendong_sanluong_247_"+currentHour+"h_"+currentDate.replace("/", "_")+".xlsx";
            // addAttachment(multipart, reportFile, "./report/"+ reportFile);
            //
            message.setContent(multipart);
            Transport.send(message);
    		
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		}
    	return result;
    }
    
//    private static boolean sendBillWithAttach(String subject, String content, String receiver, String filename, String filepath) {
//    	
//    	boolean result	=	false;
//    	try {
//    		System.out.println("Sending ...");
//	        Properties props = new Properties();
//	        props.put("mail.smtp.host", MainConfig.ALERT_HOST);
//	        props.put("mail.smtp.socketFactory.port", String.valueOf(MainConfig.ALERT_PORT));
//	        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
//	        props.put("mail.smtp.auth", "true");
//	        props.put("mail.smtp.port", String.valueOf(MainConfig.ALERT_PORT));
//	        //
//	        Session session = Session.getInstance(props,
//	                new javax.mail.Authenticator() {
//	                    protected PasswordAuthentication getPasswordAuthentication() {
//	                        return new PasswordAuthentication(MainConfig.ALERT_USER, MainConfig.ALERT_PASS);
//	                    }
//	                });
//    		//
//	        MimeMessage message = new MimeMessage(session);
//            message.setFrom(new InternetAddress(MainConfig.ALERT_USER, MainConfig.ALERT_NAME));
//            
//            InternetAddress[] receives = new InternetAddress[1];
//            receives[0] = new InternetAddress(receiver);
//            
//			message.setRecipients(Message.RecipientType.TO, receives);
//            message.setSubject(subject, "UTF-8");
//            //
//            Multipart multipart = new MimeMultipart();
//            //
//            BodyPart messageBodyPart1 = new MimeBodyPart();
//            messageBodyPart1.setContent(content, "text/html; charset=utf-8");
//            multipart.addBodyPart(messageBodyPart1);
//            //	Bill 
//            // addAttachment(multipart, filename, filepath);
//            //
//            message.setContent(multipart);
//            Transport.send(message);
//            result = true;
//		} catch (Exception e) {
//			e.printStackTrace();
//			FileLogger.log(e, LogType.ERROR);
//		}
//    	return result;
//    }	
}
