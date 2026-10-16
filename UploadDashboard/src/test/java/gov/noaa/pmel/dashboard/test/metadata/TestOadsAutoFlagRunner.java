/**
 * 
 */
package gov.noaa.pmel.dashboard.test.metadata;

/**
 * @author kamb
 *
 */
public class TestOadsAutoFlagRunner {

    // OME XML...
//	static String[] WHOTS_23_24 =
//            new String[] {
//                   "-p", // generate PDF 
//                   "-i", "316420230620", // dataset_id
//                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/WHOTS_158W_23N_Jun2023_Jun2024.xml"
//            };
	static String[] sj_58G220260316 =
            new String[] {
//                   "-p", // generate PDF 
                   "-i", "58G220260316", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/58G220260316.xml"
        	};
	static String[] oads_33RR20220501 =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "33RR20220511", // dataset_id
                   "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/fake_data/33RR20220511/33RR20220511_test_fixed_2.xml"
        	};
	static String[] oads_325020230122 =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "325020230122", // dataset_id
                   "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/metadata/325020230122-fixed.xml"
        	};
	static String[] oads_33GG20240601 =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "33GG20240601", // dataset_id
                   "/Users/kamb/workspace/socat.PMEL/UploadDashboard/test-data/33GG/33GG20240601_oap.xml"
            };
	static String[] EXPEDITIOUSLY =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "EXPEDITIOUSLY", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/EXPEDITIOUSLY.xml"
            };
	static String[] oads_26RA20221126 =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "26RA20221126", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/26RA20221126/26RA20221126.xml"
            };
    
	static String[] oads_26RA20210114 =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "26RA20210114", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/26RA20221126/26RA20210114.xml"
            };
    
	static String[] SOCAT_FULL_TEST_args =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "HOME20220217", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/Metadata_template-example-for-SOCAT_FULL_TEST.OADS.xml"
//                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/HOME20220217.xml"
            };
    
	static String[] Shimana =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "332220240919", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/xtra2_metadata/332220240919_Shimada24.xml"
};
    
	static String[] SJ_11SS20230101_args = 
            new String[] {
//                   "-p", // generate PDF 
                   "-i", "11SS20230101", // dataset_id
                   "/Users/kamb/workspace/oa_dashboard_test_data/people/steve/ICOSSubmissionTests/11SS20230101.xml"
            };
    
	static String[] PWAR20080220_args =
            new String[] {
                   "-p", // generate PDF 
                   "-i", "PWAR20080220", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/PWAR20080220.xml" // oads_xml_file
            };
	
	// for the test multiple files block.  The above is the order for simple test.
    /*  No longer use this args format.
    static String[][] testArgs = new String[][] {
            new String[] {
                   "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/316420100908_C/316420100908/oap_metadata_316420100908.xml" // oads_xml_file
                   "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/316420100908_C/316420100908/PI_OME.xml" // ome_xml_file
                   "316420100908" // dataset_id
            },
            new String[] {
                    "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/WFCH20220623/WFCH20220623.xml"
                    "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/WFCH20220623/MetadataDocs/WFCH/WFCH20220623/PI_OME.xml"
                    "WFCH20220623"
            },
            new String[] {
                    "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/32KZ20060516/32KZ20060516_oads.xml"
                    "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/32KZ20060516/MetadataDocs/32KZ/32KZ20060516/PI_OME.xml"
                    "32KZ20060516"
            },
            new String[] {
                    "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/omeexamplefilesfromaoml/49UP20040423/49UP20040423.xml"
                    "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/omeexamplefilesfromaoml/49UP20040423/49UP20040423_oads.xml"
                    "49UP20040423"
            }
        };
    */
    static String[] debugArgs = sj_58G220260316; //  oads_325020230122; // SOCAT_FULL_TEST_args;
    /**
     * @param args
     */
    public static void main(String[] args) {
        try {
//            String oadsXmlFile = "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/33RR20220501/33RR20220501/oap_metadata_33RR20220501_33RR20220614_33RR20221115-1.xml";
//            String oadsXmlFile = "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/33RR20220501/33RR20220501/oap_metadata_33RR20220501-2.xml";
//            String oadsXmlFile = "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/oap_metadata_316420200911.xml";
//            String oadsXmlFile = "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/xtra/flagfiles/32KZ20060516/oap_metadata_32KZ20060516.xml";
//            String oadsXmlFile = "/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/omeexamplefilesfromaoml/33HH20220301/oap_metadata_33HH20220301-latest.xml";
//            String datasetId = "316420200911";
//            String datasetId = "32KZ20060516";
//            String datasetId = "33RR20220501";
//            String datasetId = "33HH20220301";
//            for (int idx = 0; idx < testArgs.length; idx++) {
//                String[] runArgs = testArgs[idx];
//                String oadsFile = runArgs[0];
//                String omeFile = runArgs[1];
//                String datasetId = runArgs[2];
//                String[] debugArgs = new String[] {
//                    TestOadsAutoFlag.OME_FLAG,
//                    omeFile,
//    //                TestOadsAutoFlag.SDI_FLAG,
//                    TestOadsAutoFlag.PDF_FLAG,
//                    TestOadsAutoFlag.DS_ID_FLAG,
//                    datasetId,
//                    oadsFile
//                };
//                TestOadsAutoFlag.main(debugArgs);
//            }
        	TestOadsAutoFlag.main(debugArgs);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

}
