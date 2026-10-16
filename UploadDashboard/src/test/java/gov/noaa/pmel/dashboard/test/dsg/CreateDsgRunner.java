/**
 * 
 */
package gov.noaa.pmel.dashboard.test.dsg;

import gov.noaa.pmel.dashboard.dsg.DsgCreator;
import gov.noaa.pmel.tws.util.JWhich;

/**
 * 
 */
public class CreateDsgRunner {

    static String[] testArgs = new String[] {
        		"325020250114", // expocode
        		"PI_OME.xml", // metadata filename
        		"325020250114.dsg.nc" // dsg output file
            };
    
	/**
	 * @param args
	 */
	public static void main(String[] args) {
        if ( System.getProperty("CATALINA_BASE") == null ) {
            System.setProperty("CATALINA_BASE", "/Users/kamb/workspace/socat.PMEL/dev_content" ); // System.getenv("HOME"));
        }
         
        JWhich.which("ucar.nc2.NetcdfFile");
        JWhich.which("ucar.ma2.ArrayDouble");
        JWhich.which("ucar.ma2.ArrayDouble$D0");
        
        String[] debugArgs = testArgs;
        DsgCreator.main(debugArgs);
	}

}
