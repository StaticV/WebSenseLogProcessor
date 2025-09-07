import java.util.*;

public class IPAddressVector {
	public Vector<String> ipStrings;
	//public Vector<IPAddress> ipAddresses;
	
	IPAddressVector(){
		ipStrings = new Vector<String>();
		//ipAddresses = new Vector<IPAddress>();
	}
	
	IPAddressVector(Vector<String> ips){
		ipStrings = ips;
		/*ipAddresses = new Vector<IPAddress>();
		
		Iterator<String> ipsIt = ipStrings.iterator();
		
		while (ipsIt.hasNext())
			ipAddresses.addElement(new IPAddress(ipsIt.next()));*/
	}
	
	public boolean processSubnet(String ip) {
		String tempSplit[] = ip.split("[.]",4);
		
		try {
			if (tempSplit[0].equals("*")) return false;
			else if (tempSplit[1].equals("*")) {
				for (int i = 0; i <= 255; i++) {
					if (!processSubnet(tempSplit[0]+"."+i+"."+tempSplit[2]+"."+tempSplit[3]))
						return false;
				}
			}
			else if (tempSplit[2].equals("*")) {
				for (int i = 0; i <= 255; i++) {
					if (!processSubnet(tempSplit[0]+"."+tempSplit[1]+"."+i+"."+tempSplit[3]))
						return false;
				}
			}
			else if (tempSplit[3].equals("*")) {
				for (int i = 0; i <= 255; i++) {
					if (!processSubnet(tempSplit[0]+"."+tempSplit[1]+"."+tempSplit[2]+"."+i))
						return false;
				}
			}
			else {
				ipStrings.addElement(new String(ip));
				//ipAddresses.addElement(new IPAddress(ip));
			}
		}
		catch(IndexOutOfBoundsException e) {return false;}
		
		return true;
	}
	
	public boolean contains(String ipAddress) {
		Iterator<String> i = ipStrings.iterator();
		
		while (i.hasNext()) {
			if (i.next().equalsIgnoreCase(ipAddress)) return true;
		}
		
		return false;
	}
}