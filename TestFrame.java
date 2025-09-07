import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.*;
import java.util.Vector;

public class TestFrame extends JFrame implements WindowListener, ActionListener {
	private Container contentPane;
	
	public Vector<File> fFileList;
	public IPAddressVector ipAddresses;
	
	public JFrame outputWindow,logWindow;
	public JFileChooser CurrentDirectoryList;
	public JList selectedFiles,filterKey,exceptionKey,ipAddress;
	public JCheckBox exclude,twoOneSix;
	public JTextField filterKeyString,exceptionKeyString,ipAddressString,statusBar;
	public JTextArea logArea;
	
	private Websense web;
	private Vector<ButtonEvent> buttonEvents;
	 
	public TestFrame(Websense web) {
		setName("Websense Frame");
	 	addWindowListener(this);
	 	this.web = web;
	 	contentPane = getContentPane();
	 	fFileList = new Vector<File>();
	 	ipAddresses = new IPAddressVector();
	 	buttonEvents = new Vector<ButtonEvent>();
	 	
	 	// Grid Bag Control Variables
	 	GridBagLayout layout = new GridBagLayout();
		GridBagConstraints layoutConstraints = new GridBagConstraints();
		int columnCount;
	 	
	 	// Main Frame Settings
	 	setTitle("Websense");
		setSize(800,600);
		setResizable(false);
		contentPane.setLayout(new BorderLayout());
		
		// Main Border Layout Panel
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BorderLayout(10,10));
		contentPane.add(BorderLayout.CENTER,mainPanel);
		
		// Menu Bar
		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);
		
		// South Panel - Buttons
		JPanel southPanel = new JPanel();
		southPanel.setLayout(new GridLayout(1,5));
	 	
	 	JButton parse = new JButton("Parse");
		parse.addActionListener(this);
		parse.setToolTipText("Parses all the selected log files");
		southPanel.add(parse);
		
		JButton search = new JButton("Search");
		search.addActionListener(this);
		search.setToolTipText("Searches all the log files that were parsed");
		southPanel.add(search);
		
		JButton report = new JButton("Report");
		report.addActionListener(this);
		report.setToolTipText("Creates an HTML report of the specified IP Addresses");
		southPanel.add(report);
		
		JButton stop = new JButton("Stop");
		stop.addActionListener(this);
		stop.setToolTipText("Stops all the current running parses");
		southPanel.add(stop);
		
		JButton tables = new JButton("Save Tables");
		tables.addActionListener(this);
		tables.setToolTipText("Saves all the tables that were parsed in this session");
		southPanel.add(tables);
		
		JButton settings = new JButton("Settings");
		settings.addActionListener(this);
		settings.setToolTipText("Opens up a new window to change settings for this program");
		southPanel.add(settings);
		
		JButton quit = new JButton("Quit");
		quit.addActionListener(this);
		quit.setToolTipText("Stops all parses and quits the program");
		southPanel.add(quit);

		mainPanel.add(BorderLayout.SOUTH,southPanel);
		// END - South Panel
	 	
	 	// West Panel
	 	JPanel westPanel = new JPanel();
		westPanel.setLayout(layout);
		columnCount = 0;
	 	
	 	CurrentDirectoryList = new JFileChooser(Settings.getLogFiles());
	 	CurrentDirectoryList.setToolTipText("Navigate to and Select Files for Parsing");
	 	CurrentDirectoryList.addChoosableFileFilter(new logFilter());
	 	CurrentDirectoryList.setAcceptAllFileFilterUsed(true);
	 	layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++; 
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.9;
	 	layout.setConstraints(CurrentDirectoryList,layoutConstraints);
	 	CurrentDirectoryList.setControlButtonsAreShown(false);
	 	westPanel.add(CurrentDirectoryList);
	 	
	 	JPanel WButtonPanel = new JPanel();
	 	
	 	JButton addFile = new JButton("Add File");
	 	addFile.setToolTipText("Add the selected file to the parse list");
	 	addFile.addActionListener(this);
	 	WButtonPanel.add(addFile);
	 	
	 	JButton remFile = new JButton("Remove File");
	 	remFile.setToolTipText("Remove the selected file from the parse list");
	 	remFile.addActionListener(this);
	 	WButtonPanel.add(remFile);
	 	
	 	JButton remAllFile = new JButton("Remove All Files");
	 	remAllFile.setToolTipText("Remove all files from the parse list");
	 	remAllFile.addActionListener(this);
	 	WButtonPanel.add(remAllFile);
	 	
	 	layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++; 
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(WButtonPanel,layoutConstraints);
	 	westPanel.add(WButtonPanel);
	 	
	 	selectedFiles = new JList();
		selectedFiles.setToolTipText("List of files to be parsed");
		JScrollPane selectedFilesScrollPane = new JScrollPane(selectedFiles,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 1.0;
	 	layout.setConstraints(selectedFilesScrollPane,layoutConstraints);
	 	westPanel.add(selectedFilesScrollPane);
	 	
	 	mainPanel.add(BorderLayout.CENTER,westPanel);
		// END - West Panel
		
		// East Panel
		JPanel eastPanel = new JPanel();
		eastPanel.setLayout(layout);
		columnCount = 0;
		
		JPanel filterKeyPanel = new JPanel();
		filterKeyPanel.setLayout(new GridLayout(1,2));
		
		JButton filterKeyAdd = new JButton("Add Filter Item");
		filterKeyAdd.addActionListener(this);
		filterKeyPanel.add(filterKeyAdd);
		JButton filterKeyRem = new JButton("Remove Filter Item");
		filterKeyRem.addActionListener(this);
		filterKeyPanel.add(filterKeyRem);
		
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(filterKeyPanel,layoutConstraints);
		eastPanel.add(filterKeyPanel);
		
		filterKeyString = new JTextField();
		filterKeyString.setToolTipText("Write an item here to add to the search list");
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(filterKeyString,layoutConstraints);
		eastPanel.add(filterKeyString);
		
		filterKey = new JList();
		filterKey.setToolTipText("List of items to be searched for");
		filterKey.setListData(web.sPhrases.sObjectionalPhrases);
		JScrollPane filterKeyScrollPane = new JScrollPane(filterKey,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 1.0;
	 	layout.setConstraints(filterKeyScrollPane,layoutConstraints);
		eastPanel.add(filterKeyScrollPane);
		
		JPanel exceptionKeyPanel = new JPanel();
		exceptionKeyPanel.setLayout(new GridLayout(1,2));
		
		JButton exceptionKeyAdd = new JButton("Add Exception");
		exceptionKeyAdd.addActionListener(this);
		exceptionKeyPanel.add(exceptionKeyAdd);
		JButton exceptionKeyRem = new JButton("Remove Exception");
		exceptionKeyRem.addActionListener(this);
		exceptionKeyPanel.add(exceptionKeyRem);
		
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(exceptionKeyPanel,layoutConstraints);
		eastPanel.add(exceptionKeyPanel);
		
		exceptionKeyString = new JTextField();
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(exceptionKeyString,layoutConstraints);
		eastPanel.add(exceptionKeyString);
		
		exceptionKey = new JList();
		exceptionKey.setToolTipText("List of items to ignore if they contain part of a search term");
		exceptionKey.setListData(web.sPhrases.sExceptions);
		JScrollPane exceptionKeyScrollPane = new JScrollPane(exceptionKey,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 1.0;
	 	layout.setConstraints(exceptionKeyScrollPane,layoutConstraints);
		eastPanel.add(exceptionKeyScrollPane);
		
		JPanel ipAddressPanel = new JPanel();
		ipAddressPanel.setLayout(new GridLayout(1,2));
		
		JButton ipAddressAdd = new JButton("Add IP Address");
		ipAddressAdd.addActionListener(this);
		ipAddressPanel.add(ipAddressAdd);
		JButton ipAddressRem = new JButton("Remove IP Address");
		ipAddressRem.addActionListener(this);
		ipAddressPanel.add(ipAddressRem);
		
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(ipAddressPanel,layoutConstraints);
		eastPanel.add(ipAddressPanel);
		
		ipAddressString = new JTextField();
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(ipAddressString,layoutConstraints);
		eastPanel.add(ipAddressString);
		
		ipAddress = new JList();
		ipAddress.setToolTipText("List of ip addresses to be searched for activity");
	 	JScrollPane ipAddressScrollPane = new JScrollPane(ipAddress,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.BOTH;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 1.0;
	 	layout.setConstraints(ipAddressScrollPane,layoutConstraints);
		eastPanel.add(ipAddressScrollPane);
		
		JPanel bottomPanel = new JPanel();
		
		twoOneSix = new JCheckBox("216");
		twoOneSix.setToolTipText("Checking this will ignore the ip address specified above and search for all the addresses in the 216 table");
		bottomPanel.add(twoOneSix);
		
		exclude = new JCheckBox("Exclude");
		exclude.setToolTipText("When this and 216 are checked, matches all the ips in the 216 except the ones stated in the above field");
		bottomPanel.add(exclude);
		
		layoutConstraints.gridx = 0; layoutConstraints.gridy = columnCount++;
	 	layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
	 	layoutConstraints.weightx = 1.0; layoutConstraints.weighty = 0.0;
	 	layout.setConstraints(bottomPanel,layoutConstraints);
		eastPanel.add(bottomPanel);
		
		mainPanel.add(BorderLayout.EAST,eastPanel);
		// END - East Panel
		
		// File Menu
		JMenu FileMenu = new JMenu("File");
		
		JMenuItem quitItem = new JMenuItem("Quit");
		quitItem.setToolTipText("Stop all parses and close the program");
		quitItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				quit();
			}
		});
		FileMenu.add(quitItem);
		
		menuBar.add(FileMenu);
		// END - File Menu
		
		// Window Menu
		JMenu WindowMenu = new JMenu("Window");
		WindowMenu.setToolTipText("Changes the attributes of this window");
		
		JMenuItem defaultSizeItem = new JMenuItem("Set Default Window Size");
		defaultSizeItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				setSize(800,600);
			}
		});
		WindowMenu.add(defaultSizeItem);
		
		WindowMenu.addSeparator();
		
		JMenuItem enaResizeItem = new JMenuItem("Enable Window Resizing");
		enaResizeItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				setResizable(true);
			}
		});
		WindowMenu.add(enaResizeItem);
		
		JMenuItem disResizeItem = new JMenuItem("Disable Window Resizing");
		disResizeItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				setResizable(false);
			}
		});
		WindowMenu.add(disResizeItem);
		
		menuBar.add(WindowMenu);
		// END - Window Menu
		
		// View Menu
		JMenu ViewMenu = new JMenu("View");
		
		JMenuItem viewOutputWindow = new JMenuItem("Show Activity Window");
		viewOutputWindow.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				outputWindow.setVisible(true);
			}
		});
		ViewMenu.add(viewOutputWindow);
		
		JMenuItem viewLogWindow = new JMenuItem("Show Log File");
		viewLogWindow.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				refreshLogWindow();
				logWindow.setVisible(true);
			}
		});
		ViewMenu.add(viewLogWindow);
		
		menuBar.add(ViewMenu);
		// END - View Menu
		
		// About Menu
		JMenu AboutMenu = new JMenu("About");
		
		//menuBar.add(AboutMenu);
		// END - About Menu
		
		// Output window
		outputWindow = new JFrame();
		outputWindow.setTitle("Output Window");
		web.outputLog.setEditable(false);
		JScrollPane outLogScrollPane = new JScrollPane(web.outputLog,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		outputWindow.getContentPane().add(outLogScrollPane);
		
		// Menu Bar
		JMenuBar outputWindowMenuBar = new JMenuBar();
		outputWindow.setJMenuBar(outputWindowMenuBar);
		
		// Query Menu
		JMenu QueryMenu = new JMenu("Query");
		
		JMenuItem numberOfParsesItem = new JMenuItem("Count Parses");
		numberOfParsesItem.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent theEvent) {
				aLog.aLogEntry(parseCountMsg());
			}
		});
		numberOfParsesItem.setToolTipText("Display the number of running parses");
		QueryMenu.add(numberOfParsesItem);
		
		outputWindowMenuBar.add(QueryMenu);
		outputWindow.setSize(600,300);
		
		// Log Window
		logWindow = new JFrame();
		logWindow.setTitle("Activity Log");
		logArea = new JTextArea();
		logArea.setToolTipText("Contains the log file of the program's recent history");
		logArea.setEditable(false);
		JScrollPane logWindowScrollPane = new JScrollPane(logArea,
			JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
			JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		logWindow.getContentPane().add(logWindowScrollPane);
		logWindow.setSize(600,300);
	}
	
	public String parseCountMsg() {
		return new String("There are "+web.parseThreads.parseRunCount()+" running parses");
	}
	
	public void refreshLogWindow() {
		String temp;
		
		try {
			BufferedReader fin = new BufferedReader(new FileReader(Settings.getALog()));
			
			logArea.setText("");
			
			while (true) {
				temp = fin.readLine();
				if (temp != null) logArea.append(temp + '\n');
				else break;
			}
			
			fin.close();
		}
		catch (IOException e) {
			logArea.setText("Failed to open log file");
			aLog.aLogEntry(e);
		}
	}
	
	public void quit() {
		web.parseThreads.stopParses();
		web.close();
		System.exit(0);
	}
	
	public void actionPerformed(ActionEvent e) {
		buttonEvents.add(new ButtonEvent(web,e));
	}
	
	public void windowClosing(WindowEvent e) {
		quit();
	}
	public void windowClosed(WindowEvent e) {}
	public void windowDeactivated(WindowEvent e) {}
	public void windowActivated(WindowEvent e) {}
	public void windowIconified(WindowEvent e) {}
	public void windowDeiconified(WindowEvent e) {}
	public void windowOpened(WindowEvent e) {}
}