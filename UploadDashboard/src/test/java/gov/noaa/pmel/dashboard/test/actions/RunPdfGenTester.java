package gov.noaa.pmel.dashboard.test.actions;

public class RunPdfGenTester {

    private static final String WORK = "/Users/kamb/workspace/" ;
    static String[] roman = new String[] { WORK + "/OAPMetadata-concessions/roman/LaPush_125W_48N_Apr2025_Nov2025-fixes.2.xml" };
    static String[] newForm = new String[] { WORK + "/oa_dashboard_test_data/SOCAT/metadata/332220260317-susan.xml" };  // "/Users/kamb/Downloads/EXPOCODE2 (5).xml" };
    static String[] twoFundings = new String[] { "/Users/kamb/Downloads/2_fundings.xml" };  // "/Users/kamb/Downloads/EXPOCODE2 (5).xml" };
    private static final String OA_TEST_DATA_SOCAT = "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT";
    static String[] immediateFile = new String[] { "33GG20240601_oap.xml" };
    static String[] justXml = new String[] { "test-data/33GG/33GG20240601_oap.xml" };
    static String[] dir = new String[] { "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/metadata" };
    static String[] supple = new String[] { "MLSC20250429.xml" };
    static String[] recurse = new String[] {
            "-r", 
           OA_TEST_DATA_SOCAT+"/metadata" 
    };
    static String[] namedXsl = new String[] {
            "-x", "resources/config/oadsfo.xsl",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"26RA20250421-oxy.xml"
    };
    static String[] xlsx_FULL_TEST = new String[] {
            // "-x", "resources/config/oadsfo.xsl",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"xlsx-FULL-TEST-export.8.xml"
    };
    static String[] OME_test = new String[] {
            // "-x", "resources/config/oadsfo.xsl",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"WFCH20220628_OME.xml"
    };
    static String[] multifiles = new String[] {
            "-x", "resources/config/oadsfo.xsl",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"26RA20250421-oxy.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"26RA20250421.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"325020230122 325020230226 325020230313 325020230322 325020230514 325020230614.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"325020230122-fixed.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"325020230122.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"33HH20330212_PI_OME.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"42LK19651019-fixed.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"42LK19651019.xml",
    		OA_TEST_DATA_SOCAT+"/metadata/"+"91AA20220711_PI_OME.xml"
    };
    static String[] socat_file = new String[] {
            "-x", "/Users/kamb/socat/data/oadsfo.xsl.2026",
            "/Users/kamb/socat/data/PI_OME_cp.xml"
    };
    
    static void parseArgs(String[] args) {
    	try {
			RunPdfGen.parseArgs(args);
		} catch (Exception e) {
            System.err.println(e.getMessage());
			// TODO: handle exception
		}
    }
    static void testBadArgs() {
    	String[] args = new String[0];
        parseArgs(args);
        args = new String[] { "" };
        parseArgs(args);
        args = new String[] { "fooey.xml" };
        parseArgs(args);
        args = new String[] { "-d", "test-data/socat_full_co2_metadata.xml" };
        parseArgs(args);
    }
    static String[] debugArgs = roman; // newForm; // socat_file; // immediateFile; // multifiles; // dir; // justXml;
    
	public static void main(String[] args) {
//        testBadArgs();
        RunPdfGen.main(debugArgs);
	}

}
