package gov.noaa.pmel.dashboard.test.actions;

import java.io.File;
import java.io.FilenameFilter;
import java.util.Map;
import java.util.Properties;

public class Oads2pdfTester {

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
		
//		String expo = "77FS20231114"; // "WFCH20240206";
//		String shorte = expo.substring(0, 4);
		String xmlFileName = "PI_OME.xml";

//		File cwd = 
        File metadataDir =
//                new File("/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/metadata/325020230122.xml");
//                new File("/Users/kamb/workspace/oa_dashboard_test_data/metadata/740H20250530.xml");
                new File("/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/socat/missing.pdfs");
        File outputDir = metadataDir; // metadataFile.getParentFile();
        
				// new File("test-data/socat_v2025_PI_OME.xml");
////		for (String shorties : new String[] { "11BU", "33BI", "33VB", "7720", "77FS", "PWAR", "PWCS" }) {// cwd.listFiles()) {
//		for (String shorties : new String[] { "33BI", "33VB", "7720", "PWAR", "PWCS" }) {
//			File shortex = new File(cwd, shorties);
//			for (File expoDir : shortex.listFiles()) {
////				File expoDir = new File(cwd, "11BU/11BU20231005");// "77FS/77FS20231114");
//				String expo = expoDir.getName();
//				String outputDir = expoDir.getPath();
				try {
//                    File[] files = metadataDir.listFiles(new FilenameFilter() {
//						
//						@Override
//						public boolean accept(File dir, String name) {
//							return name.indexOf("OME") < 0;
//						}
//					});
//                    for (File metadataFile : files) {
                    File metadataFile = new File(metadataDir, "11BU20230626.xml");
                        String filename = metadataFile.getName();
                        String expocode = filename.substring(0, filename.lastIndexOf('.'));
    					String[] debugArgs = new String[] {
	//					"-e", "24HU20220719",
//						"-F",  // dump formatting objects .xml file
						"-p", outputDir+"/"+expocode+".oads.pdf",
//						"-x", "xsl/xtra2/oadsfo_xtra2.xsl", 
//						"-x", "resources/config/oadsfo_nnmb.xsl", 
						"-x", "resources/config/oadsfo.xsl", 
	//					"-x", "SampleConfigFiles/oadsfo.xsl", 
//						"-x", "SampleConfigFiles/oadsfo-sj.xsl", 
	//					"data/oap_metadata_316420210617-2.xml"
	//					"-p", "data/11SS20230201-sj2.pdf",
	//					"data/11SS20230201.xml"
//						"-p", dir.getPath() + "/" + expo + ".PI_OME.pdf",
//						outputDir + "/PI_OME.xml"
//						expoDir.getPath() + "/" + xmlFileName 
//						cwd.getPath() + "/WFCH/WFCH20240206/oads_WFCH20240206.xml"
                        metadataFile.getCanonicalPath()
//						"~/workspace/oa_dashboard_test_data/SOCAT/ksullivan/33GG20240828_from_scratch_me.xml"
//						"~/workspace/oa_dashboard_test_data/SOCAT/ksullivan/33GG20240828_ome2ocads-2.xml"
//						"~/workspace/socat.PMEL/UploadDashboard/WD3DBX3B.0.xml"
//						"~/workspace/socat.PMEL/UploadDashboard/test-data/11SS_20201101.xml"
//						"~/workspace/socat.PMEL/UploadDashboard/test-data/11BU20231120_oads.xml"
//						"~/workspace/socat.PMEL/UploadDashboard/test-data/socat_full_co2_metadata_plus_ssx.xml"
	//					"~/workspace/oa_dashboard_test_data/SOCAT/sj_oads_metadata/Metadata Editor 202312Belgica for Socat.xml"
    					};
    					Oads2pdf.main(debugArgs);
//                    }
				} catch (Exception e) {
					e.printStackTrace();
				}
    	//			dumpSystem();
//			}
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
