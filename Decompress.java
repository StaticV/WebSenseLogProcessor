import java.util.zip.*;
import java.io.*;
import java.util.*;

class Decompress {
	protected static final int DATA_BLOCK_SIZE = 2048;
	
	public static File extract(File theZipFile) {
		ZipInputStream sourceZipStream;
		BufferedOutputStream targetStream;
		
		ZipEntry theEntry = null;
		File outputFile;
		
		aLog.aLogEntry("Starting decompress on file: " + theZipFile.getName());
		
		try {
			sourceZipStream = new ZipInputStream(new FileInputStream(theZipFile));
			
			theEntry = sourceZipStream.getNextEntry();
			
			outputFile = new File (Settings.getLogFiles(),theEntry.getName());
			
			targetStream = new BufferedOutputStream(new FileOutputStream(outputFile),DATA_BLOCK_SIZE);
			
			int byteCount;
			byte data[] = new byte[DATA_BLOCK_SIZE];
			
			while ((byteCount = sourceZipStream.read(data, 0, DATA_BLOCK_SIZE)) != -1) {
		 		targetStream.write(data, 0, byteCount);
			}

			targetStream.flush();
			targetStream.close();
		}
		catch (IOException exc) {
			return null;
		}
		
		aLog.aLogEntry("Decompression successfully completed on file: " + theZipFile.getName());
		return outputFile;
	}
}