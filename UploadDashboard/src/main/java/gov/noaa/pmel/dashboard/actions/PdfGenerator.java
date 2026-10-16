/**
 * 
 */
package gov.noaa.pmel.dashboard.actions;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;

import org.apache.commons.io.FileUtils;

/**
 * @author kamb
 *
 */
public interface PdfGenerator {

    public static enum XML_TYPES {
        UNKNOWN,
    	OME,
    	OADS;
    }
    
    public static XML_TYPES xmlTypeOf(File xmlFile) throws IOException {
		String xml = FileUtils.readFileToString(xmlFile, Charset.defaultCharset());
		if ( xml.indexOf("<x_tags") >= 0 ) { // OME
            return XML_TYPES.OME;
		} else if ( xml.indexOf("<oads_metadata") >= 0 ) { // OADS
            return XML_TYPES.OADS;
		} else {
            return XML_TYPES.UNKNOWN;
		}
    }
    public static PdfGenerator getPdfGenerator(File forXmlFile) throws IOException, IllegalArgumentException {
		XML_TYPES xmlType = xmlTypeOf(forXmlFile);
        if ( xmlType == XML_TYPES.UNKNOWN ) {
            throw new IllegalArgumentException("Unknown XML type: " + forXmlFile);
        }
        return getPdfGenerator(xmlType);
    }
    public static PdfGenerator getPdfGenerator(XML_TYPES forXmlType) throws IOException, IllegalArgumentException {
        switch (forXmlType) {
            case OME:
            	return new OmePdfGenerator();
            case OADS:
            	return new OadsPdfGenerator();
            default:
                throw new IllegalArgumentException("Unknown XML type: " + forXmlType);
        }
    }
    
    public void createPdf(String expocode) throws IllegalArgumentException, IOException;
    public void createPdf(String expocode, File xmlFile, File outputPdfFile, File xslFile) throws IllegalArgumentException, IOException;
}
