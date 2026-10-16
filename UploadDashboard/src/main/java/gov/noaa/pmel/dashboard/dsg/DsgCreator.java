/**
 * 
 */
package gov.noaa.pmel.dashboard.dsg;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

import org.apache.logging.log4j.Logger;

import gov.noaa.pmel.dashboard.actions.DatasetChecker;
import gov.noaa.pmel.dashboard.datatype.KnownDataTypes;
import gov.noaa.pmel.dashboard.handlers.DataFileHandler;
import gov.noaa.pmel.dashboard.handlers.DatabaseRequestHandler;
import gov.noaa.pmel.dashboard.handlers.DsgNcFileHandler;
import gov.noaa.pmel.dashboard.handlers.MetadataFileHandler;
import gov.noaa.pmel.dashboard.metadata.DashboardOmeMetadata;
import gov.noaa.pmel.dashboard.server.DashboardConfigStore;
import gov.noaa.pmel.dashboard.shared.DashboardDatasetData;
import gov.noaa.pmel.dashboard.shared.DashboardMetadata;
import gov.noaa.pmel.dashboard.shared.DashboardUtils;
import ucar.ma2.InvalidRangeException;

/**
 * 
 */
public class DsgCreator {

    
	void createFileDsg(File parentDir, String dsgFilename) 
			throws IllegalArgumentException, IOException, InvalidRangeException 
	{
		DsgNcFile dsgFile = new DsgNcFile(parentDir, dsgFilename);
        
		dsgFile.createFromFileData(null, null, null);
	}
	DashboardConfigStore store;
    String expocode;
    String dsgFilename;
    String metadata_filename;
    DsgMetadata dsgMetadata;
    StdUserDataArray stdUserData;
    KnownDataTypes dataTypes;
    
    DataFileHandler dataHandler;
    MetadataFileHandler metadataHandler;
    DatasetChecker datasetChecker;
//    CheckerMessageHandler messageHandler;
    DsgNcFileHandler dsgHandler;
    DatabaseRequestHandler databaseHandler;
//    ArchiveFilesBundler filesBundler;
    KnownDataTypes fileMetadataTypes;
    KnownDataTypes fileDataTypes;
    String version;
    Logger itsLogger;
		
    public DsgCreator() {
    	
    }
    
	void createUserDsg()
			throws IllegalArgumentException, IOException, InvalidRangeException 
	{
        System.out.println("Creating DsgFile " + dsgFilename + 
        					" for expocode " + dsgMetadata.getDatasetId());
			KnownDataTypes knownDataTypes = store.getKnownDataFileTypes();
			DashboardDatasetData ddd = store.getDataFileHandler().getDatasetDataFromFiles(expocode);
            DashboardMetadata db_metadata = store.getMetadataFileHandler().getMetadataInfo(expocode, metadata_filename);
            DashboardOmeMetadata omeMData = store.getMetadataFileHandler().getOmeFromFile(db_metadata);
            DsgMetadata dsgMData = omeMData.createDsgMetadata(store.getKnownMetadataTypes());
            StdUserDataArray userStdData = store.getDashboardDatasetChecker().standardizeDataset(ddd, dsgMData);
//		DsgNcFile dsgFile = new DsgNcFile(parentDir, dsgFilename);
//		dsgFile.createFromUserData(dsgMetadata, stdUserData, dataTypes);
        
	}
    
    DsgCreator(String expocode, String metadata_filename, String dsgOutputNcFilePath) {
        try {
            this.expocode = expocode;
            this.metadata_filename = metadata_filename;
            this.dsgFilename = dsgOutputNcFilePath;
			store = DashboardConfigStore.get(false);
        } catch (Exception ex) {
        	ex.printStackTrace();
        }
        
    }
	/**
	 * @param args
	 */
	public static void main(String[] args) {
        try {
            if ( System.getProperty("CATALINA_BASE") == null ) {
                System.err.println("CATALINA_BASE environment variable MUST be set to Tomcat root");
                System.err.println("or the path to the directory that has the content directory.");
                System.exit(1);
            }
            System.out.println("Using CATALINA_BASE: " + System.getProperty("CATALINA_BASE"));
            System.setProperty("UPLOAD_DASHBOARD_SERVER_NAME", "SocatUploadDashboard");
            
//            File directory = null;
            if ( args.length < 3 ) {
            	System.err.println("usage: DsgCreate expocode dataset_metadata_filename output_dsg_file ");
                System.exit(2);
            }
            String expocode = args[0];
            String metadata_filename = args[1];
            String file_path = args[2];
//            int lastSlash = file_path.lastIndexOf("/");
//            if ( lastSlash > 0 ) {
//                String dirPath = file_path.substring(0, lastSlash);
//                filename = file_path.substring(lastSlash+1);
//                directory = new File(dirPath);
//            } else {
//            	filename = file_path;
//            }
            DsgCreator creator = new DsgCreator(expocode, metadata_filename, file_path);
            creator.createUserDsg();
			
		} catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}
	}
    
	public void submitDatasetsCreate(Collection<String> idsSet) {
        ArrayList<String> errorMsgs = new ArrayList<String>();
        for (String datasetId : idsSet) {
            // Get the dataset with data since almost always submitting for QC
            DashboardDatasetData dataset = dataHandler.getDatasetDataFromFiles(datasetId, 0, -1);
            if ( dataset == null )
                throw new IllegalArgumentException("Unknown dataset " + datasetId);

            boolean changed = false;
            String commitMsg = "Dataset " + datasetId;

            if ( Boolean.TRUE.equals(dataset.isEditable()) ) {
                try {
                    // Get the OME metadata for this dataset
                    DashboardMetadata omeInfo = metadataHandler.getMetadataInfo(datasetId, DashboardUtils.OME_FILENAME);
                    if ( !version.equals(omeInfo.getVersion()) ) {
                        omeInfo.setVersion(version);
                        metadataHandler.saveMetadataInfo(omeInfo, "Update metadata version number to " +
                                version + " with submission of " + datasetId, false);
                    }
                    DashboardOmeMetadata omeMData = metadataHandler.getOmeFromFile(omeInfo);
                    // get the DOIs from data file properties; CDIAC OME does save the DOI as such (may be part of citation)
                    omeMData.setDatasetDOI(dataset.getSourceDOI());
                    DsgMetadata dsgMData = omeMData.createDsgMetadata(fileMetadataTypes);

                    // For SOCAT, the version string in the DsgMetadata is the submit version number plus an 'N' or 'U'
                    // depending on whether this dataset is new to this version of SOCAT or an update from a previous
                    // version of SOCAT.  An update within the same version of SOCAT does not change 'N' to 'U'.
                    String versionStatus = databaseHandler.getVersionStatus(datasetId);
                    String datasetQCFlag;
                    if ( versionStatus.isEmpty() ) {
                        versionStatus = version + "N";
                        datasetQCFlag = "N";
                    }
                    else if ( "U".equals(versionStatus.substring(versionStatus.length() - 1)) ) {
                        versionStatus = version + "U";
                        datasetQCFlag = "U";
                    }
                    else {
                        long newVersion;
                        try {
                            newVersion = Math.round(Double.parseDouble(version) * 10.0);
                        } catch ( NumberFormatException ex ) {
                            throw new RuntimeException("Unexpected non-numeric new version number '" + version + "'");
                        }
                        String oldNum = versionStatus.substring(0, versionStatus.length() - 1);
                        long oldVersion;
                        try {
                            oldVersion = Math.round(Double.parseDouble(oldNum) * 10.0);
                        } catch ( NumberFormatException ex ) {
                            throw new RuntimeException("Unexpected non-numeric old version number '" + oldNum + "'");
                        }
                        if ( newVersion > oldVersion ) {
                            versionStatus = version + "U";
                            datasetQCFlag = "U";
                        }
                        else {
                            versionStatus = version + "N";
                            datasetQCFlag = "N";
                        }
                    }
                    dsgMData.setVersion(versionStatus);
                    dsgMData.setDatasetQCFlag(datasetQCFlag);

                    // Standardize the data and perform the automated data checks.
                    // Saves the messages from the standardization and automated data checks.
                    // Assigns dataCheckStatus, numErrorRows, numWarnRows, checkerFlags, and userFlags in dataset
                    StdUserDataArray userStdData = datasetChecker.standardizeDataset(dataset, dsgMData);
                    if ( DashboardUtils.CHECK_STATUS_UNACCEPTABLE.equals(dataset.getDataCheckStatus()) ) {
                        errorMsgs.add(datasetId + ": unacceptable; check data check error messages " +
                                "(missing lon/lat/time or uninterpretable values)");
                        continue;
                    }
                    try {
						// create lonlat.txt file if necessary
						File dest = metadataHandler.getMetadataFile(datasetId, "lonlat.txt");
						metadataHandler.saveLocationsFile(dataset, userStdData, dest);
		            } catch (Exception ex) {
                    	itsLogger.warn(ex,ex);
                    }

                    // Add the automated data checker data QC flags to the appropriate data QC columns
                    userStdData.addAutomatedDataQC();

                    // Generate the NetCDF DSG file, enhanced by Ferret
                    if ( itsLogger != null )
                        itsLogger.debug("Generating the full-data DSG file for " + datasetId);
                    dsgHandler.saveDatasetDsg(dsgMData, userStdData);

                    // Generate the decimated-data DSG file from the full-data DSG file
                    if ( itsLogger != null )
                        itsLogger.debug("Generating the decimated-data DSG file for " + datasetId);
//                    try {
	                    dsgHandler.decimateDatasetDsg(datasetId);
//					} catch (Exception e) {
//						if ( ignoreErrors ) {
//							itsLogger.warn(e);
//						} else {
//							throw e;
//						}
//					}
                } catch ( Exception ex ) {
                	itsLogger.info(datasetId + ": unacceptable; " + ex.getMessage());
                    errorMsgs.add(datasetId + ": unacceptable; " + ex.getMessage());
                    continue;
                }
            }
        }
	}

}
