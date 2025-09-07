import java.io.*;
import java.sql.*;

class ParseTextSpecIp extends ParseText {
	protected IPAddressVector ipAddresses;
	
	ParseTextSpecIp(File fLogFile,String sTableName,BufferedReader fin,SearchTermVector sPhrases,IPAddressVector ipAddresses,Connection conn) {
		super(fLogFile,sTableName,fin,sPhrases,conn);
		
		this.ipAddresses = ipAddresses;
	}
	
	ParseTextSpecIp(File fLogFile,String sTableName,BufferedReader fin,IPAddressVector ipAddresses,Connection conn) {
		super(fLogFile,sTableName,fin,conn);
		
		this.ipAddresses = ipAddresses;
	}
	
	
	protected void parseLine(String sLine) throws SQLException {
		try {
			if (ipAddresses.contains(sLine.split(" ",5)[3])) super.parseLine(sLine);		
		}
		catch (IndexOutOfBoundsException e) {}
	}
}