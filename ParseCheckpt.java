import java.io.*;
import java.util.*;
import java.sql.*;


public class ParseCheckpt extends Parse {
	private Connection conn;
	
	ParseCheckpt(File fLogFile,BufferedReader fin,Connection conn) {
		super(fLogFile,"",fin);
		
		this.conn = conn;
		
		try {
			createTable = conn.createStatement();
		}
		catch (SQLException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
			
		if (!failed) this.start();	
	}
	
	protected void parseLine(String sLine) throws SQLException {
		if (sLine.startsWith("Date:")) {
			sOutputTable = sLine.trim().split(" ",2)[1].trim();
			
			try {
				createTable.execute("CREATE TABLE ["+sOutputTable+"] ([Time] timestamp, [Status] varchar(20), [IP] varchar(20), [Extended] varchar(200));");
				aLog.aLogEntry("Created Table: "+sOutputTable);
			}
			catch(SQLException e) {}
		
			try {
				pstmt.executeBatch();
				pstmt.close();
			}
			catch(NullPointerException e) {}
			catch(SQLException e) {
				failed = true;
				aLog.aLogEntry(e);
			}
			
			try {
				// Create the perpared statment to add to the log table
				pstmt = conn.prepareStatement("INSERT INTO ["+sOutputTable+"] VALUES (?, ?, ?, ?)");
			}
			catch(SQLException e) {
				failed = true;
				aLog.aLogEntry(e);
			}
		}
		else {
			try {
				String sStringSplit[] = sLine.trim().split(" ",3);	
				
				pstmt.setString(1,sStringSplit[0]);
				pstmt.setString(2,sStringSplit[1]);
				
				sStringSplit = sStringSplit[2].trim().split(" ",2);
				
				pstmt.setString(3,sStringSplit[0]);
				pstmt.setString(4,sStringSplit[1].trim());
				pstmt.addBatch();
			}
			catch (IndexOutOfBoundsException e) {}
		}
	}
}