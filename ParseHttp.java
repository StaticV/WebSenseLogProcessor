import java.io.*;
import java.util.*;
import java.sql.*;

class ParseHttp extends Parse {
	ParseHttp(File fLogFile,String sTableName,BufferedReader fin,SearchTermVector sPhrases,Connection conn) {
		super(fLogFile,sTableName,fin,sPhrases);
		
		// Create the table to write to
		try {
			createTable = conn.createStatement();
		}
		catch (SQLException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
		try {
			createTable.execute("CREATE TABLE ["+sOutputTable+"] ([Date] datetime, [Time] timestamp, [IP] varchar(20), [URL] varchar("+sUrlLength+"));");
			aLog.aLogEntry("Created Table: "+sOutputTable);
		}
		catch(SQLException e) {aLog.aLogEntry("Appending to Table: "+sOutputTable);}
		
		try {
			createTable.execute("CREATE TABLE ["+sOutputTable+"-216] ([Date] datetime, [Time] timestamp, [IP] varchar(20), [URL] varchar("+sUrlLength+"));");	
		}
		catch(SQLException e) {}
		
		try {
			// Create the perpared statment to add to the log table
			pstmt = conn.prepareStatement("INSERT INTO ["+sOutputTable+"] VALUES (?, ?, ?, ?)");
			
			// Create the prepare statment to write 216 entires too
			pstmt216 = conn.prepareStatement("INSERT INTO ["+sOutputTable+"-216] VALUES (?, ?, ?, ?)");
		}
		catch(SQLException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
		
		if(!failed) this.start();
	}
	
	ParseHttp(File fLogFile,String sTableName,BufferedReader fin,Connection conn) {
		super(fLogFile,sTableName,fin);
		
		// Create the table to write to
		try {
			createTable = conn.createStatement();
			createTable.execute("CREATE TABLE ["+sOutputTable+"] ([Date] datetime, [Time] timestamp, [IP] varchar(20), [URL] varchar("+sUrlLength+"));");
			aLog.aLogEntry("Created Table: "+sOutputTable);
		}
		catch(SQLException e) {aLog.aLogEntry("Appending to Table: "+sOutputTable);}
		
		try {
			// Create the perpared statment to add to the log table
			pstmt = conn.prepareStatement("INSERT INTO ["+sOutputTable+"] VALUES (?, ?, ?, ?)");
		}
		catch(SQLException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
		
		if(!failed) this.start();
	}
	
	protected void parseLine(String sLine) throws SQLException {
		if (sLine.startsWith("[")) {
			try {
				String sStringSplit[] = sLine.split(" ",8);
				String url;
				String temp[] = new String[4];
				
				temp = sStringSplit[0].replace('[',' ').trim().split(":");
				
				url = sStringSplit[7];
				try {
					url = url.substring(0,url.lastIndexOf("\"",url.lastIndexOf("\"")-1));
					url = url.substring(0,url.lastIndexOf(" ",url.lastIndexOf(" ",url.lastIndexOf(" ")-1)-1));
				}
				catch(IndexOutOfBoundsException e) {System.out.println (sStringSplit[7]);}
				if (url.length() > urlLength) url = url.substring(0,urlLength);
				
				pstmt.setString(1,temp[0]);
				pstmt.setString(2,temp[1]+":"+temp[2]+":"+temp[3]);
				pstmt.setString(3,sStringSplit[3]);
				pstmt.setString(4,url);
				pstmt.addBatch();
			
				if (searchObjection(url)) {
					pstmt216.setString(1,temp[0]);
					pstmt216.setString(2,temp[1]+":"+temp[2]+":"+temp[3]);
					pstmt216.setString(3,sStringSplit[3]);
					pstmt216.setString(4,url);
					pstmt216.addBatch();
					pstmt216.executeBatch();
				}
			}
			catch (IndexOutOfBoundsException e) {}
		}
		else System.out.println(sLine);
	}
}