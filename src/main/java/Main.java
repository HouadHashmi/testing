import java.util.*;
import java.io.*;

public class Main {

	public static void main(String[] args) {
		demonstrateLineReader();
	}
	
	private static void demonstrateLineReader() {
		try {
			String data = "Line 1\nLine 2\nLine 3\n";
			InputStream inputStream = new ByteArrayInputStream(data.getBytes());
			
			LineReader lineReader = new LineReader(inputStream, 1000); // 1-second timeout
			
			List<String> lines = lineReader.readLines(2); // read max 2 lines
			System.out.println("First read: " + lines); // Output: [Line 1, Line 2]
			
			lines = lineReader.readLines(2); // should get remaining line
			System.out.println("Second read: " + lines); // Output: [Line 3]
			
			lineReader.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
