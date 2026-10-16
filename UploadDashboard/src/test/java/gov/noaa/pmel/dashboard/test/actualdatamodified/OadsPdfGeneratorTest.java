package gov.noaa.pmel.dashboard.test.actualdatamodified;

import static org.junit.Assert.*;

import java.io.File;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import gov.noaa.pmel.dashboard.actions.OadsPdfGenerator;
import gov.noaa.pmel.oads.util.StringUtils;

public class OadsPdfGeneratorTest {

    public static String OADS_XSLT_FILE_PATH = "/Users/kamb/workspace/socat.PMEL/UploadDashboard/resources/config/oadsfo.xsl";
    private static final String DEFAULT_EXPOCODE = "";
    private static final String DEFAULT_XML_FILE = "";
    private static final String DEFAULT_PDF_FILE = "";
    
    public String expocode = DEFAULT_EXPOCODE;
    public String xmlFilePath = DEFAULT_XML_FILE;
    public String pdfFilePath = DEFAULT_PDF_FILE;
    public String xslFilePath = OADS_XSLT_FILE_PATH;
    
    public OadsPdfGeneratorTest() {}
    
    public OadsPdfGeneratorTest(String expocode, String xmlFilePath, String pdfFilePath, String xslFilePath) {
    	this.expocode = expocode;
    	this.xmlFilePath = xmlFilePath;
    	if ( ! StringUtils.emptyOrNull(pdfFilePath)) {
    		this.pdfFilePath = pdfFilePath;
    	} else {
    		pdfFilePath = xmlFilePath.replace(".xml", ".pdf");
    	}
    	if ( ! StringUtils.emptyOrNull(xslFilePath)) {
    		this.xslFilePath = xslFilePath;
    	}
    }
    
    static void usage(Integer exitCode) {
    	System.out.println("usage: OadsPdfGeneratorTest ");
        if ( exitCode != null ) {
        	System.exit(exitCode.intValue());
        }
    }
    public static void main(String[] args) {
		if (args.length == 0) {
			usage(-1);
		}
	}
    
//	@BeforeClass
//	public static void setUpBeforeClass() throws Exception {
//	}
//
//	@AfterClass
//	public static void tearDownAfterClass() throws Exception {
//	}
//
//	@Before
//	public void setUp() throws Exception {
//	}
//
//	@After
//	public void tearDown() throws Exception {
//	}
//
//	@Test
//	public void testOadsPdfGenerator() {
//		fail("Not yet implemented");
//	}
//
//	@Test
//	public void testOadsPdfGeneratorFileMetadataFileHandlerDataFileHandler() {
//		fail("Not yet implemented");
//	}
//
//	@Test
//	public void testCreatePdf() {
//		fail("Not yet implemented");
//	}
//
//	@Test
//	public void testCreateOadsPdfString() {
//		fail("Not yet implemented");
//	}

	@Test
	public void testCreateOadsPdfStringFileFileFile() {
        try {
            File xmlFile = new File(xmlFilePath);
            File pdfFile = new File(pdfFilePath);
            File xsltFile = new File(xslFilePath);
            
			new OadsPdfGenerator().createOadsPdf(expocode, xmlFile, pdfFile, xsltFile);
		} catch (Exception e) {
			e.printStackTrace();
    		fail(e.getMessage());
		}
	}

}
