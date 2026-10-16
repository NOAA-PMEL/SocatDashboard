/**
 * 
 */
package gov.noaa.pmel.dashboard.test.actions;

import org.apache.fop.apps.FopFactory;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXResult;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.apache.fop.apps.FOUserAgent;
import org.apache.fop.apps.Fop;
import org.apache.fop.apps.MimeConstants;

import net.sf.saxon.TransformerFactoryImpl;

/**
 * 
 */
public class Oads2pdf {

	static void usage() {
		System.out.println("usage: oads2pdf [options] <oads_metadata_xml_file>");
		System.out.println("  options:");
		System.out.println("      -x : XSLT file (required if not using ./oadsfo.xsl)");
		System.out.println("      -e : expocode (if different from the xml file name)");
		System.out.println("           oap_metadata_EXPOCODE.xml files will also be recognized.");
		System.out.println("      -p : PDF output file name, if to be different from xml filename with \"xml\" replaced \"pdf\"");
	}
	
	private static final String expocodeFlag = "-e";
//	private static final String xmlMetadataFlag = "-f";
	private static final String pdfOutputFileFlag = "-p";
	private static final String xsltFileFlag = "-x";
	private static final String dumpFoFlag = "-F";
	
	private File xmlMetadataFile;
	private File pdfOutputFile;
	private File xsltFile;
	private String expocode;
    private boolean dumpFo = false;  // use -F flag

	private void parseArgs(String[] args) {
		List<String> argsList = Arrays.asList(args);
		if (argsList.isEmpty()) {
			throw new IllegalArgumentException("No OADS XML metadata file specified");
		}
		String xmlFileName = argsList.get(argsList.size()-1);
		xmlFileName = expandFileName(xmlFileName);
		xmlMetadataFile = new File(xmlFileName);
		xmlFileName = xmlMetadataFile.getName();
//		if ( argsList.contains(xmlMetadataFlag)) {
//			xmlMetadataFile = new File(argsList.get(argsList.indexOf(xmlMetadataFlag)+1));
//		} else {
//			throw new IllegalArgumentException("No OADS XML metadata file specified");
//		}
		if ( argsList.contains(pdfOutputFileFlag)) {
			int indx = argsList.indexOf(pdfOutputFileFlag);
			pdfOutputFile = new File(argsList.get(indx+1));
		} else {
			String pdfFileName = xmlMetadataFile.getName();
			pdfFileName = pdfFileName.substring(0, pdfFileName.lastIndexOf('.'))+".pdf";
			pdfOutputFile = new File(xmlMetadataFile.getParentFile(), pdfFileName);
		}
		if ( argsList.contains(xsltFileFlag)) {
			xsltFile = new File(argsList.get(argsList.indexOf(xsltFileFlag)+1));
		} else {
			xsltFile = new File("oadsfo.xsl");
			if ( ! xsltFile.exists() ) { // try another spot
				xsltFile = new File("config/oadsfo.xsl");
				if ( ! xsltFile.exists() ) { // try another spot
					throw new IllegalArgumentException("oadsfo.xsl not found.  You must specify the xsl file using -x");
				}
			}
		}
		if ( argsList.contains(expocodeFlag)) {
			expocode = argsList.get(argsList.indexOf(expocodeFlag)+1);
		} else {
			if ( xmlFileName.startsWith("oap_metadata_")) {
				expocode = xmlFileName.substring("oap_metadata_".length());
				expocode = expocode.substring(0, expocode.indexOf('.'));
			} else {
				expocode = xmlFileName.substring(0, xmlFileName.lastIndexOf('.'));
			}
		}
		dumpFo = argsList.contains(dumpFoFlag);
		if ( xmlMetadataFile.getName().equals(xsltFile.getName())) {
			throw new IllegalStateException("xml file and xslt file are the same.");
		}
	}

    private String expandFileName(String xmlFileName) {
    	if ( !xmlFileName.startsWith("~")) return xmlFileName;
    	File userHome = new File(System.getProperty("user.home"));
    	String home = xmlFileName.startsWith("~/") ? 
    					userHome.getAbsolutePath() : 
    					userHome.getParentFile().getAbsolutePath()+"/";
    	String absolutePath = xmlFileName.replaceFirst("^~", home);
    	return absolutePath;
	}

	/**
     * @param args
     */
    public static void main(String[] args) {
    	Oads2pdf o2p = new Oads2pdf();
    	try {
	    	o2p.parseArgs(args);
	        o2p.doit();
    	} catch (Exception ex) {
    		System.out.println(ex);
    		ex.printStackTrace();
    		usage();
    	}
    }
    
	private static final String DEFAULT_XSLT_FILE = "oadsfo.xsl";
    
    // This from OadsPdfGenerator, 
    // minus stuff that needs the whole system to be stood up.
    public void doit() throws IOException {
		FopFactory fopFactory = null;
		TransformerFactory transFactory;
        try ( BufferedOutputStream pdfOut = new BufferedOutputStream(new FileOutputStream(pdfOutputFile)); ) {
            // Get the Fop for converting XSL-FORMAT into PDF to be written to the PDF output stream
            System.out.println(xmlMetadataFile +" => " + pdfOutputFile);
            System.out.println("Using XSLT: " + xsltFile.getPath());
            FOUserAgent foUserAgent;
            try {
            	if ( xsltFile != null ) {
            		fopFactory = FopFactory.newInstance(xsltFile.toURI());
            	} else {
            		throw new IllegalStateException("Youre out of luck.");
            	}
                				
            } catch ( Throwable ex ) {
                throw new IOException("Unable to create the FopFactory: " + ex.getMessage());
            }
            try {
                foUserAgent = fopFactory.newFOUserAgent();
                foUserAgent.setTitle(expocode.toUpperCase() + " OADS Metadata");
            } catch ( Throwable ex ) {
                throw new IOException("Unable to create the FOUserAgent: " + ex.getMessage());
            }
            Fop fop;
            try {
                fop = foUserAgent.newFop(MimeConstants.MIME_PDF, pdfOut);
            } catch ( Throwable ex ) {
                throw new IOException("Unable to create the Fop: " + ex.getMessage());
            }
            // Get the Transformer to convert the PI_OME.xml to XSL-FORMAT using the omefo.xsl stylesheet
            StreamSource src = new StreamSource(xmlMetadataFile);
            Transformer transformer;
            try {        
                if ( xsltFile != null && !xsltFile.canRead() )
                    throw new IllegalArgumentException("Cannot read XSL file: " + xsltFile.getPath());
                try {
//                    transFactory = TransformerFactory.newInstance();
                	  transFactory = new net.sf.saxon.TransformerFactoryImpl();
                } catch ( Throwable ex ) {
                    throw new IOException("Unable to create the TransformerFactory: " + ex.getMessage());
                }
                InputStream xsltStream = null;
                if ( xsltFile != null ) {
                	xsltStream = new FileInputStream(xsltFile);
                } else {
            		xsltStream = getClass().getResourceAsStream(DEFAULT_XSLT_FILE);
                }
                transformer = transFactory.newTransformer(new StreamSource(xsltStream));
//                gov.noaa.pmel.tws.util.JWhich.which(transformer.getClass().getName());
            } catch ( Throwable ex ) {
                throw new IOException("Unable to create the Tranformer: " + ex.getMessage());
            }
            transformer.setParameter("versionParam", "2.0");
            // Create the Transformer output to go to the Fop input
            SAXResult res;
            try {
                res = new SAXResult(fop.getDefaultHandler());
            } catch ( Throwable ex ) {
                throw new IOException("Unable to get the default fop handler: " + ex.getMessage());
            }
            // Perform the transform, which then triggers the Fop to generate the PDF
            try {
                if ( dumpFo ) {
                    dumpMoFo(xmlMetadataFile, xsltFile);
                }
                transformer.transform(src, res);
            } catch ( Throwable ex ) {
                dumpMoFo(xmlMetadataFile, xsltFile);
                throw new IOException("Unable to to transform: " + ex.getMessage(), ex);
            }
        } catch ( Exception ex ) {
        	ex.printStackTrace();
            dumpMoFo(xmlMetadataFile, xsltFile);
//            if ( xmlFile.exists()) {
//                xmlFile.delete();
//            }
            throw new IOException("Cannot create a new PDF for the PI-provided OME: " + ex.getMessage());
        }
    }
    public void doitWrong() {
    	// This copied from TestFoPdf, wich assumes you have an ouptuted fo.xml
    	// Like is produced from Oxygen.  Should be able to be adapted, but whatever
    	//
//     try ( OutputStream out = new BufferedOutputStream(new FileOutputStream(pdfFile)); ){
//         // Step 1: Construct a FopFactory by specifying a reference to the configuration file
//         // (reuse if you plan to render multiple documents!)
//         FopFactory fopFactory = FopFactory.newInstance(new URI("file://Users/kamb/workspace/socat.PMEL/dev_content/content/SocatUploadDashboard/config"));
//    
//         // Step 2: Set up output stream.
//         // Note: Using BufferedOutputStream for performance reasons (helpful with FileOutputStreams).
//         
//    
//             // Step 3: Construct fop with desired output format
//             Fop fop = fopFactory.newFop(MimeConstants.MIME_PDF, out);
//    
//             // Step 4: Setup JAXP using identity transformer
//             TransformerFactory factory = TransformerFactory.newInstance();
//             Transformer transformer = factory.newTransformer(); // identity transformer
//    
//             // Step 5: Setup input and output for XSLT transformation
//             // Setup input stream
//             Source src = new StreamSource(foFile);
//    
//             // Resulting SAX events (the generated FO) must be piped through to FOP
//             Result res = new SAXResult(fop.getDefaultHandler());
//    
//             // Step 6: Start XSLT transformation and FOP processing
//             transformer.transform(src, res);
//         } catch (Exception ex) {
//             ex.printStackTrace();
//             System.out.println(ex.getCause());
//         }
    }

    private static void dumpMoFo(File xmlFile, File xsltFile) {
        String outFileName = xmlFile.getName().replace(".xml", "_fo.xml");
        File outFile = new File(xmlFile.getParent(), outFileName);
        System.out.println("using XSL file " + xsltFile.getAbsolutePath() + 
                           " to output FO file " + outFile.getAbsolutePath());
        try ( InputStream inXml = new FileInputStream(xmlFile);
              OutputStream outXfrm = new FileOutputStream(outFile); ) {
            TransformerFactory xfrmFactory = TransformerFactory.newInstance();
            Transformer xfrm = xfrmFactory.newTransformer(new StreamSource(xsltFile));
            xfrm.setParameter("versionParam", "2.0");
            // JWhich.which(xfrm.getClass().getName());
            xfrm.transform(new StreamSource(inXml), new StreamResult(outXfrm));
        } catch (Exception ex) {
            System.out.println("Exception outputting FO file.");
            ex.printStackTrace();
        }
    }

}
