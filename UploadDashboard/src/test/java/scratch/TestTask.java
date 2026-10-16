package scratch;

import java.io.File;

import gov.noaa.pmel.dashboard.ferret.Task;

public class TestTask {

	public static void main(String[] args) {
        try {
            String[] cmd = new String[] {
            		"ls", "/Users/kamb/sbd_reader"
            };
            File workDir = new File(".");
            runTask(cmd,workDir);
            cmd = new String[] {
            		"ls", "/Users/kamb/foobaby"
            };
		} catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}

	}

	private static void runTask(String[] cmd, File workDir) throws Exception {
			Task task = new Task(cmd, null, workDir, null, 0, new String[0]);
//            int exit = task.run();
//            System.out.println("task exit:"+exit);
//            String output =  task.getOutput();
//            System.out.println("task output:" + output);
//            String err = task.getStderr();
//            System.out.println("task stderr:" + err);
	}

}
