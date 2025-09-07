import java.io.*;
import java.util.*;
import java.sql.*;


class IpHTML {
	private String sTableName,ipAddress,logName;
	private Vector<domain> domains;
	
	// DB stuff
	private PreparedStatement pstmt;
	private PrintWriter outHTML;
	
	IpHTML(String ipAddress, String sDate, Connection conn) {
		sTableName = sDate;
		this.ipAddress = ipAddress;
	
		logName = sTableName + '_' + ipAddress + "_log.html";
		
		domains = new Vector<domain>();
		
		try{
			pstmt = conn.prepareStatement(
				"SELECT * FROM ["+sTableName+"] WHERE IP = [?]");
				
			this.start();
		}
		catch (SQLException e) {
			aLog.aLogEntry("Failed to read from SQL table: "+sTableName);
			aLog.aLogEntry(e);
		}
	}
	
	public void start() {
		try {
			// Initialise the HTML Stream
			outHTML = new PrintWriter(new FileWriter(new File(Settings.getHTMLFiles(),logName),false));
		
			// Create the HTML Header
			outHTML.println("<HTML>");
			outHTML.println("<HEAD>");
			outHTML.println("<TITLE>Log for table "+sTableName+"</TITLE>");
			outHTML.println("</HEAD>");
			outHTML.println();
			outHTML.println("<BODY>");
			outHTML.println();
				
			try {
				pstmt.setString(1,ipAddress);
				ResultSet rs = pstmt.executeQuery();
				
				ResultSetMetaData rsmd = rs.getMetaData();
				int numberOfColumns = rsmd.getColumnCount();
				boolean time,date,category;
				int timeC=0,dateC=0,categoryC=0;
				
				// Check if there is a date Column
				try {
					dateC = rs.findColumn("Date");
					date = true;
				}
				catch (SQLException e) {date = false;}
				
				// Check if there is a time Column
				try {
					timeC = rs.findColumn("Time");
					time = true;
				}
				catch (SQLException e) {time = false;}
				
				// Check if there is a category Column
				try {
					categoryC = rs.findColumn("Category");
					category = true;
				}
				catch (SQLException e) {category = false;}
								
				while (rs.next()) {
					if (date) outHTML.print(rs.getString(dateC).split(" ")[0]+" ");
					if (time) outHTML.print(rs.getString(timeC).split(" ")[1]+" ");
					
					String temp = rs.getString("URL");
					
					if (category) outHTML.println(rs.getString(categoryC)+' ');
						
					outHTML.println("<A HREF=\""+temp+"\">"+temp+" </A><BR>");
					
					if (temp.startsWith("http://"))	temp = temp.split("/")[2];
					else temp = temp.split("/")[0];
					boolean match = false;
					
					Iterator<domain> i = domains.iterator();
					while (i.hasNext()) {
						domain tempDomain = i.next();
						
						if (tempDomain.eq(temp)) {
							match = true;
							tempDomain.pp();
						}
					}
					
					if (!match) domains.add(new domain(temp));
				}
				
				rs.close();
			}
			catch (SQLException e) {
				aLog.aLogEntry("Failed SQL read on table: "+sTableName);
				aLog.aLogEntry(e);
			}
			
			outHTML.println("<BR>");
			outHTML.println("<TABLE border=\"1\">");
			outHTML.println("<CAPTION>"+sTableName+" "+ipAddress+"</CAPTION>");
			outHTML.println("<TR><TH>Domain<TH>Visits");
			outHTML.println();
			
			Iterator<domain> i = domains.iterator();
			while (i.hasNext()) {
				domain tempDomain = i.next();
				outHTML.println("<TR><TD><A HREF=\"http://" + tempDomain.domain + 
				"\">" + tempDomain.domain + "</A> " +
				"<TD>"+ tempDomain.count + "<BR>");
			}
			
			outHTML.println();
			outHTML.println("</TABLE>");
			outHTML.println("</BODY>");
			outHTML.println("</HTML>");
			outHTML.flush();
			outHTML.close();
			
			aLog.aLogEntry("Successfully Finnished HTML File on: "+logName);
		}
		catch(IOException e) {
			aLog.aLogEntry("Failed IO on log: "+logName);
			aLog.aLogEntry(e);
		}
	}
	
	private class domain {
		String domain;
		int count;
		
		domain (String domain) {
			count = 1;
			this.domain = domain;
		}
		
		void pp() {
			count++;
		}
		
		boolean eq(String domain) {
			if (this.domain.compareToIgnoreCase(domain) == 0) return true;
			else return false;
		}
	}
}