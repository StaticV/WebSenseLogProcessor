import java.io.File;
import javax.swing.*;
import javax.swing.filechooser.*;

public class logFilter extends FileFilter {

	public boolean accept(File f) {
		return f.getName().startsWith("http_log") || f.getName().startsWith("icap_log");	
	}

	public String getDescription() {
        return "Websense/ICAP Log Files";
    }	
}