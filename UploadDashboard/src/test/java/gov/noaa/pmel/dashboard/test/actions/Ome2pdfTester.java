package gov.noaa.pmel.dashboard.test.actions;

import java.io.File;
import java.util.Map;
import java.util.Properties;

public class Ome2pdfTester {

//	static String[] files = new String[] {
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/18HU20180912/18HU20180912.xml",
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/24HU20220719/24HU20220719.xml",
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/18HU20160428/18HU20160428.xml",
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/74EQ20190625-2/74EQ20190625-2.xml",
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/32EV20171124/32EV20171124.xml",
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/18HU20180404/18HU20180404.xml",
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/11BG20230606/11BG20230606.xml",
//		"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/18HU20180426/18HU20180426.xml"
//	};
	public static void main(String[] args) {
//		for (String filename : files) {
			try {
				String[] debugArgs = new String[] {
	//					"-e", "08D820240701",
						"-F",
	//					"-x", "SampleConfigFiles/oadsfo.xsl", 
//						"-x", "SampleConfigFiles/oadsfo-sj.xsl", 
	//					"data/oap_metadata_316420210617-2.xml"
						"-p", "test-data/test_output.pdf",
	//					"data/11SS20230201.xml"
//						"test-data/33H4/33H420240902/PI_OME.xml"
//						"test-data/socat_v2025_PI_OME.xml/xxx/PI_OME.xml"
                		"~/workspace/oa_dashboard_test_data/people/denis/GU2502-Leg1_Readme.xml"
				};
	//			dumpSystem();
				Ome2pdf.main(debugArgs);
			} catch (Exception e) {
				e.printStackTrace();
			}
//		}
	}
	
	private static void dumpSystem() {
		System.out.println("CWD: "+ new File(".").getAbsolutePath());
		File xmlFile = new File("~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/trouble/32EV20171124/32EV20171124.xml");
		System.out.println("xml:"+xmlFile.getAbsolutePath());
		File parent = xmlFile.getParentFile();
		System.out.println("Parent: " + parent + " exists " + parent.exists());
		Map<String, String> env = System.getenv();
		for (String key : env.keySet()) {
			System.out.println(key + " : " + env.get(key));
		}
		Properties props = System.getProperties();
		props.list(System.out);
	}

}
