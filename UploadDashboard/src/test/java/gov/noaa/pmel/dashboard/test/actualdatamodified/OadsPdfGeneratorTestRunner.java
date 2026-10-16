package gov.noaa.pmel.dashboard.test.actualdatamodified;

import java.io.File;
import java.io.IOException;

import gov.noaa.pmel.dashboard.actions.OadsPdfGenerator;
import gov.noaa.pmel.oads.util.StringUtils;

public class OadsPdfGeneratorTestRunner {

    static String OADS_XSLT_FILE_PATH = "/Users/kamb/workspace/socat.PMEL/UploadDashboard/resources/config/oadsfo.xsl";
    
	static String[] EXAMPLE_args =
            new String[] {
                   "expocode", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/Metadata_template-example-for-SOCAT_FULL_TEST.OADS.xml", // XML File Path
                   null, // PDF File Path (if missing, uses XML file path replacing .xml with .pdf
                   null  // XSL File Path (if missing, uses default XSLT file at workspace/socat.PMEL/UploadDashboard/resources/config/oadsfo.xsl
            };
	static String[] SOCAT_FULL_TEST_args =
            new String[] {
                   "HOME20220217", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/Metadata_template-example-for-SOCAT_FULL_TEST.OADS.xml",
                   null, // PDF File Path (if missing, uses XML file path replacing .xml with .pdf
                   null  // XSL File Path (if missing, uses default XSLT file at workspace/socat.PMEL/UploadDashboard/resources/config/oadsfo.xsl
            };
	static String[] SOCAT_FULL_TEST_newerXml_args =
            new String[] {
                   "HOME20220217", // dataset_id
                   "/Users/kamb/oxy-work/OAPMetadataEditor.socat/test-data/HOME20220217.xml",
                   null, // PDF File Path (if missing, uses XML file path replacing .xml with .pdf
                   null  // XSL File Path (if missing, uses default XSLT file at workspace/socat.PMEL/UploadDashboard/resources/config/oadsfo.xsl
            };

	public static void main(String[] args) {
        
        String[] debugArgs = SOCAT_FULL_TEST_newerXml_args;
        
    	String expocode = debugArgs[0];
    	String xmlFilePath = debugArgs[1];
        String pdfFilePath;
        String xslFilePath = OADS_XSLT_FILE_PATH;
        
    	if ( ! StringUtils.emptyOrNull(debugArgs[2])) {
    		pdfFilePath = debugArgs[2];
    	} else {
    		pdfFilePath = xmlFilePath.replace(".xml", ".pdf");
    	}
    	if ( ! StringUtils.emptyOrNull(debugArgs[3])) {
    		xslFilePath = debugArgs[3];
    	}
        OadsPdfGenerator genTest = new OadsPdfGenerator(); 
        try {
			genTest.createOadsPdf(expocode, new File(xmlFilePath), new File(pdfFilePath), new File(xslFilePath));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

}
