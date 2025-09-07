import javax.mail.*;
import javax.mail.internet.*;
import java.util.*;

public class MailMsg extends Thread {
	
	public static final String SMTP_HOST_NAME = "agrin1.agr.gc.ca";
	public static final String emailFromAddress = "roem@agr.gc.ca";
	private String[] emailToAddresses;
	private String sSubject,sMessage;
	private Message msg;
	
	MailMsg (String[] emailToAddresses, String sSubject, String sMessage) {
		this.emailToAddresses = emailToAddresses;
		this.sSubject = sSubject;
		this.sMessage = sMessage;
		
		setName("EMail:"+sSubject);
		
		this.start();
	}
	
	public void run() {
		boolean debug = false;
	
		// Set the host smtp address
		Properties props = new Properties();
		props.put("mail.smtp.host", SMTP_HOST_NAME);
	
		// create some properties and get the default Session
		Session session = Session.getDefaultInstance(props, null);
		session.setDebug(debug);
	
		try {
			// create a Message
			msg = new MimeMessage(session);
			msg.setFrom(new InternetAddress(emailFromAddress));
			
			// Create an array of addresses for to field
			int size = emailToAddresses.length;
			InternetAddress[] addressTo = new InternetAddress[size];
			
			for (int i = 0; i < size; i++) {
				addressTo[i] = new InternetAddress(emailToAddresses[i]);
			}
			
			// set the To Field
			msg.setRecipients(Message.RecipientType.TO, addressTo);
			
			// Setting the Subject and Content Type
			msg.setSubject(sSubject);
			msg.setContent(sMessage,"text/plain");
		}
		catch (MessagingException e) {
			aLog.aLogEntry("Failed to create the Mail Message: "+sSubject);
			aLog.aLogEntry(e);
		}
	
		// Send the Message
		try {
			Transport.send(msg);
			aLog.aLogEntry("Mail Messaged successfully sent: "+sSubject);
		}
		catch (MessagingException e) {
			aLog.aLogEntry("Failed to send the Mail Message: "+sSubject);
			aLog.aLogEntry(e);
		}
	}
	
	public static void main(String[] args) {
		String[] eMail = new String[1];
		
		eMail[0] = "roem@AGR.GC.CA";
		
		MailMsg mail = new MailMsg(eMail, "test", "test");
	}
}