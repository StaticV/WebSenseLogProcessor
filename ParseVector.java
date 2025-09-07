import java.io.*;
import java.util.*;
import java.sql.*;

class ParseVector {
	private Vector<Parse> ParseVector;
	private Connection conn;
	
	ParseVector(Connection conn) {
		ParseVector = new Vector<Parse>();
		this.conn = conn;
	}
	
	// Main function, create threads to parse log file parses the log files
	public void createHttpParse(File fLogFile,String sTableName,BufferedReader a,SearchTermVector b,IPAddressVector c) {
		ParseVector.add(new ParseHttpSpecIp(fLogFile,sTableName,a,b,c,conn));
	}
	public void createHttpParse(File fLogFile,String sTableName,BufferedReader a,SearchTermVector b) {
		ParseVector.add(new ParseHttp(fLogFile,sTableName,a,b,conn));
	}
	public void createHttpParse(File fLogFile,String sTableName,BufferedReader a,IPAddressVector c) {
		ParseVector.add(new ParseHttpSpecIp(fLogFile,sTableName,a,c,conn));
	}
	public void createHttpParse(File fLogFile,String sTableName,BufferedReader a) {
		ParseVector.add(new ParseHttp(fLogFile,sTableName,a,conn));
	}
	
	// Main function, creates a parse of an ICAP file
	public void createIcapParse(File fLogFile,String sTableName,BufferedReader a,SearchTermVector b,IPAddressVector c) {
		ParseVector.add(new ParseIcapSpecIp(fLogFile,sTableName,a,b,c,conn));
	}
	public void createIcapParse(File fLogFile,String sTableName,BufferedReader a,SearchTermVector b) {
		ParseVector.add(new ParseIcap(fLogFile,sTableName,a,b,conn));
	}
	public void createIcapParse(File fLogFile,String sTableName,BufferedReader a,IPAddressVector c) {
		ParseVector.add(new ParseIcapSpecIp(fLogFile,sTableName,a,c,conn));
	}
	public void createIcapParse(File fLogFile,String sTableName,BufferedReader a) {
		ParseVector.add(new ParseIcap(fLogFile,sTableName,a,conn));
	}
	
	// Main function, creates a parse of a check point log
	public void createCheckptParse(File fLogFile,BufferedReader a) {
		ParseVector.add(new ParseCheckpt(fLogFile,a,conn));
	}
	
	// Main function, creates a parse of an text file, usually one that was parsed already
	public void createTextParse(File fLogFile,String sTableName,BufferedReader a,SearchTermVector b,IPAddressVector c) {
		ParseVector.add(new ParseTextSpecIp(fLogFile,sTableName,a,b,c,conn));
	}
	public void createTextParse(File fLogFile,String sTableName,BufferedReader a,SearchTermVector b) {
		ParseVector.add(new ParseText(fLogFile,sTableName,a,b,conn));
	}
	public void createTextParse(File fLogFile,String sTableName,BufferedReader a,IPAddressVector c) {
		ParseVector.add(new ParseTextSpecIp(fLogFile,sTableName,a,c,conn));
	}
	public void createTextParse(File fLogFile,String sTableName,BufferedReader a) {
		ParseVector.add(new ParseText(fLogFile,sTableName,a,conn));
	}
	
	// Uses isAlive to count the active parse threads.
	public int parseRunCount() {
		Iterator<Parse> threadCount = ParseVector.iterator();
		Parse temp;
		int count = 0;
		
		while (threadCount.hasNext()) {
			temp = threadCount.next();
			
			if (temp.isAlive()) count++;
		}
		
		return count;
	}
	
	// Checks by name if a thread is running
	public boolean isAlive(String threadName) {
		Iterator<Parse> threadCount = ParseVector.iterator();
		Parse temp;
		
		while (threadCount.hasNext()) {
			temp = threadCount.next();
			
			if (threadName.compareTo(temp.getName()) == 0)
				return temp.isAlive();
		}
		
		return false;
	}
	
		// Checks all prase threads, stops amd counts all alive threads
	public int stopParses() {
		Iterator<Parse> threadCount = ParseVector.iterator();
		Parse temp;
		int count = 0;
		
		while (threadCount.hasNext()) {
			temp = threadCount.next();
			
			if (temp.isAlive()) {
				temp.stopParse();
				count++;
			}
		}
		
		return count;
	}
	
	// Stops a parse thread by name
	public boolean stopParse(String threadName) {
		Iterator<Parse> threadCount = ParseVector.iterator();
		Parse temp;
		
		while (threadCount.hasNext()) {
			temp = threadCount.next();
			
			if (threadName.compareTo(temp.getName()) == 0) {
				temp.stopParse();
				
				return !temp.isAlive();
			}
		}
		
		return false;
	}
}