import java.io.*;
import java.util.*;
import java.sql.*;
import javax.swing.*;


public class Websense {
	
	public ParseVector parseThreads;
	public SearchVector searchThreads;
	public Vector<Search> search216Threads;
	public SearchTermVector sPhrases;
	public Settings settings;
	
	private Vector<IpHTML> searchIPThreads;
	private Vector<String> sTables;
	
	// GUI Stuff
	public TestFrame frame;
	
	// Activity Log
	private aLog log;
	public JTextArea outputLog;
	
	// DB Stuff
	private Connection conn;
	
	
	Websense() {
		// PHASE 1 - Initialise Static Classes
		settings = new Settings();
		outputLog = new JTextArea();
		outputLog.setToolTipText("Contains information about the current actions of this program");
		log = new aLog(outputLog);
		
		// PHASE 2 - Load the database driver
		try 
			{Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");}
		catch(ClassNotFoundException e)
			{aLog.aLogEntry("Critical Error with database driver: " + e.toString());}
		
		// PHASE 3 - Open the conection to the database
		try
			{conn = DriverManager.getConnection(settings.getDBDSN());}
		catch (SQLException e)
			{aLog.aLogEntry("Failed to open database connection: " + e.toString());}
	
		// PHASE 4 - Create the stream for the DB log
		// DEBUG ONLY, SMALL LOGS ONLY
		/*
		try
			{DriverManager.setLogWriter(new PrintWriter(new FileWriter("db_log.txt")));}
		catch (IOException e) {failed = true;}
		//*/
		
		// PHASE 5 - Create instances of wrapper classes
		parseThreads = new ParseVector(conn);
		searchThreads = new SearchVector(conn);
		sPhrases = new SearchTermVector(conn);
		searchIPThreads = new Vector<IpHTML>();
		sTables = new Vector<String>();
		
		// PHASE 6 - Create the GUI classes
		JFrame.setDefaultLookAndFeelDecorated(true);
		frame = new TestFrame(this);
		
		// PHASE 7 - Make the GUI Frame visible so the program can begin
		frame.setVisible(true);
	}

	// Opens a log file, verifies the header, and creates the parse for it
	public boolean openLog (File fLogFile) {
		String date, tempSplit[];
		
		// Open the file specified by sFileName
		try {
			BufferedReader fin = new BufferedReader(new FileReader(fLogFile));
			aLog.aLogEntry("Opened file for parsing: " + fLogFile.getName());
			
			try {
				// Read the first line and check if its a valid log file
				tempSplit = fin.readLine().split(" ");
				if (tempSplit[2].compareTo("NetApp/5.5R5") != 0) return false;
			
				// Skip the second line
				fin.readLine();
			
				// Get the date and put it in the output file name
				tempSplit = fin.readLine().split(" ");
				date = tempSplit[1];
			
				// Read the 4th line
				tempSplit = fin.readLine().split(" ");
				
				// Skip the fifth line
				fin.readLine();
				
				// Create the parse
				if (tempSplit[1].compareTo("table") == 0)
					aLog.aLogEntry("Added Table: "+date);
				else if(frame.exclude.isSelected()) {
					if (frame.twoOneSix.isSelected()) {
						if (tempSplit[1].compareTo("http") == 0)
							parseThreads.createHttpParse(fLogFile,date,fin,sPhrases,frame.ipAddresses);
						else if (tempSplit[1].compareTo("icap") == 0)
							parseThreads.createIcapParse(fLogFile,date,fin,sPhrases,frame.ipAddresses);	
					}
					else {
						if (tempSplit[1].compareTo("http") == 0)
							parseThreads.createHttpParse(fLogFile,date,fin,frame.ipAddresses);
						else if (tempSplit[1].compareTo("icap") == 0)
							parseThreads.createIcapParse(fLogFile,date,fin,frame.ipAddresses);
						else return false;
					}
				}
				else if (frame.twoOneSix.isSelected()) {
					if (tempSplit[1].compareTo("http") == 0)
						parseThreads.createHttpParse(fLogFile,date,fin,sPhrases);
					else if (tempSplit[1].compareTo("icap") == 0)
						parseThreads.createIcapParse(fLogFile,date,fin,sPhrases);
					else return false;
				}
				else {
					if (tempSplit[1].compareTo("http") == 0)
						parseThreads.createHttpParse(fLogFile,date,fin);
					else if (tempSplit[1].compareTo("icap") == 0)
						parseThreads.createIcapParse(fLogFile,date,fin);
					else return false;	
				}
				
				// Store unique table names to be sorted later
				Iterator<String> i = sTables.iterator();
				boolean match = false;
				
				while (i.hasNext()) {
					if (i.next().compareTo(date) == 0) {
						match = true;
					}
				}
				
				if (!match) sTables.add(new String(date));
			}
			catch (IndexOutOfBoundsException e) {return false;}
		}
		catch(IOException e) {return false;}
		
		return true;
	}
	
	// Opens a check point log
	public boolean openCheckptLog(File fLogFile) {
		try {
			BufferedReader fin = new BufferedReader(new FileReader(fLogFile));
			aLog.aLogEntry("Opened file for parsing: " + fLogFile.getName());
		
			parseThreads.createCheckptParse(fLogFile,fin);
		}
		catch(IOException e) {return false;}
	
		return true;
	}
	
	// Opends a text logged, usally a preparsed file
	boolean openTextLog(File fLogFile){
		String date;
		
		try {
			BufferedReader fin = new BufferedReader(new FileReader(fLogFile));
			aLog.aLogEntry("Opened file for parsing: " + fLogFile.getName());
			
			try{
				date = fLogFile.getName().split("N")[0];
				
				if (frame.exclude.isSelected()){
					if (frame.twoOneSix.isSelected())
						parseThreads.createTextParse(fLogFile,date,fin,sPhrases,frame.ipAddresses);
					else
						parseThreads.createTextParse(fLogFile,date,fin,frame.ipAddresses);
				}
				else if (frame.twoOneSix.isSelected())
					parseThreads.createTextParse(fLogFile,date,fin,sPhrases);
				else
					parseThreads.createTextParse(fLogFile,date,fin);
				
				// Store unique table names to be sorted later
				Iterator<String> i = sTables.iterator();
				boolean match = false;
				
				while (i.hasNext()) {
					if (i.next().compareTo(date) == 0) {
						match = true;
					}
				}
				
				if (!match) sTables.add(new String(date));
				
			}
			catch (IndexOutOfBoundsException e) {return false;}
		}
		catch(IOException e) {return false;}
		
		return true;
	}
	
	// Parses a vector of log files
	public void parseList(Vector<File> files) {
		Iterator<File> filesIt = files.iterator();
		
		while (filesIt.hasNext()) parseFile(filesIt.next());
	}
	
	// Chooses which class to use to parse a file
	public void parseFile(File current) {
		String name = current.getName();
		
		if (name.endsWith(".zip")) parseFile(Decompress.extract(current));
		else if(name.startsWith("http_log") || 
			name.startsWith("icap_log") || 
			name.startsWith("table_log")
		)
			openLog(current);
		else if(name.endsWith(".log"))
			openCheckptLog(current);
		else if(name.endsWith(".txt"))
			openTextLog(current);
	}
	
	// Searches all tables that were parsed in this session
	public int searchAll() {
		int count = 0;
		while (parseThreads.parseRunCount() != 0) {}
		
		Iterator<String> i = sTables.iterator();
		while (i.hasNext()) {
			if (frame.twoOneSix.isSelected())
				searchThreads.createSearch(i.next(),frame.exclude.isSelected(),frame.ipAddresses.ipStrings);
			else 
				searchThreads.createSearch(i.next(),frame.ipAddresses.ipStrings);

			count++;
		}
		
		return count;
	}
	
	public int search216All() {
		int count = 0;
		while (parseThreads.parseRunCount() != 0) {}
		
		Iterator<String> i = sTables.iterator();
		while (i.hasNext()) {
			try {
				search216Threads.add(new Search(i.next(),conn,sPhrases));
			}
			catch (NullPointerException e) {}
	
			count++;
		}
		
		return count;
	}
	
	// Store unique table names to be sorted later
	public boolean saveTables() {
		Iterator<String> i = sTables.iterator();
		
		while (i.hasNext()) {
			String table = i.next();
			
			try {
				PrintWriter fout = new PrintWriter(new FileWriter(new File(Settings.getLogFiles(),"table_log-"+table)));
				
				fout.println("#Software: WebsenseJava NetApp/5.5R5");
				fout.println("#Version: 1.0");
				fout.println("#Start-Date: "+table);
				fout.println("#Remark: table");
				fout.println("#Fields: none");
			
				fout.flush();
				fout.close();
			}
			catch(IOException e) {return false;}
		}
		
		aLog.aLogEntry("Table list has been saved");
		return true;
	}
	
	// Creates an e-mail message when operations are complete
	public void FinMail (String subject) {
		String Message = "The following tables were written to in this operation:\n";
		
		Iterator<String> i = sTables.iterator();
				
		while (i.hasNext()) {
			Message += i.next() + "\n";
		}
		
		aLog.sendMail(subject,Message);
	}
	
	public boolean close() {
		try {
			conn.close();
			return true;
		}
		catch (SQLException e) {return false;}
	}
	
	// Starts the websense class
	public static void main(String[] args) {
		Websense main = new Websense();
	}
}