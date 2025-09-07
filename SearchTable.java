import java.io.*;
import java.util.*;
import java.sql.*;


class SearchTable extends Thread {
	private String sTableName;
	private Vector<IpHTML> writeThreads;
	private Vector<String> sIPAddress;
	private boolean filter;
	
	// DB stuff
	private Connection conn;
	private PreparedStatement pstmt;
	private PrintWriter outHTML;
	
	// Creates a table search with no filter
	SearchTable(String sTableName, Connection conn) {
		this.sTableName = sTableName;
		setName("Search:"+sTableName);
		this.conn = conn;
		writeThreads = new Vector<IpHTML>();
		
		filter = false;
		
		try {
			pstmt = conn.prepareStatement("SELECT DISTINCT IP FROM ["+sTableName+"-216]");
			this.start();
		}
		catch(SQLException e) {
			aLog.aLogEntry("Failed SQL search on table: "+sTableName);
			aLog.aLogEntry(e);
		}
	}
	
	// Creates a table search with a list of filtered IPs
	SearchTable(String sTableName,Vector<String> sIPAddress,Connection conn) {
		this.sTableName = sTableName;
		this.sIPAddress = sIPAddress;
		setName(sTableName);
		this.conn = conn;
		writeThreads = new Vector<IpHTML>();
		
		filter = !sIPAddress.isEmpty();
		
		try {
			pstmt = conn.prepareStatement("SELECT DISTINCT IP FROM ["+sTableName+"-216]");
			this.start();
		}
		catch(SQLException e) {
			aLog.aLogEntry("Failed SQL search on table: "+sTableName);
			aLog.aLogEntry(e);
		}
	}
	
	public void run() {
		try {
			aLog.aLogEntry("Starting search on table: "+sTableName);
			
			// Prepare a statement then read the contents of the 216 table
			aLog.aLogEntry("Querying table for ips for table: "+sTableName);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				if (!filter)
					writeThreads.add(new IpHTML(rs.getString(1),sTableName,conn));
				else {
					String temp = rs.getString(1);
					Iterator<String> curIp = sIPAddress.iterator();
					boolean match = false;
					
					while (curIp.hasNext()) {
						if (temp.compareTo(curIp.next()) == 0) {
							match = true;
							break;
						}
					}
					
					if (!match)
						writeThreads.add(new IpHTML(rs.getString(1),sTableName,conn));
				}
			}
			
			rs.close();
			
			aLog.aLogEntry("Successfully Finnished search on: "+sTableName);
		}
		catch(SQLException e) {
			aLog.aLogEntry("Failed SQL search on table: "+sTableName);
			aLog.aLogEntry(e);
		}
	}
}