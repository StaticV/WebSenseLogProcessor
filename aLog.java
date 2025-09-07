import java.io.*;
import java.util.*;
import java.text.DecimalFormat;
import javax.swing.JTextArea;

class aLog {
	private static DecimalFormat formater;
	private static JTextArea outputLog;
	
	aLog(JTextArea outputLog) {
		formater = new DecimalFormat("00");
		this.outputLog = outputLog;
	}
	
	// Used to append entries to the activity log
	public static boolean aLogEntry(String entry) {
		try {
			PrintWriter log = new PrintWriter(new FileWriter(Settings.getALog(),true));
			Calendar cal = new GregorianCalendar();
		
			String temp = (
			formater.format(cal.get(Calendar.MONTH) + 1) + "/" +
			formater.format(cal.get(Calendar.DAY_OF_MONTH)) + "/" +
			cal.get(Calendar.YEAR)  + " " +
			formater.format(cal.get(Calendar.HOUR_OF_DAY)) + ":" +
			formater.format(cal.get(Calendar.MINUTE)) + ":" +
			formater.format(cal.get(Calendar.SECOND)) + " " +
 			entry);
 			
 			outputLog.append(temp+'\n');
 			
 			log.println(temp);
 			log.flush();
 			log.close();
 		} catch (IOException e) {return false;}
 		return true;
	}
	
	// Used to append errors to the activity log
	public static boolean aLogEntry(Exception E) {
		try {
			PrintWriter log = new PrintWriter(new FileWriter(Settings.getALog(),true));
			Calendar cal = new GregorianCalendar();
			
			String temp = (
			formater.format(cal.get(Calendar.MONTH) + 1) + "/" +
			formater.format(cal.get(Calendar.DAY_OF_MONTH)) + "/" +
			cal.get(Calendar.YEAR)  + " " +
			formater.format(cal.get(Calendar.HOUR_OF_DAY)) + ":" +
			formater.format(cal.get(Calendar.MINUTE)) + ":" +
			formater.format(cal.get(Calendar.SECOND)) + " " +
 			"Exception caught: " + E.toString());
 			
 			outputLog.append(temp+'\n');
 			
 			log.println(temp);
 			log.flush();
 			log.close();
 		} catch (IOException e) {return false;}
 		return true;
	}
	
	public static void sendMail (String subject,String message) {
		String[] eMail = new String[1];
		Calendar cal = new GregorianCalendar();
		
		String temp = (
			formater.format(cal.get(Calendar.MONTH) + 1) + "/" +
			formater.format(cal.get(Calendar.DAY_OF_MONTH)) + "/" +
			cal.get(Calendar.YEAR)  + " " +
			formater.format(cal.get(Calendar.HOUR_OF_DAY)) + ":" +
			formater.format(cal.get(Calendar.MINUTE)) + ":" +
			formater.format(cal.get(Calendar.SECOND)) + " " +
			subject);
			
		outputLog.append(temp+'\n');
		
		eMail[0] = "roem@AGR.GC.CA";
		
		MailMsg mail = new MailMsg(eMail,temp,message);
		
		mail.start();
	}
}