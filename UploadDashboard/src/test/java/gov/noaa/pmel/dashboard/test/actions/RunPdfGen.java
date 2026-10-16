/**
 * 
 */
package gov.noaa.pmel.dashboard.test.actions;

import java.io.File;
import java.io.FileFilter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.util.Arrays;
import java.util.List;

import gov.noaa.ncei.oads.xml.v_a0_2_2s.OadsMetadataDocumentType;
import gov.noaa.pmel.dashboard.actions.OadsPdfGenerator;
import gov.noaa.pmel.dashboard.actions.OmePdfGenerator;
import gov.noaa.pmel.dashboard.actions.PdfGenerator;
import gov.noaa.pmel.dashboard.actions.PdfGenerator.XML_TYPES;
import gov.noaa.pmel.dashboard.metadata.CdiacOmeMetadata;
import gov.noaa.pmel.oads.xml.a0_2_2.OadsXmlReader;
import gov.noaa.pmel.socatmetadata.SocatMetadata;
import gov.noaa.pmel.socatmetadata.translate.CdiacReader;
import gov.noaa.pmel.tws.util.StringUtils;
import uk.ac.uea.socat.omemetadata.OmeMetadata;

/**
 * @author kamb
 *
 */
public class RunPdfGen {

    static String datasetId;
//    static String oadsXmlFileName;
//    static File oadsXmlFile;
//    static File oadsXmlDir;
    static String xslFileName;
    static File specifiedXslFile;
    static String pdfFileName;
    static File pdfFile;
    static String outputDirPath;
    static File outputDir;
    static boolean recurse = false;
    static boolean backup = true;
    static boolean verbose = false;
//    static OadsPdfGenerator opg;
    
    static final String DS_ID_FLAG = "-i";
    static final String XSL_FLAG = "-x";
    static final String PDF_FLAG = "-p";
    static final String OUTPUT_FLAG = "-o";
    static final String RECURSE_FLAG = "-r";
    static final String VERBOSE_FLAG = "-v";
    static final String DONT_BACKUP_FLAG = "-D";
    
    static final Integer DEFAULT_ERROR_EXIT = new Integer(-1);
    static Integer ERROR_EXIT; {
    	String sysprop = System.getProperty("ERROR_EXIT");
    	if ( sysprop != null ) {
    		try {
    			ERROR_EXIT = new Integer(sysprop);
    		} catch (NumberFormatException nfe) {
    			nfe.printStackTrace();
    			System.exit(-1);
    		}
    		
    	}
    }
    private static final String OADS_XSLT = "oadsfo.xsl";
    private static final String OME_XSLT = "omefo.xsl";
//    private static final String CONFIG_XSL="config/oadsfo.xsl";
    private static final String DASHBOARD_CONTENT = "content/SocatUploadDashboard";
    private static final String RELATIVE_CONFIG_CONTENT = DASHBOARD_CONTENT + "/config"; // + CONFIG_XSL;
//    private static final String RELATIVE_CONTENT_XSL_FILE = DASHBOARD_CONTENT + "/config/"; // + CONFIG_XSL;
    private static String DEFAULT_OADSFO_XSL_FILE = RELATIVE_CONFIG_CONTENT + "/" + OADS_XSLT;
    private static final String OME_PREFIX = "ome_";
    private static final String OADS_PREFIX = "oads_";
    
    static void error(Exception ex, Integer exitCode) {
        System.err.println(ex.getMessage());
        usage(exitCode);
    }
    
    static void log(String msg) {
    	if ( verbose ) {
    		System.out.println(msg);
    	}
    }
    static void usage(Integer exitCode) {
        System.out.println("RunOadsPdfGen [options] <oads_xml_file-or-directory path>");
        System.out.println("    Options:");
        System.out.println("\t-i <dataset_id>\t: expected expocode for the dataset" );
        System.out.println("\t\t\t\t- Will fail if incosistent with XML");
        System.out.println("\t-x [xsl_file]\t: XSL file" );
        System.out.println("\t-p [pdf_file]\t: PDF output file" );
        System.out.println("\t\t\t\t- Default: XML base file name + .pdf");
        System.out.println("\t\t\t\t- Overridden if output directory specified");
        System.out.println("\t-o [output_path]\t: Output directory" );
        System.out.println("\t\t\t\t- Default: Current working directory or path to specified XML file");
        System.out.println("\t-D : Do not create backup of existing pdf" );
        System.out.println("\t-v : Verbose output" );
        System.out.println("\t-r : Recurse" );
        if ( exitCode != null ) {
            System.exit(exitCode.intValue());
        }
    }
    private static String getArg(String flag, List<String> argsList) {
        String arg = null;
        if ( argsList.contains(flag)) {
            int aIdx = argsList.indexOf(flag)+1;
            if ( argsList.size() > aIdx ) {
                arg = argsList.get(aIdx);
            }
        }
        return arg;
    }

    private static String getRelatedFileName(String filePath, String suffix) {
        return getRelatedFileName(filePath, suffix, null);
    }
    private static String getRelatedFileName(String filePath, String suffix, String prefix) {
        String dotSuffix = suffix.startsWith(".") ? suffix : "." + suffix;
        String baseName;
        String dirName = filePath.contains(File.separator) ? 
                         filePath.substring(0,filePath.lastIndexOf(File.separatorChar)+1) :
                         "";
        if (StringUtils.emptyOrNull(filePath)) {
            baseName = "generated";
        } else {
            String fileName = filePath.contains(File.separator) ? 
                              filePath.substring(filePath.lastIndexOf(File.separatorChar)+1) :
                              filePath;
            int idx = fileName.lastIndexOf('.');
            baseName = idx > 0 ? fileName.substring(0, idx) : fileName;
        }
        if ( ! StringUtils.emptyOrNull(prefix)) {
            baseName = prefix + baseName;
        }
        String relatedName = baseName + dotSuffix;
        return dirName + relatedName;
    }
    
    static void missingArg(String arg) throws Exception {
    	throw new IllegalArgumentException("Missing argument for " + arg + ".");
    }
    
    static int parseArgs(String[] args) throws Exception {
        if ( args.length < 1 || args[0].isEmpty()) {
        	throw new IllegalArgumentException("Missing metadata file name.");
        }
//        oadsXmlFileName = args[args.length-1];
//        oadsXmlFile = new File(oadsXmlFileName);
//        if ( !oadsXmlFile.exists()) {
//        	throw new FileNotFoundException("File not found: " + oadsXmlFileName);
//        }
        int checkLen = args.length;
        int idx = 0;
        boolean breakOut = false;
    	for (int i=0; i < checkLen && !breakOut; i++) {
    		String arg = args[i];
            switch (arg) {
                case DS_ID_FLAG:
                    if ( ++i >= checkLen ) missingArg(arg);
                    datasetId = args[i];
                	break;
                case XSL_FLAG:
                    if ( ++i >= checkLen ) missingArg(arg);
                    xslFileName = args[i];
                	break;
//                case PDF_FLAG:
//                    if ( ++i >= checkLen ) missingArg(arg);
//                    pdfFileName = args[i];
//                	break;
                case OUTPUT_FLAG:
                    if ( ++i >= checkLen ) missingArg(arg);
                    outputDirPath = args[i];
                	break;
                case RECURSE_FLAG:
                    recurse = true;
                	break;
                case VERBOSE_FLAG:
                    verbose = true;
                	break;
                case DONT_BACKUP_FLAG:
                	backup = false;
                	break;
            	default:
                    idx = i;
                    breakOut = true;
            }
    	}
        return idx;
    }
    
    static File getXslFile(XML_TYPES xmlType) throws FileNotFoundException {
        File xslFile = null;
        if ( specifiedXslFile != null || !StringUtils.emptyOrNull(xslFileName)) {
        	xslFile = specifiedXslFile = new File(xslFileName);
        } else {
            String fileName = xmlType == XML_TYPES.OADS ? OADS_XSLT : OME_XSLT;
        	String base = System.getProperty("CATALINA_BASE");
        	if ( !StringUtils.emptyOrNull(base)) {
        		xslFile = new File(base+"/"+RELATIVE_CONFIG_CONTENT + "/" + fileName);
        	} else {
            	xslFile = new File(RELATIVE_CONFIG_CONTENT + "/" + fileName);
        	}
        }
        System.out.println("Using XSL file: "+ xslFile);
        if ( ! xslFile.exists()) {
        	throw new FileNotFoundException("XSL file not found: " + xslFile);
        }
    	return xslFile;
    }
    static void generalSetup() throws Exception {
        if ( ! StringUtils.emptyOrNull(outputDirPath)) {
        	outputDir = new File(outputDirPath);
            if ( !outputDir.exists() || !outputDir.isDirectory()) {
            	throw new IllegalArgumentException("Output directory not found: " + outputDir);
            }
        }
    }
    
    static File[] getFiles(File dir) {
		File[] files =
			dir.listFiles(new FileFilter() {
    			@Override
    			public boolean accept(File file) {
                    return file.isDirectory() || file.getName().toLowerCase().endsWith(".xml");
    			}
    		});
        return files;
    }
    static void multiprocess(File file) {
        if ( !file.exists()) {
        	System.err.println("Warning: file not found: " + file);
            return;
        }
        if ( file.isDirectory()) {
        	if ( recurse ) {
        		processFiles(getFiles(file));
        	} else {
        		System.err.println("Recursion not specified. Skipping diretory :" + file);
        	}
        } else {
        	processFile(file);
        }
    }
    static void processFiles(File[] files) {
    	for (File file : files) {
            multiprocess(file);
    	}
    }
    static void processFiles(String[] fileNames) {
        for (String fileName : fileNames) {
        	File file = new File(fileName);
            multiprocess(file);
        }
    }
    static void processDir(File xmlDir) {
        if ( xmlDir.exists() && xmlDir.isDirectory()) {
    		processFiles(getFiles(xmlDir));
        } else {
        	System.err.println("Warning: directory not found: " + xmlDir);
        }
    }
    static void processFile(File xmlFile) {
        try {
            XML_TYPES xmlType = PdfGenerator.xmlTypeOf(xmlFile);
            System.out.println("Processing " + xmlType.name() + " file " + xmlFile);
            long t0 = System.currentTimeMillis();
            File thisPdfFile = getPdfFile(xmlFile);
            System.out.println("Writing PDF to " + thisPdfFile.getAbsolutePath());
            if ( backup && thisPdfFile.exists()) {
                final String pdfFileName = thisPdfFile.getName();
                log("Backing up: " + thisPdfFile);
                log("parent:"+ thisPdfFile.getParentFile());
                File parent = thisPdfFile.getParentFile();
                if ( parent == null ) {
                    String filePath = thisPdfFile.getAbsolutePath();
                    String parentPath = filePath.substring(0, filePath.lastIndexOf("/"));
                    log("absolute:"+ thisPdfFile.getAbsolutePath());
                    parent = new File(parentPath);
                }
            	String[] names = parent.list(new FilenameFilter() {
					@Override
					public boolean accept(File dir, String name) {
                        log("Accept file: " + name);
                        boolean accept = name.startsWith(thisPdfFile.getName());
                        log("Accept : " + accept);
						return accept;
					}
				});
                String idx = String.valueOf(names.length);
                thisPdfFile.renameTo(new File(thisPdfFile.getParentFile(), pdfFileName+"."+idx));
            }
            String expocode = null;
            if ( xmlType == XML_TYPES.OADS ) {
                OadsMetadataDocumentType doc = OadsXmlReader.read(xmlFile);
                List<String>expos = doc.getExpocodes();
                if ( expos == null ) {
    //            	if ( doc.getDataSubmitter() == null ) {
    //            		System.err.println("Warning: Skipping file that does not appear to be OCADS XML : " + xmlFile);
    //                    return;
    //            	}
                    System.err.println("Warning: no EXPOCODE found for XML file: " + xmlFile);
                    expocode = "N/A";
                } else {
                    String comma = "";
                    for ( String expo : expos ) {
                    	expocode += comma + expo;
                    	comma = ", ";
                    }
                }
            } else {
            	 SocatMetadata socit = new CdiacReader(new FileReader(xmlFile)).createSocatMetadata();
                 expocode = socit.getMiscInfo().getDatasetId();
            }
            File xslFile = getXslFile(xmlType);
            PdfGenerator pdg = PdfGenerator.getPdfGenerator(xmlType);
            pdg.createPdf(expocode, xmlFile, thisPdfFile, xslFile);
            long t1 = System.currentTimeMillis();
            System.out.println("Processing took " + ((double)(t1-t0))/1000 + "s");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new IllegalStateException("Error generating PDF for file: " + xmlFile, ex);
        }
    }
    
    private static File getPdfFile(File xmlFile) throws Exception {
        if ( pdfFile != null ) return pdfFile;
        String pdfName;
        File outDir = getOutputDir(xmlFile);
        String fname = xmlFile.getName();
        int extIdx = fname.toLowerCase().lastIndexOf(".xml");
        if ( extIdx < 0 ) {
            pdfName = fname + ".pdf";
        } else {
        	pdfName = fname.substring(0, extIdx) + ".pdf";
        }
        return new File(outDir, pdfName);
    }
    
    private static File getOutputDir(File xmlFile) throws Exception {
        if ( outputDir != null ) return outputDir;
        return xmlFile.getParentFile();
    }
    
    /**
     * @param args
     */
    public static void main(String[] args) {
        
        int fileIdx = 0;
        try {
            fileIdx = parseArgs(args);
            generalSetup();
        } catch (Exception ex) {
        	error(ex, ERROR_EXIT);
        }
        try {
            File firstFile = new File(args[fileIdx]);
            if ( !firstFile.exists()) {
            	throw new FileNotFoundException("File not found: " + firstFile);
            }
            if ( firstFile.isDirectory()) {
                processDir(firstFile);
            } else if ( args.length > fileIdx + 1 ) { // multiple files
                List<String> argsList = Arrays.asList(args);
                argsList = argsList.subList(fileIdx, argsList.size()-1);
                processFiles(argsList.toArray(new String[argsList.size()]));
            } else { // single file
                processFile(firstFile);
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
            System.exit(-2);
        }
    }
    

    /* main() arg parsing
        oadsXmlFileName = args[args.length-1];
        oadsXmlFile = new File(oadsXmlFileName);
        if ( !oadsXmlFile.exists()) {
            System.err.println(oadsXmlFile.getAbsolutePath() + " NOT FOUND.");
            usage(-1);
        }
        
        List<String> argsList = new ArrayList<>(Arrays.asList(args));
        argsList.remove(argsList.size()-1); // remove oads_xml_file
        int dsIdx = argsList.indexOf(DS_ID_FLAG);
        if ( dsIdx < 0 ) {
            System.err.println("Missing dataset Id flag.");
            usage(-2);
        }
        if ( argsList.size() < dsIdx+1 || (datasetId = argsList.get(dsIdx+1)).startsWith("-")) {
            System.err.println("Missing dataset Id.");
            usage(-2);
        }
        if ( args.length > 2) {
            int oIdx = argsList.indexOf(OME_FLAG);
            if ( oIdx >= 0 ) {
                if ( argsList.size() > oIdx+1 && !(omeXmlFileName = argsList.get(oIdx+1)).startsWith("-")) {
                    omeXmlFileName = argsList.get(oIdx+1);
                    omeXmlFile = new File(omeXmlFileName);
                    doOme = true;
                } else {
                    usage(2);
                }
            }
            int pIdx = argsList.indexOf(PDF_FLAG);
            if ( pIdx >= 0 ) {
                if ( argsList.size() > pIdx+1 && !(pdfFileName = argsList.get(pIdx+1)).startsWith("-")) {
                    pdfFileName = argsList.get(pIdx+1);
                } else {
                    pdfFileName = getRelatedFileName(oadsXmlFileName, ".pdf");
                }
                pdfFile = new File(pdfFileName);
                doPdf = true;
            }
            int sIdx = argsList.indexOf(SDI_FLAG);
            if ( sIdx >= 0 ) {
                if ( argsList.size() > sIdx+1 && !(sdiFileName = argsList.get(sIdx+1)).startsWith("-")) {
                    sdiFileName = argsList.get(sIdx+1);
                } else {
                    sdiFileName = getRelatedFileName(oadsXmlFileName, ".sdi");
                }
                sdiFile = new File(sdiFileName);
                doSdi = true;
            }
        }
     */
    /* main()
        try {
            OadsMetadataDocumentType doc = OadsXmlReader.read(oadsXmlFile);
            OadsOmeMetadata oadsMetadata = new OadsOmeMetadata();
            oadsMetadata.read(datasetId, oadsXmlFile);
            OadsSocatUtils osu = new OadsSocatUtils(oadsMetadata);
            SocatMetadata oadsSdi = osu.createSocatMetadata();
            try {
                DatasetQCStatus oadsStatus = OadsUtils.suggestDatasetQCFlag(doc, oadsSdi, null);
//                DatasetQCStatus oadsStatus = OadsUtils.suggestDatasetQCFlag(oadsSdi, null);
                System.out.println("OADS autoQC status: " + oadsStatus);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
//            if ( doSdi ) {
//                System.out.println("Writing SDI to " + sdiFile.getAbsolutePath());
//                try ( FileWriter out = new FileWriter(sdiFile)) {
//                    out.write(oadsSdi.toString());
//                    out.flush();
//                } catch (Exception ex) {
//                    ex.printStackTrace();
//                }
//            }
            if ( doPdf ) {
            }
            if ( doOme ) {
                System.out.println("Testing OME file " + omeXmlFile);
                try ( FileReader omeReader = new FileReader(omeXmlFile); ) {
                    SocatMetadata omeSdi = OmeUtils.createSdiMetadataFromCdiacOme(omeReader, null, null);
                }
                
                // ...
                if ( doPdf ) {
                    // get OME pdf name
                    // ...
                }
                if ( doSdi ) {
                    // ...
                }
            }
//            DashboardDatasetData dd2 = DashboardConfigStore.get(false)
//                                        .getDataFileHandler()
//                                        .assignDatasetDataFromInput(null, dataReader2,  dataFileFormat,
//                                                                    "me", 0, 10);
////            DatasetQCStatus status = OadsUtils.suggestDatasetQCFlag(doc, sdi, ddd, cdr);
//            System.out.println("OADS Status: "+ oadsStatus);
////            if ( !omeStatus.equals(oadsStatus) ) {
////                System.out.println("***** OmeUtils and Oads QC Status differ! ");
////            }
////            if ( !omeOadsStatus.equals(oadsStatus) ) {
////                System.out.println("***** OmeOadsUtils and Oads QC Status differ! ");
////            }
     */
}
