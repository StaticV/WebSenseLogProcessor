import java.io.*;
import java.util.*;
import java.sql.*;


class Search extends Thread {
	private boolean failed;
	private SearchTermVector sPhrases;
	private String sInputTable;
	
	// DB stuff
	private PreparedStatement pstmtSearch;
	// 216DB stuff
	private PreparedStatement pstmt;
	private Statement createTable;
	
	Search(String sInputTable,Connection conn,SearchTermVector sPhrases) {
		this.sPhrases = sPhrases;
		failed = false;
		
		this.sInputTable = sInputTable;
		
		try {
			createTable = conn.createStatement();	
		}
		catch(SQLException e) {failed = true;}
		
		try {
			createTable.execute("CREATE TABLE ["+sInputTable+"-216] ([Date] datetime, [Time] timestamp, [IP] varchar(20), [URL] varchar(200));");	
		}
		catch(SQLException e) {}
		
		try {
			// Create the data source stream to search through
			pstmtSearch = conn.prepareStatement(
				"SELECT * FROM ["+sInputTable+"] WHERE URL LIKE (?)");
			
			// Create the data source stream to write to
			pstmt = conn.prepareStatement(
				"INSERT INTO ["+sInputTable+"-216] VALUES (?, ?, ?, ?)");
		}
		catch(SQLException e) {failed = true;}
		
		setName("Search: "+sInputTable);
		
		if(!failed) this.start();
		else aLog.aLogEntry("Failed 216 initialisation on table: " + sInputTable);
	}
	
	public void run() {
		aLog.aLogEntry("Commencing 216 Search on table: " + sInputTable);
		
		// Iterator for searching list
		Iterator<String> words = sPhrases.sObjectionalPhrases.iterator();
		
		try {		
			// Search for Objectional Phrases
			while (words.hasNext()) {
				pstmtSearch.setString(1,"%"+words.next()+"%");
				ResultSet rs = pstmtSearch.executeQuery();
					
				ResultSetMetaData rsmd = rs.getMetaData();
				int numberOfColumns = rsmd.getColumnCount();
				int urlColumn = rs.findColumn("URL");
				
				while (rs.next()) {
					String temp[] = new String[4];
					
					for (int i = 0; i < numberOfColumns; i++) {
						temp[i] = rs.getString(i+1);
						System.out.println(temp[i]);	
					}
					
					// Search for Exceptions
					boolean exception = false;
					Iterator<String> excep = sPhrases.sExceptions.iterator();
					
					while (excep.hasNext()) {
						if (temp[urlColumn-1].contains(excep.next())) {
							exception = true;
							break;
						}
					}
							
					if (!exception) {
						for (int i = 0; i < numberOfColumns; i++)
							pstmt.setString(i+1,temp[i]);
							
						pstmt.addBatch();
					}
				}
					
				rs.close();
			}
			
			pstmt.executeBatch();
		}
		catch (SQLException e) {
			failed = true;
			aLog.aLogEntry(e);
		}
		
		if (failed) 
			aLog.aLogEntry("Failed 216 search on table: " + sInputTable);
		else 
			aLog.aLogEntry("Successfully Finished 216 search on table: " + sInputTable);
	}
}