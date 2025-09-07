import java.io.*;
import java.util.*;
import java.sql.*;

class SearchVector {
	private Vector<SearchTable> Search216Vector;
	private Vector<IpHTML> SearchVector;
	private Connection conn;
	
	SearchVector(Connection conn) {
		Search216Vector = new Vector<SearchTable>();
		SearchVector = new Vector<IpHTML>();
		this.conn = conn;
	}
	
	// Creates a table search, output goes to html file
	public void createSearch(String sTableName, Vector<String> sIPAddress) {
		Iterator<String> i = sIPAddress.iterator();
		while (i.hasNext()) {
			SearchVector.add(new IpHTML(i.next(),sTableName,conn));
		}
	}
	
	// Creates a 216 table search, output goes to html file
	public void createSearch(String sTableName,boolean exclude,Vector<String> sIPAddress) {
		if (exclude) 
			Search216Vector.add(new SearchTable(sTableName,sIPAddress,conn));
		else
			Search216Vector.add(new SearchTable(sTableName,conn));
	}
	
	// Uses isAlive to count the active search threads
	public int searchRunCount() {
		int count = 0;
		
		Iterator<SearchTable> threadCount = Search216Vector.iterator();
		SearchTable temp;
		
		while (threadCount.hasNext()) {
			if (threadCount.next().isAlive()) count++;
		}
		
		return count;
	}
}