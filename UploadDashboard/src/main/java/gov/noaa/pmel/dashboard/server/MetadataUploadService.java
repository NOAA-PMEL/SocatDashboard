package gov.noaa.pmel.dashboard.server;

import gov.noaa.pmel.dashboard.actions.PdfGenerator;
import gov.noaa.pmel.dashboard.handlers.DataFileHandler;
import gov.noaa.pmel.dashboard.handlers.DatabaseRequestHandler;
import gov.noaa.pmel.dashboard.handlers.DsgNcFileHandler;
import gov.noaa.pmel.dashboard.handlers.MetadataFileHandler;
import gov.noaa.pmel.dashboard.metadata.CdiacOmeMetadata;
import gov.noaa.pmel.dashboard.metadata.DashboardOmeMetadata;
import gov.noaa.pmel.dashboard.metadata.OadsOmeMetadata;
import gov.noaa.pmel.dashboard.metadata.OmeMetadataInterface;
import gov.noaa.pmel.dashboard.qc.QCEvent;
import gov.noaa.pmel.dashboard.shared.DashboardDataset;
import gov.noaa.pmel.dashboard.shared.DashboardMetadata;
import gov.noaa.pmel.dashboard.shared.DashboardUtils;
import gov.noaa.pmel.dashboard.shared.DatasetQCStatus;
import gov.noaa.pmel.oads.util.StringUtils;
import gov.noaa.pmel.tws.util.ApplicationConfiguration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.tomcat.util.http.fileupload.FileItem;
import org.apache.tomcat.util.http.fileupload.disk.DiskFileItemFactory;
import org.apache.tomcat.util.http.fileupload.servlet.ServletFileUpload;
import org.jdom2.Document;
import org.jdom2.Element;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Service to receive the uploaded metadata file from the client
 *
 * @author Karl Smith
 */
public class MetadataUploadService extends CommonServiceBase {

    private static final long serialVersionUID = 3482482593306147686L;

    private static final Logger logger = LogManager.getLogger(MetadataUploadService.class);
    		
    private ServletFileUpload metadataUpload;

	public static final String X_TYPE_CDIAC = "CDIAC";
	public static final String X_TYPE_OAP = "OAP";
    
    public MetadataUploadService() {
        File servletTmpDir;
        try {
            // Get the temporary directory used by the servlet
            servletTmpDir = (File) getServletContext().getAttribute(
                    "javax.servlet.context.tempdir");
        } catch ( Exception ex ) {
            // Just use the default system temp dir (less secure)
            servletTmpDir = null;
        }
        // Create a disk file item factory for processing requests
        DiskFileItemFactory factory = new DiskFileItemFactory();
        if ( servletTmpDir != null ) {
            // Use the temporary directory for the servlet for large files
            factory.setRepository(servletTmpDir);
        }
        // Create the file uploader using this factory
        metadataUpload = new ServletFileUpload(factory);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Verify the post has the correct encoding
        if ( !ServletFileUpload.isMultipartContent(request) ) {
            sendErrMsg(response, "Invalid request contents format for this service.");
            return;
        }

        List<String> errorMsgs = new ArrayList<String>();
        
        // Get the contents from the post request
        String username = null;
        try {
            username = DashboardServerUtils.cleanUsername(request.getUserPrincipal().getName().trim());
        } catch ( Exception ex ) {
            // leave username null for error message later
        }

        // Get the contents from the post request
        String datasetIds = null;
        String uploadTimestamp = null;
        String omeIndicator = null;
        String xmlFlavor = null;
        FileItem metadataItem = null;
        try {
            Map<String,List<FileItem>> paramMap = metadataUpload.parseParameterMap(request);
            try {
                List<FileItem> itemList;

                itemList = paramMap.get("datasetids");
                if ( (itemList != null) && (itemList.size() == 1) ) {
                    datasetIds = itemList.get(0).getString();
                }

                itemList = paramMap.get("timestamp");
                if ( (itemList != null) && (itemList.size() == 1) ) {
                    uploadTimestamp = itemList.get(0).getString();
                }

                itemList = paramMap.get("ometoken");
                if ( (itemList != null) && (itemList.size() == 1) ) {
                    omeIndicator = itemList.get(0).getString();
                }

                itemList = paramMap.get("xmltoken");
                if ( (itemList != null) && (itemList.size() == 1) ) {
                    xmlFlavor = itemList.get(0).getString();
                }

                itemList = paramMap.get("metadataupload");
                if ( (itemList != null) && (itemList.size() == 1) ) {
                    metadataItem = itemList.get(0);
                }

            } finally {
                // Delete everything except for the uploaded metadata file
                for (List<FileItem> itemList : paramMap.values()) {
                    for (FileItem item : itemList) {
                        if ( !item.equals(metadataItem) ) {
                            item.delete();
                        }
                    }
                }
            }
        } catch ( Exception ex ) {
            if ( metadataItem != null )
                metadataItem.delete();
            sendErrMsg(response, "Error processing the request\n" + ex.getMessage());
            return;
        }

        // Verify page contents seem okay
        DashboardConfigStore configStore = DashboardConfigStore.get(true);
        if ( (username == null) || (datasetIds == null) || (uploadTimestamp == null) || (omeIndicator == null) ||
                (metadataItem == null) || (!(omeIndicator.equals("false") || omeIndicator.equals("true"))) ||
                !configStore.validateUser(username) ) {
            if ( metadataItem != null )
                metadataItem.delete();
            sendErrMsg(response, "Invalid request contents for this service.");
            return;
        }
        // Extract the set of dataset ID from the datasetIds String
        TreeSet<String> idSet;
        try {
            idSet = DashboardUtils.decodeStringTreeSet(datasetIds);
            if ( idSet.size() < 1 )
                throw new IllegalArgumentException();
        } catch ( IllegalArgumentException ex ) {
            metadataItem.delete();
            sendErrMsg(response, "Invalid request contents for this service.");
            return;
        }

        boolean isXml = omeIndicator.equals("true");
//        boolean isOmeXml = "OME".equals(xmlFlavor); // XXX TODO: figure this out from the XML!
        String version = configStore.getUploadVersion();

        MetadataFileHandler metadataHandler = configStore.getMetadataFileHandler();
        DataFileHandler dataFileHandler = configStore.getDataFileHandler();
        DatabaseRequestHandler databaseHandler = configStore.getDatabaseRequestHandler();
        DsgNcFileHandler dsgHandler = configStore.getDsgNcFileHandler();

        String uploadFilename;
        String realUploadFilename = DashboardUtils.baseName(metadataItem.getName());
        if ( isXml ) {
            // Save under the PI_OME_FILENAME at this time.
            uploadFilename = DashboardUtils.PI_OME_FILENAME;
        }
        else {
            uploadFilename = DashboardUtils.baseName(metadataItem.getName());
            if ( uploadFilename.equals(DashboardUtils.OME_FILENAME) ||
                    uploadFilename.equals(DashboardUtils.OME_PDF_FILENAME) ||
                    uploadFilename.equals(DashboardUtils.PI_OME_FILENAME) ||
                    uploadFilename.equals(DashboardUtils.PI_OME_PDF_FILENAME) ) {
                metadataItem.delete();
                sendErrMsg(response, "Name of the uploaded file cannot be " +
                        DashboardUtils.OME_FILENAME +
                        " nor " + DashboardUtils.OME_PDF_FILENAME +
                        " nor " + DashboardUtils.PI_OME_FILENAME +
                        " nor " + DashboardUtils.PI_OME_PDF_FILENAME +
                        "\nPlease rename the file and try again.");
            }
        }

        DashboardMetadata metadata = null;
        for (String id : idSet) {
            try {
            	File tmpFile = File.createTempFile("socat_metadata_"+uploadFilename.replaceAll(" ", ".")+".", ".tmp");
            	metadataItem.write(tmpFile);
            	boolean scanFile = ApplicationConfiguration.getProperty("oap.virus.scan", true);
            	if ( scanFile ) {
		            String quarantine = getQuarantineLocation(username);
		            try {
			            VScanner scanner = new VScanner();
			            boolean hasVirus = scanner.scanFile(tmpFile, quarantine);
			            if ( hasVirus ) {
			            	String alertMsg = new StringBuilder()
			            						.append("*** ALERT *** Virus detected in uploaded file ")
			            						.append(uploadFilename)
			            						.append(" : ")
			            						.append(scanner.getVirus())
			            						.toString();
			            						
			            	logger.warn("Exception scanning uploaded data file: " + uploadFilename  // XXX TODO: abort w/ error?
			            				+ " @ " + tmpFile.getPath() + " : " + alertMsg);
			                // Mark as a failed file, and go on to the next
			            	errorMsgs.add(DashboardUtils.INVALID_FILE_HEADER_TAG + " " + uploadFilename);
			                errorMsgs.add(alertMsg);
			                errorMsgs.add("\n");
			                errorMsgs.add(VIRUS_DETECTED);
			                errorMsgs.add(DashboardUtils.END_OF_ERROR_MESSAGE_TAG);
			                try {
				                metadataItem.delete();
			                } catch (Exception ex2) {
			                	if ( !StringUtils.emptyOrNull(quarantine)) {
			                		logger.warn("Failed to delete uploaded file item: " + ex2);
			                	}
			                	
			                }
			                metadataItem.delete();
			                break;
		//	            	throw iax;
			            }
		            } catch (Exception ex) {
		            	logger.warn("Exception scanning uploaded data file: " + uploadFilename  // XXX TODO: abort w/ error?
		            				+ " @ " + tmpFile.getPath() + " : " + ex);
		                // Mark as a failed file, and go on to the next
		                errorMsgs.add(ex.getMessage());
		                try {
			                metadataItem.delete();
		                } catch (Exception ex2) {
		                	if ( !StringUtils.emptyOrNull(quarantine)) {
		                		logger.warn("Failed to delete uploaded file item: " + ex2);
		                	}
		                	
		                }
		                break;
		            }
            	} else {
            		logger.warn("Not scanning uploaded file: " + uploadFilename);
            	}
                
            	Document xdoc = null;
                String xtype;
                try {
					xdoc = DashboardOmeMetadata.readXmlDocument(tmpFile);
                } catch (Exception ex) {
                    StringBuilder sb = new StringBuilder("Exception reading uploaded file ")
                    									.append(realUploadFilename)
                    									.append("\n")
                    									.append(ex.getMessage());
                	throw new IllegalStateException(sb.toString(), ex);
                }
                    Element root = xdoc.getRootElement();
                    String name = root.getName().toLowerCase();
                    switch (name) {
                    	case "x_tags":
                            xtype = X_TYPE_CDIAC;
                            break;
                    	case "oads_metadata":
                    		xtype = X_TYPE_OAP;
                            break;
                    	default:
                    		xtype = name;
                            break;
                    }
                    if ( ! ( xtype.equals(X_TYPE_CDIAC) || xtype.equals(X_TYPE_OAP))) {
                    	throw new IllegalStateException("Unknown XML document type: " + xtype);
                    }

                // Save the metadata document for this cruise
                // XXX TODO: Don't save until validated (eg EXPOCODE) ?
                if ( metadata == null ) {
                    metadata = metadataHandler.saveMetadataFileItem(id, username, uploadTimestamp,
                            uploadFilename, version, tmpFile);
                }
                else {
                    metadata = metadataHandler.copyMetadataFile(id, metadata, true);
                }
                // Update the metadata documents associated with this cruise
                DashboardDataset dataset;
                if ( isXml ) {
                    DashboardOmeMetadata omedata;
                    try {
                        omedata = metadataHandler.getOmeFromFile(metadata);  // TODO: we should use xtype, but not today;
                    } catch ( IllegalArgumentException ex ) {
//                        throw new IllegalArgumentException("Invalid " + (isOmeXml ? "OME" : "SOCAT") + " metadata XML file: " + ex.getMessage());
                        throw new IllegalStateException("Invalid metadata XML file: " + ex.getMessage());
                    }
                    try {
                        boolean isOmeXml = omedata.getOmeMetadata() instanceof CdiacOmeMetadata;
                        PdfGenerator pdfGenerator = configStore.getPdfGenerator(isOmeXml);
                        dataset = processXmlMetadata(id, omedata, dataFileHandler, pdfGenerator);
                    } catch ( IllegalArgumentException ex ) {
                        // Problem with this PI_OME metadata - delete it
                        try {
                            metadataHandler.deleteMetadata(username, id, DashboardUtils.PI_OME_FILENAME);
                            metadataHandler.deleteMetadata(username, id, DashboardUtils.PI_OME_PDF_FILENAME);
                        } catch ( Exception e ) {
                            // Ignore any problems deleting the invalid files
                        }
                        // And just throw the original exception again
                        throw new IllegalStateException(ex);
                    }
                }
                else {
                    dataset = dataFileHandler.addAddlDocTitleToDataset(id, metadata);
                }

                // If the dataset is submitted (possibly even archived), add dataset QC indicating the change
                if ( !Boolean.TRUE.equals(dataset.isEditable()) ) {
                    Date now = new Date();
                    String comment;
                    if ( isXml )
                        comment = "Update of " + xmlFlavor + " XML metadata.  ";
                    else
                        comment = "Update of metadata file \"" + uploadFilename + "\".  ";
                    comment += "Data and WOCE flags were not changed.";
                    String allRegionIds = "G";
                    try {
                        allRegionIds += dsgHandler.updateAllRegionIds(id);
                    } catch ( Exception ex ) {
                        throw new RuntimeException("Unexpect failure to obtain all the region IDs for " +
                                id + ": " + ex.getMessage());
                    }
                    DatasetQCStatus status = dataset.getSubmitStatus();
                    status.setActual(DatasetQCStatus.Status.UPDATED_AWAITING_QC);
                    dataset.setSubmitStatus(status);
                    // Add the update flags to global, then all the regions
                    ArrayList<QCEvent> qcEventList = new ArrayList<>(allRegionIds.length());
                    for (int k = 0; k < allRegionIds.length(); k++) {
                        QCEvent qcEvent = new QCEvent();
                        qcEvent.setDatasetId(id);
                        qcEvent.setFlagValue(status.flagString());
                        qcEvent.setFlagDate(now);
                        qcEvent.setRegionId(allRegionIds.substring(k, k + 1));
                        qcEvent.setVersion(version);
                        qcEvent.setUsername(username);
                        qcEvent.setComment(comment);
                        qcEventList.add(qcEvent);
                    }
                    try {
                        // Add the 'U' QC flags
                        databaseHandler.addDatasetQCEvents(qcEventList);
                        // If archived, reset the archived status so the updated metadata will be archived
                        if ( dataset.getArchiveStatus().equals(DashboardUtils.ARCHIVE_STATUS_ARCHIVED) )
                            dataset.setArchiveStatus(DashboardUtils.ARCHIVE_STATUS_WITH_NEXT_RELEASE);
                        dataFileHandler.saveDatasetInfoToFile(dataset, comment);
                        // Update the DSG files
                        String versionStatus = databaseHandler.getVersionStatus(id);
                        dsgHandler.updateDatasetQCFlagAndVersionStatus(id, status, versionStatus);
                    } catch ( Exception ex ) {
                        // Should not fail. If does, do not delete the file since it is okay;
                        // just record but otherwise ignore the failure.
                        Logger itsLogger = configStore.getLogger();
                        if ( itsLogger != null )
                            itsLogger.error("failed to update QC status after adding metadata " +
                                    uploadFilename + " to " + id + " for " + username + ": " + ex.getMessage());
                    }
                }

            } catch (IllegalArgumentException iax) {
                iax.printStackTrace();
                metadataItem.delete();
            	logger.warn(iax); // XXX wtf?  Need to tell the users something went bad.
            } catch ( Exception ex ) {
            	logger.warn(ex); // XXX wtf?  Need to tell the users something went bad.
                metadataItem.delete();
                sendErrMsg(response, ex.getMessage());
                return;
            }
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("text/html;charset=UTF-8");
		try ( PrintWriter respWriter = response.getWriter(); ) {
			if ( ! errorMsgs.isEmpty()) {
//				respWriter.println(DashboardUtils.INVALID_FILE_HEADER_TAG);
				for ( String msg : errorMsgs) {
					respWriter.println(msg);
				}
//                errorMsgs.add(DashboardUtils.END_OF_ERROR_MESSAGE_TAG);
			} else {
    			respWriter.println(DashboardUtils.SUCCESS_HEADER_TAG);
			}
			response.flushBuffer();
		}
    }

    /**
     * Validates the OME metadata contents, generates the PDF of this metadata, and
     * evaluates the metadata to assign an automated dataset QC.
     *
     * @param id
     *         dataset ID (expocode) associated with this metadata
     * @param metadata
     *         metadata information about this OME metadata
     * @param metadataHandler
     *         metadata file handler to obtain the OME metadata from the metadata information
     * @param dataFileHandler
     *         data file handler to obtain the data file information
     * @param pdfGenerator
     *         handler to generate the PDF from the OME metadata
     *
     * @return the updated dataset information after adding this OME metadata
     *
     * @throws IllegalArgumentException
     *         if the OME metadata is invalid, or if there is a problem generating the PDF from the OME metadata
     */
//    public static DashboardDataset processXmlMetadata(String id, boolean isOmeXml, DashboardMetadata metadata, 
//    		MetadataFileHandler metadataHandler, 
    public static DashboardDataset processXmlMetadata(String id, DashboardOmeMetadata omedata,
            DataFileHandler dataFileHandler, PdfGenerator pdfGenerator) 
        throws IllegalArgumentException {

        // Make sure the contents are valid OME XML
//        DashboardOmeMetadata omedata;
        // This is taken care of in the "getOmeFromFile()" method
//        Class<? extends OmeMetadataInterface> mdClass = null;
//        if ( isOmeXml ) {
//            mdClass = CdiacOmeMetadata.class;
//        } else {
//            mdClass = OadsOmeMetadata.class;
//        }
//            omedata = new DashboardOmeMetadata(mdClass, metadata, mdataFile);
        /* moved up
        try {
            omedata = metadataHandler.getOmeFromFile(metadata);
        } catch ( IllegalArgumentException ex ) {
            throw new IllegalArgumentException("Invalid " + (isOmeXml ? "OME" : "SOCAT") + " metadata XML file: " + ex.getMessage());
        }
        */
        // Generate the PDF from this PI_OME.xml file; this adds the PDF file as a "supplemental document"
        try {
            pdfGenerator.createPdf(id);
        } catch ( Exception ex ) {
            logger.warn("Failed to create PDF from uploaded XML: " + ex.getMessage(),ex); // XXX TODO: better notification
//            throw new IllegalArgumentException("Unable to create the PDF from the OME XML: " + ex.getMessage());
        }
        // "Add" this OME metadata file by assigning the OME timestamp, and get the dataset information
        DashboardDataset dataset = dataFileHandler.addAddlDocTitleToDataset(id, omedata);

        try {
            DatasetQCStatus autoSuggestedQC = omedata.suggestedDatasetStatus(dataset);
            System.out.println("AutoSuggest QC Flag for dataset " + dataset.getDatasetId() + ": " + autoSuggestedQC);
            DatasetQCStatus status = dataset.getSubmitStatus();
            if ( !autoSuggestedQC.getAutoSuggested().equals(status.getAutoSuggested()) ) {
                status.setAutoSuggested(autoSuggestedQC.getAutoSuggested());
                status.addComment(autoSuggestedQC.getComments().get(0));
                dataset.setSubmitStatus(status);
                dataFileHandler.saveDatasetInfoToFile(dataset,
                        "Update of automation-suggested dataset QC flag");
            }
        } catch ( Exception ex ) {
            ex.printStackTrace();
            /*
             * Either there is a problem with the metadata or the code to recommend
             * a dataset QC flag is faulty; whatever the reason, do not make a recommendation,
             * but keep this OME metadata (so squash this exception).
             * 
             * XXX TODO: BUT AT LEAST SAY SOMETHING ABOUT IT!!!
             */
        }
        return dataset;
    }

    /**
     * Returns an error message in the given Response object.
     * The response number is still 200 (SC_OK) so the message goes through cleanly.
     *
     * @param response
     *         write the error message here
     * @param errMsg
     *         error message to return
     *
     * @throws IOException
     *         if writing to the response object throws one
     */
    private void sendErrMsg(HttpServletResponse response, String errMsg) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter respWriter = response.getWriter();
        respWriter.println(errMsg);
        response.flushBuffer();
    }

}
