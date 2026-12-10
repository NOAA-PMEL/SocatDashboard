package gov.noaa.pmel.dashboard.metadata;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;

import org.apache.commons.io.FileUtils;

import gov.noaa.pmel.dashboard.actions.OmePdfGenerator;
import gov.noaa.pmel.dashboard.server.DashboardConfigStore;

public class PdfGenerator {

    private static final String oadsXsltFileName = "oadsfo.xsl";
    private static final String omeXsltFileName = "omefo.xsl";
    
    private File xmlFile;
    private File xsltFile = null;
    private File outputFile;
    
    /*
     * #####
     * ##### WARNING : INCOMPLETE!
     * #####
     */
    
    public PdfGenerator(File xmlFile, File xsltFile) throws Exception {
        if ( xmlFile == null || xsltFile == null ) {
        	throw new IllegalArgumentException("Null xml or xslt file for PdfGenerator");
        }
        this.xmlFile = xmlFile;
        this.xsltFile = xsltFile;
        if ( !xmlFile.exists()) {
        	throw new IllegalStateException("XML file does not exist for PdfGenerator");
        }
        if ( !xsltFile.exists()) {
        	throw new IllegalStateException("XSLT file does not exist for PdfGenerator");
        }
        this.outputFile = new File(xmlFile.getName().replace(".xml|.XML", ".pdf"));
    }
    
    public void generatePdf(File fromXmlFile) throws IOException {
			String xml = FileUtils.readFileToString(fromXmlFile, Charset.defaultCharset());
			if ( xml.indexOf("<x_tags") >= 0 ) { // OME
				doOmePdf(xml);
			} else if ( xml.indexOf("<oads_metadata") >= 0 ) { // OADS
                doOadsPdf(xml);
			} else {
				throw new IllegalArgumentException("Unknown XML document: " + fromXmlFile);
			}
    }
    
	private void doOmePdf(String xml) throws IOException {
        OmePdfGenerator generator = DashboardConfigStore.get(false).getOmePdfGenerator();
        generator.createPdf(xml);
	}

	private void doOadsPdf(String xml) {
		// TODO Auto-generated method stub
	}

	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}
