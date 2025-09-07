import java.io.*;
import java.util.*;
import java.sql.*;

class ParseIcap extends Parse {
	ParseIcap(File fLogFile,String sTableName,BufferedReader fin,SearchTermVector sPhrases,Connection conn) {
		super(fLogFile,sTableName,fin,sPhrases);
		
		// Create the table to write to
		try {
			createTable = conn.createStatement();
			createTable.execute("CREATE TABLE ["+sOutputTable+"] ([IP] varchar(20), [URL] varchar("+sUrlLength+"), [Category] varchar(50));");
			aLog.aLogEntry("Created Table: "+sOutputTable);
		}
		catch(SQLException e) {aLog.aLogEntry("Appending to Table: "+sOutputTable);}
		
		try {
			createTable.execute("CREATE TABLE ["+sOutputTable+"-216] ([IP] varchar(20), [URL] varchar("+sUrlLength+"), [Category] varchar(50));");	
		}
		catch(SQLException e) {}
		
		try {
			// Create the perpared statment to add to the log table
			pstmt = conn.prepareStatement("INSERT INTO ["+sOutputTable+"] VALUES (?, ?, ?)");
			
			// Create the prepare statment to write 216 entires too
			pstmt216 = conn.prepareStatement("INSERT INTO ["+sOutputTable+"-216] VALUES (?, ?, ?)");
		}
		catch(SQLException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
		
		if(!failed) this.start();
	}
	
	ParseIcap(File fLogFile,String sTableName,BufferedReader fin,Connection conn) {
		super(fLogFile,sTableName,fin);
		
		// Create the table to write to
		try {
			createTable = conn.createStatement();
			createTable.execute("CREATE TABLE ["+sOutputTable+"] ([IP] varchar(20), [URL] varchar("+sUrlLength+"), [Category] varchar(50));");
			aLog.aLogEntry("Created Table: "+sOutputTable);
		}
		catch(SQLException e) {aLog.aLogEntry("Appending to Table: "+sOutputTable);}
		
		try {
			// Create the perpared statment to add to the log table
			pstmt = conn.prepareStatement("INSERT INTO ["+sOutputTable+"] VALUES (?, ?, ?)");
		}
		catch(SQLException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
		
		if(!failed) this.start();
	}
	
	protected void parseLine(String sLine) throws SQLException {
		try {
			String sStringSplit[] = sLine.split(" ",5);
			String url;
			
			url = sStringSplit[4];
			try {
				url = url.substring(0,url.lastIndexOf("\"",url.lastIndexOf("\"")-1));
				url = url.substring(0,url.lastIndexOf(" ",url.lastIndexOf(" ",url.lastIndexOf(" ",url.lastIndexOf(" ")-1)-1)-1));
			}
			catch(IndexOutOfBoundsException e) {System.out.println (sStringSplit[4]);}
			if (url.length() > urlLength) url = url.substring(0,urlLength);
			
			pstmt.setString(1,sStringSplit[2]);
			pstmt.setString(2,url);
			pstmt.setString(3,sLine.split("\"",3)[1]);
			pstmt.addBatch();
		
			if (searchObjection(url)) {
				pstmt216.setString(1,sStringSplit[2]);
				pstmt216.setString(2,url);
				pstmt216.setString(3,sLine.split("\"",3)[1]);
				pstmt216.addBatch();
				pstmt216.executeBatch();
			}
		}
		catch (IndexOutOfBoundsException e) {}
	}
}