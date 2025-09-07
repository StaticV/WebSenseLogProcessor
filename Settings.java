import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

class Settings extends JFrame implements WindowListener {
	// DB Creation variables
	private static String sDBDSN;
	
	// Activity Log File
	private static File fALog;
	
	// Read buffer size for parse
	private static int iBufferSize;
	
	// File Locations
	private static String sLogFiles;
	private static String sHTMLFiles;
	
	// Settings Window Fiels
	JTextField aLogField,BufferField,LogField,HTMLField;
	
	Settings() {
		setDefault();
		setTitle("Settings");
		addWindowListener(this);
		setResizable(false);
		
		getContentPane().setLayout(new BorderLayout());
		
		// Grid Bag Control Variables
	 	GridBagLayout layout = new GridBagLayout();
		GridBagConstraints layoutConstraints = new GridBagConstraints();
		int columnCount;
		
		// Main Panel
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(layout);
		columnCount = 0;
		
		JLabel aLogLabel = new JLabel(" Activity Log File:");
		String aLogTT = "The location of the file to write the actions of this program";
		aLogLabel.setToolTipText(aLogTT);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount; 
	 	layoutConstraints.fill = GridBagConstraints.NONE;
	 	layoutConstraints.weightx = 0.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(aLogLabel,layoutConstraints);
		mainPanel.add(aLogLabel);
		
		aLogField = new JTextField();
		aLogField.setToolTipText(aLogTT);
		layoutConstraints.gridx = 1; layoutConstraints.gridy = columnCount++; 
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(aLogField,layoutConstraints);
		mainPanel.add(aLogField);
		
		JLabel BufferLabel = new JLabel(" Buffer Size:");
		String BufferTT = "The number of lines a parse reads before it writes to the database";
		BufferLabel.setToolTipText(BufferTT);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount; 
	 	layoutConstraints.fill = GridBagConstraints.NONE;
	 	layoutConstraints.weightx = 0.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(BufferLabel,layoutConstraints);
		mainPanel.add(BufferLabel);
		
		BufferField = new JTextField();
		BufferField.setToolTipText(BufferTT);
		layoutConstraints.gridx = 1; layoutConstraints.gridy = columnCount++; 
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(BufferField,layoutConstraints);
		mainPanel.add(BufferField);
		
		JLabel LogLabel = new JLabel(" Log File Directory:");
		String LogTT = "The default location to look for log files";
		LogLabel.setToolTipText(LogTT);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount; 
	 	layoutConstraints.fill = GridBagConstraints.NONE;
	 	layoutConstraints.weightx = 0.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(LogLabel,layoutConstraints);
		mainPanel.add(LogLabel);
		
		LogField = new JTextField();
		LogField.setToolTipText(LogTT);
		layoutConstraints.gridx = 1; layoutConstraints.gridy = columnCount++; 
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(LogField,layoutConstraints);
		mainPanel.add(LogField);
		
		JLabel HTMLLabel = new JLabel(" HTML Directory:");
		String HTMLTT = "The location to write the HTML results of a search";
		HTMLLabel.setToolTipText(HTMLTT);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount; 
	 	layoutConstraints.fill = GridBagConstraints.NONE;
	 	layoutConstraints.weightx = 0.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(HTMLLabel,layoutConstraints);
		mainPanel.add(HTMLLabel);
		
		HTMLField = new JTextField();
		HTMLField.setToolTipText(HTMLTT);
		layoutConstraints.gridx = 1; layoutConstraints.gridy = columnCount++; 
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(HTMLField,layoutConstraints);
		mainPanel.add(HTMLField);
		
		JScrollPane settingsScrollPane = new JScrollPane(mainPanel,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		getContentPane().add(BorderLayout.CENTER,settingsScrollPane);
		
		// South Panel
		JPanel southPanel = new JPanel();
		southPanel.setLayout(new GridLayout(2,2));
		
		JButton openSettings = new JButton("Open Settings File");
		openSettings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				JFileChooser fc = new JFileChooser();
				
				int returnVal = fc.showOpenDialog(Settings.this);

				if (returnVal == JFileChooser.APPROVE_OPTION)
					 readFromFile(fc.getSelectedFile());
				
				reloadFields();
			}
		});
		openSettings.setToolTipText("Open a file that contains settings for this program");
		southPanel.add(openSettings);
		
		JButton saveSettings = new JButton("Save Settings File");
		saveSettings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				JFileChooser fc = new JFileChooser();
				
				int returnVal = fc.showSaveDialog(Settings.this);

				if (returnVal == JFileChooser.APPROVE_OPTION)
					 writeToFile(fc.getSelectedFile());
			}
		});
		saveSettings.setToolTipText("Takes the current saved settings and writes them to file");
		southPanel.add(saveSettings);
		
		JButton defaultSettings = new JButton("Use Default Settings");
		defaultSettings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				setDefault();
				reloadFields();
			}
		});
		defaultSettings.setToolTipText("Reload the fields with the default settings");
		southPanel.add(defaultSettings);
		
		JButton useSettings = new JButton("Save Current Settings");
		useSettings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				setFromWindow();
				pack();
			}
		});
		useSettings.setToolTipText("Saves the current settings to be used by the program");
		southPanel.add(useSettings);
		
		getContentPane().add(BorderLayout.SOUTH,southPanel);
		reloadFields();
	}
	
	public static void readFromFile(File fSettingsFile) {
		try {
			BufferedReader fin = new BufferedReader(new FileReader(fSettingsFile));
		
			String temp;
		
			while (true) {
				temp = fin.readLine();
				if (temp == null) break;
				
				String tempSplit[] = temp.split("=");
				
				try {
					if (tempSplit[0].startsWith("//"));
					else if (tempSplit[0].compareToIgnoreCase("LogFile") == 0)
						fALog = new File(tempSplit[1]);
					else if (tempSplit[0].compareToIgnoreCase("BufferSize") == 0)
						iBufferSize = Integer.decode(tempSplit[1]).intValue();
					else if (tempSplit[0].compareToIgnoreCase("LogFiles") == 0)
						sLogFiles = new String(tempSplit[1]);
					else if (tempSplit[0].compareToIgnoreCase("HTMLFiles") == 0)
						sHTMLFiles = new String(tempSplit[1]);
				}
				catch(IndexOutOfBoundsException e) {}
				catch(NumberFormatException e) {}
			}
		}
		catch(IOException e) {
			setDefault();
			return;
		}
	}
	
	public static boolean writeToFile(File fSettingsFile) {
		try {
			PrintWriter fout = new PrintWriter(new FileWriter(fSettingsFile,true));
			
			fout.println("LogFile="+fALog.getAbsoluteFile());
			fout.println("BufferSize="+iBufferSize);
			fout.println("LogFiles="+sLogFiles);
			fout.println("HTMLFiles="+sHTMLFiles);
			
			fout.flush();
			fout.close();
		}
		catch(IOException e) {return false;}
		
		return true;
	}
	
	private void setFromWindow() {
		fALog = new File(aLogField.getText());
		try {iBufferSize = Integer.decode(BufferField.getText()).intValue();}
		catch(NumberFormatException e) {}
		sLogFiles = new String(LogField.getText());
		sHTMLFiles = new String(HTMLField.getText());
	}
	
	public static void setDefault() {
		sDBDSN = "jdbc:odbc:test";
		fALog = new File("C:\\test\\activity_log.txt");
		iBufferSize = 100;
		
		sLogFiles = "C:\\test\\logFiles\\";
		sHTMLFiles = "C:\\test\\logFiles\\HTML\\";
	}
	
	public void reloadFields() {
		aLogField.setText(fALog.getPath());
		BufferField.setText(Integer.toString(iBufferSize));
		LogField.setText(sLogFiles);
		HTMLField.setText(sHTMLFiles);
		
		pack();
	}
	
	public void windowClosing(WindowEvent e) 
		{reloadFields();}
	public void windowClosed(WindowEvent e) {}
	public void windowDeactivated(WindowEvent e) {}
	public void windowActivated(WindowEvent e) {}
	public void windowIconified(WindowEvent e) {}
	public void windowDeiconified(WindowEvent e) {}
	public void windowOpened(WindowEvent e) {}
	
	// Return methods used by program to get the Settings
	public static String getDBDSN()
		{return sDBDSN;}
	
	public static File getALog()
		{return fALog;}
	
	public static int getBufferSize()
		{return iBufferSize;}
	
	public static String getLogFiles()
		{return sLogFiles;}
	
	public static String getHTMLFiles()
		{return sHTMLFiles;}
}