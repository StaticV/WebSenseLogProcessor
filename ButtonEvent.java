import java.awt.event.*;
import java.util.NoSuchElementException;

class ButtonEvent extends Thread {
	private Websense web;
	private String e;
	
	ButtonEvent (Websense web, ActionEvent ev) {
		this.web = web;
		e = ev.getActionCommand();
		
		setName("Button: "+e);
		
		this.start();
	}
	
	// Handles all events from buttons used in TestFrame
	public void run() {
		if (e.equals("Parse")) {
			web.parseList(web.frame.fFileList);
		}
		else if (e.equals("Search")) {
			if (web.parseThreads.parseRunCount() == 0) web.search216All();
		}
		else if (e.equals("Report")) {
			if (web.parseThreads.parseRunCount() == 0) web.searchAll();
		}
		else if (e.equals("Stop")) {
			web.parseThreads.stopParses();
		}
		else if (e.equals("Save Tables")) {
			web.saveTables();
		}
		else if (e.equals("Settings")) {
			web.settings.setVisible(true);
		}
		else if (e.equals("Quit")) {
			web.frame.quit();
		}
		else if (e.equals("Add File")) {
			try {
				web.frame.fFileList.add(web.frame.CurrentDirectoryList.getSelectedFile());
				web.frame.selectedFiles.setListData(web.frame.fFileList);	
			}
			catch (NullPointerException ex) {}
		}
		else if (e.equals("Remove File")) {
			try {
				web.frame.fFileList.remove(web.frame.selectedFiles.getSelectedValue());
				web.frame.selectedFiles.setListData(web.frame.fFileList);
				web.frame.selectedFiles.setSelectedValue(web.frame.fFileList.firstElement(),true);
			}
			catch(NullPointerException e) {}
			catch(NoSuchElementException e) {}
		}
		else if (e.equals("Remove All Files")) {
			web.frame.fFileList.clear();
			web.frame.selectedFiles.setListData(web.frame.fFileList);
		}
		else if (e.equals("Add Filter Item")) {
			web.sPhrases.addObjections(web.frame.filterKeyString.getText(),false);
			web.frame.filterKeyString.setText("");
			web.frame.filterKey.setListData(web.sPhrases.sObjectionalPhrases);
		}
		else if (e.equals("Remove Filter Item")) {
			try {
				web.frame.filterKeyString.setText(web.frame.filterKey.getSelectedValue().toString());
				web.sPhrases.sObjectionalPhrases.remove(web.frame.filterKey.getSelectedValue());
				web.frame.filterKey.setListData(web.sPhrases.sObjectionalPhrases);
				web.frame.filterKey.setSelectedValue(web.sPhrases.sObjectionalPhrases.firstElement(),true);
			}
			catch(NullPointerException e) {}
			catch(NoSuchElementException e) {}
		}
		else if (e.equals("Add Exception")) {
			web.sPhrases.addExceptions(web.frame.exceptionKeyString.getText(),false);
			web.frame.exceptionKeyString.setText("");
			web.frame.exceptionKey.setListData(web.sPhrases.sExceptions);
		}
		else if (e.equals("Remove Exception")) {
			try {
				web.frame.exceptionKeyString.setText(web.frame.exceptionKey.getSelectedValue().toString());
				web.sPhrases.sExceptions.remove(web.frame.exceptionKey.getSelectedValue());
				web.frame.exceptionKey.setListData(web.sPhrases.sExceptions);
				web.frame.exceptionKey.setSelectedValue(web.sPhrases.sExceptions.firstElement(),true);
			}
			catch(NullPointerException e) {}
			catch(NoSuchElementException e) {}
		}
		else if (e.equals("Add IP Address")) {
			try {
				if (web.frame.ipAddresses.processSubnet(web.frame.ipAddressString.getText()))
					web.frame.ipAddress.setListData(web.frame.ipAddresses.ipStrings);
			}
			catch (NullPointerException ex) {}
			
			web.frame.ipAddressString.setText("");
		}
		else if (e.equals("Remove IP Address")) {
			try {
				web.frame.ipAddressString.setText(web.frame.ipAddress.getSelectedValue().toString());
				web.frame.ipAddresses.ipStrings.remove(web.frame.ipAddress.getSelectedValue());
				web.frame.ipAddress.setListData(web.frame.ipAddresses.ipStrings);
				web.frame.ipAddress.setSelectedValue(web.frame.ipAddresses.ipStrings.firstElement(),true);
			}
			catch(NullPointerException e) {}
			catch(NoSuchElementException e) {}
		}
		else System.out.println("Unkown Button");
	}
}