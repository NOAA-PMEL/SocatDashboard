package scratch;

import java.io.ByteArrayOutputStream;

// import gov.noaa.pmel.tws.util.process.CommandRunner;
import gov.noaa.pmel.dashboard.server.process.*;

public class TestCommandRunner {

	public static void main(String[] args) {
		try {
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			ByteArrayOutputStream es = new ByteArrayOutputStream();
			CommandRunner cr = new CommandRunner("ls /Users/kamb/sbd_reader", os, es);
			int exit = cr.runCommand();
			System.out.println("ls sbd_reader: " + exit);
			System.out.println("output:\n"+os.toString());
			System.out.println("error:\n"+es.toString());
			os = new ByteArrayOutputStream();
			es = new ByteArrayOutputStream();
			cr = new CommandRunner("ls /Users/kamb/foo_batty", os, es);
			exit = cr.runCommand();
			System.out.println("ls foo_batty: " + exit);
			System.out.println("output:\n"+os.toString());
			System.out.println("error:\n"+es.toString());
		} catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}
	}

}
