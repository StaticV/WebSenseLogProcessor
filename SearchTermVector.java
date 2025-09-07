import java.io.*;
import java.util.*;
import java.sql.*;

class SearchTermVector {
	public Vector<String> sObjectionalPhrases;
	public Vector<String> sExceptions;
	
	// DB Stuff
	private Connection conn;
	private Statement stmt;
	private ResultSet rs;
	
	SearchTermVector(Connection conn) {
		this.conn = conn;
		
		sObjectionalPhrases = new Vector<String>();
		sExceptions = new Vector<String>();
		
		// Fill the vectors from the tables
		try{
			stmt = conn.createStatement();
			
			rs = stmt.executeQuery("SELECT Objections FROM Objections");
			while (rs.next()) {
				sObjectionalPhrases.add(rs.getString(1));
			}
				
			rs = stmt.executeQuery("SELECT Exceptions FROM Exceptions");
			while (rs.next()) {
				sExceptions.add(rs.getString(1));
			}
			
			rs.close();
		}
		catch(SQLException e) {
			aLog.aLogEntry("Failed to read Objections/Exceptions table: " + e.toString());
			aLog.aLogEntry(e);
		}
	}

	// Adds an objectional phrase to the text file and vector
	public boolean addObjections (String sObjection, boolean perm) {
		sObjectionalPhrases.add(new String(sObjection));
		
		if (perm) try {
				stmt.executeQuery("INSERT INTO [Objections] VALUES ("+sObjection+")");
		}
		catch(SQLException e) {return false;}
		
		return true;
	}
	
	// Adds an exception to the text file and the vector
	public boolean addExceptions (String sException, boolean perm) {
		sExceptions.add(new String(sException));
		
		if (perm) try {
			stmt.executeQuery("INSERT INTO [Exceptions] VALUES ("+sException+")");
		}
		catch(SQLException e) {return false;}
		
		return true;
	}
	
}