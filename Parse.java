import java.io.*;
import java.util.*;
import java.sql.*;


public class Parse extends Thread {
	protected static final int urlLength = 200;
	
	protected boolean failed,stop;
	protected String sBuffer[];
	protected String sOutputTable,sFileName,sUrlLength;
	protected SearchTermVector sPhrases;
	protected BufferedReader fin;
	protected File fLogFile;
	protected boolean search216;
	
	// DB stuff
	protected Statement createTable;
	protected PreparedStatement pstmt,pstmt216;
	
	// Excepts the two vector search list, log file, table name, and fileReader
	protected Parse(File fLogFile,String sTableName,BufferedReader fin,SearchTermVector sPhrases) {
		this.sPhrases = sPhrases;
		
		failed = false;
		stop = false;
		search216 = true;
		
		this.fin = fin;
		sFileName = fLogFile.getName();
		sOutputTable = sTableName;
		this.fLogFile = fLogFile;
		sUrlLength = new Integer(urlLength).toString();
		
		sBuffer = new String[Settings.getBufferSize()];
		
		setName("Parse:"+sFileName);
	}
	
	protected Parse(File fLogFile,String sTableName,BufferedReader fin) {
		this.sPhrases = sPhrases;
		
		failed = false;
		stop = false;
		search216 = false;
		
		this.fin = fin;
		sFileName = fLogFile.getName();
		sOutputTable = sTableName;
		this.fLogFile = fLogFile;
		sUrlLength = new Integer(urlLength).toString();
		
		sBuffer = new String[Settings.getBufferSize()];
		
		setName("Parse:"+sFileName);
	}
	
	public void run() {
		try {	
			boolean EOF = false;
			
			do {
				// Used to prevent processing empty log lines
				int count = sBuffer.length;
				
				// Checks if a stop has been requested
				if (stop) break;
				
				// Begin reading the data up to the buffer size
				for (int i = 0; i < sBuffer.length; i++) {
					sBuffer[i] = fin.readLine();
					if (sBuffer[i] == null) {
						EOF = true;
						count = i;
						break;
					}
				}
				
				try {
					for (int i = 0; i < sBuffer.length  && i < count; i++) {
						parseLine(sBuffer[i]);
					}
					
					pstmt.executeBatch();
				}					
				catch (SQLException e) {
					failed = true;
					aLog.aLogEntry(e);
					break;
				}
			} while (!EOF);
			
			// Log file entry, either success or failure
			if (stop) {
				failed = true;
				aLog.aLogEntry("Parsing halted by user for file: " + sFileName);
			}
			// Close the Stream
			fin.close();
			try {
				pstmt.close();
				pstmt216.close();
			}
			catch(SQLException e) {}
		}
		catch(IOException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
	
		fLogFile.delete();
		
		if (failed)
			aLog.aLogEntry("Failed parsing file: " + sFileName);
		else
			aLog.aLogEntry("Successfully Finished parsing file: " + sFileName);
	}
	
	// Takes a string and parses out the information, overidden
	protected void parseLine(String sLine) throws SQLException {}
	
	// Takes a string and matches it agains search term items, not overidden
	public boolean searchObjection(String sWord){
		if (!search216) return false;
		
		// init for search
		Iterator<String> excep = sPhrases.sExceptions.iterator();
		Iterator<String> words = sPhrases.sObjectionalPhrases.iterator();
				
		// Search for Exceptions
		while (excep.hasNext()) {
			if (sWord.contains(excep.next()))
				return false;
		}
							
		// Search for Objectional Phrases if not an Exception
		while (words.hasNext()) {
			if (sWord.contains(words.next()))
				return true;
		}
		
		return false;
	}
	
	// Used to signal the parse thread a stop has been requested
	public void stopParse() {
		stop = true;
	}
	
	// Pair of methods to check the fail status boolean set by catches
	public boolean failed() {
		return failed;
	}
	public boolean succeeded() {
		return !failed;
	}
}