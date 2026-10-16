    public static DatasetQCStatus _suggestDatasetQCFlag(OadsMetadataDocumentType oadsDoc,
                                                       SocatMetadata sdiMData,
                                                       DashboardDataset dataset) 
    	throws IllegalArgumentException
    {
        HashMap<String,GasSensor> co2SensorsMap = new HashMap<String,GasSensor>();
        // OCADS co2var.gasSensor
        for (Instrument instrument : sdiMData.getInstruments()) {
            if ( instrument instanceof GasSensor ) {
                GasSensor sensor = (GasSensor) instrument;
                for (CalibrationGas gas : sensor.getCalibrationGases()) {
                    if ( "CO2".equals(gas.getType()) ) {
                        if ( co2SensorsMap.put(sensor.getName(), sensor) != null )
                            throw new IllegalArgumentException("Unexpected duplicate name '" +
                                    sensor.getName() + "' for a CO2 sensor");
                        break;
                    }
                }
            }
        }
        // In case we need to fall back to basics.
        Co2Socat co2common = null;
        for (BaseVariableType var : oadsDoc.getVariables()) {
        	if ( var instanceof Co2Socat ) {
                co2common = (Co2Socat)var;
                break;
        	}
        }

        HashSet<String> varColNames = new HashSet<String>();
        ArrayList<AirPressure> pressvars = new ArrayList<AirPressure>();
        ArrayList<Temperature> tempvars = new ArrayList<Temperature>();
        ArrayList<AquGasConc> co2vars = new ArrayList<AquGasConc>();
        ArrayList<GasSensor> co2sensors = new ArrayList<GasSensor>();
        for (Variable variable : sdiMData.getVariables()) {
            if ( StringUtils.emptyOrNull(variable.getColName())) {
            	System.err.println("*** WARN: Variable with null or empty column name: " + variable.toString());
            }
            if ( !varColNames.add(variable.getColName()) )
                throw new IllegalArgumentException(
                        "A column name is used to describe multiple columns the OME metadata");
            if ( variable instanceof AirPressure ) {
                pressvars.add((AirPressure) variable);
            }
            else if ( variable instanceof Temperature ) {
                tempvars.add((Temperature) variable);
            }
            else if ( variable instanceof AquGasConc ) {
                AquGasConc gasConc = (AquGasConc) variable;
                GasSensor gasSensor = null;
                for (String instName : gasConc.getInstrumentNames()) {
                    GasSensor sensor = co2SensorsMap.get(instName);
                    if ( sensor != null ) {
                        if ( gasSensor != null )
                            throw new IllegalArgumentException("More than one CO2 sensor (" + instName +
                                    " and " + gasSensor.getName() + ") for aqueous CO2 measurement variable " +
                                    gasConc.getFullName());
                        gasSensor = sensor;
                    }
                }
                if ( gasSensor != null ) {
                    co2vars.add(gasConc);
                    co2sensors.add(gasSensor);
                }
            }
        }
        if ( co2vars.size() < 1 )
            throw new IllegalArgumentException("No aqueous CO2 measurement variable found");

        // Start guess using the accuracy of CO2 measurements
        double co2Accuracy = 999.0;
        for (AquGasConc gasConc : co2vars) {
            NumericString accuracy = gasConc.getAccuracy();
            String units = accuracy.getUnitString();
            boolean okay = false;
            for (String allowed : ALLOWED_UNITS) {
                if ( units.startsWith(allowed) ) {
                    okay = true;
                    break;
                }
            }
            if ( !okay )
                throw new IllegalArgumentException("Unexpected units of '" + units +
                        "' for the accuracy of an aqueous CO2 measurement variable ");
            if ( co2Accuracy > accuracy.getNumericValue() )
                co2Accuracy = accuracy.getNumericValue();
        }
        DatasetQCStatus.Status autoSuggest;
        String comment = "(from automated QC) ";
        if ( co2Accuracy <= 2.0 ) {
            comment += "Accuracy of aqueous CO2 less than 2 uatm.  ";
            autoSuggest = DatasetQCStatus.Status.ACCEPTED_B;
        }
        else if ( co2Accuracy <= 5.0 ) {
            comment += "Accuracy of aqueous CO2 less than 5 uatm.  ";
            autoSuggest = DatasetQCStatus.Status.ACCEPTED_C;
        }
        else {
            // Alternative sensors with CO2 accuracy within 10.0 could be ACCEPTED_E.  However, they need a clear
            // and detailed description of the calibration, so an automation-suggested flag is not possible.
            comment += "Accuracy of aqueous CO2 could not be determined or was greater than 5 uatm; " +
                    "alternate sensors (flag E) were not considered.";
            DatasetQCStatus status = new DatasetQCStatus(DatasetQCStatus.Status.PRIVATE, comment);
            status.setAutoSuggested(DatasetQCStatus.Status.SUSPENDED);
            return status;
        }

        // Rough judgement on whether metadata is complete
        boolean acceptable = true;
        HashSet<String> invalids = sdiMData.invalidFieldNames();
        if ( invalids.size() > 0 ) {
            comment += "Metadata incomplete: ";
            for (String expl : invalids) {
                comment += expl + "; ";
            }
            comment += ".  ";
            acceptable = false;
        }
//        else {
//            ArrayList<DataColumnType> colTypes = dataset.getDataColTypes();
//            ArrayList<String> colNames = dataset.getUserColNames();
//            for (int k = 0; k < colNames.size(); k++) {
//                // Some columns containing (repeated) metadata may have been added
//                // only for the dashboard - instead of adding it in the prologue.
//                // At this time, do not worry about these not being described as well as
//                // the "obvious" names/types, although ideally all columns should be described.
//                boolean obvious = false;
//                for (DataColumnType obvType : OBVIOUS_DATA_COLUMN_TYPES) {
//                    if ( obvType.typeNameEquals(colTypes.get(k)) ) {
//                        obvious = true;
//                        break;
//                    }
//                }
//                if ( !obvious ) {
//                    String name = colNames.get(k);
//                    if ( !varColNames.contains(name) ) {
//                        comment += "Metadata incomplete: data column '" + name + "' is not described in the metadata.  ";
//                        acceptable = false;
//                        break;
//                    }
//                }
//            }
//        }
        if ( !acceptable ) {
            autoSuggest = DatasetQCStatus.Status.ACCEPTED_D;
        }

        // Alternative sensors with CO2 accuracy within 5.0 are not subject to the temperature
        // and pressure restrictions.  However, they need a clear and detailed description of
        // the calibration, so an automation-suggested flag is not possible.  So failing to give
        // a flag (raising an exception) is an acceptable response.

        // Accuracy of temperatures within 0.2 °C (0.05 °C for ACCEPTED_B)
        double tempAccuracy = 999.0;
        for (Temperature temperature : tempvars) {
            NumericString accuracy = temperature.getAccuracy();
            // Temperature variables must units of °C
            if ( tempAccuracy > accuracy.getNumericValue() )
                tempAccuracy = accuracy.getNumericValue();
        }
        if ( tempAccuracy <= 0.05 ) {
            comment += "Accuracy of temperature measurements 0.05 deg C or less.  ";
        }
        else if ( tempAccuracy <= 0.2 ) {
            comment += "Accuracy of temperature measurements between 0.05 and 0.2 deg C.  ";
            if ( autoSuggest.equals(DatasetQCStatus.Status.ACCEPTED_B) )
                autoSuggest = DatasetQCStatus.Status.ACCEPTED_C;
        }
        else {
            comment += "Accuracy of temperature measurements could not be determined or exceeds 0.2 deg C; " +
                    "alternatve sensors (flag E) were not considered.";
            DatasetQCStatus status = new DatasetQCStatus(DatasetQCStatus.Status.PRIVATE, comment);
            status.setAutoSuggested(DatasetQCStatus.Status.SUSPENDED);
            return status;
        }

        // Accuracy of air pressure within 5.0 hPa (2.0 hPa for ACCEPTED_B)
        // TODO: If equilibrator pressure is the sum of an external pressure sensor and
        //  a differential pressure sensor, the accuracy should be combined (root sum of squares).
        double pressAccuracy = 999.0;
        for (AirPressure pressure : pressvars) {
            NumericString accuracy = pressure.getAccuracy();
            // AirPressures variables must units of hPa
            if ( pressAccuracy > accuracy.getNumericValue() )
                pressAccuracy = accuracy.getNumericValue();
        }
        if ( pressAccuracy <= 2.0 ) {
            comment += "Accuracy of pressure measurements 2.0 hPa or less";
            if ( pressvars.size() > 1 )
                comment += " (no attempt was made to adjust accuracy for differential pressure instruments)";
            comment += ".  ";
        }
        else if ( pressAccuracy <= 5.0 ) {
            comment += "Accuracy of pressure measurements between 2.0 and 5.0 hPa";
            if ( pressvars.size() > 1 )
                comment += " (no attempt was made to adjust accuracy for differential pressure instruments)";
            comment += ".  ";
            if ( autoSuggest.equals(DatasetQCStatus.Status.ACCEPTED_B) )
                autoSuggest = DatasetQCStatus.Status.ACCEPTED_C;
        }
        else {
            comment += "Accuracy of pressure measurements could not be determined or exceeds 5.0 hPa; " +
                    "alternatve sensors (flag E) were not considered.  ";
            DatasetQCStatus status = new DatasetQCStatus(DatasetQCStatus.Status.PRIVATE, comment);
            status.setAutoSuggested(DatasetQCStatus.Status.SUSPENDED);
            return status;
        }

        int numNonZeroCalibGases = -1;
        int numCalibGases = -1;
        for (GasSensor sensor : co2sensors) {
            ArrayList<CalibrationGas> calibGasList = sensor.getCalibrationGases();
            int numNonZeroGases = 0;
            for (CalibrationGas gas : calibGasList) {
                try {
                    if ( gas.isNonZero() )
                        numNonZeroGases++;
                } catch ( Exception ex ) {
                    // No concentration or no accuracy - ignore this gas
                }
            }
            if ( numNonZeroCalibGases < numNonZeroGases ) {
                numNonZeroCalibGases = numNonZeroGases;
                numCalibGases = calibGasList.size();
            }
        }
        // For ACCEPTED_B, at least two non-zero concentration calibration gases spanning entire range of fCO2 values
        // For ACCEPTED_C or ACCEPTED_D, at least two calibration gases, one of which can be zero concentration
        if ( numCalibGases > 0 ) {
            comment += numCalibGases + " calibration gasses";
            if ( numNonZeroCalibGases >= 0 )
                comment += ", " + numNonZeroCalibGases + " of which have non-zero concentrations";
            comment += ".  ";
        }
        if ( numCalibGases < 2 ) {
            comment += "Not enough calibration gasses.  ";
            DatasetQCStatus status = new DatasetQCStatus(DatasetQCStatus.Status.PRIVATE, comment);
            status.setAutoSuggested(DatasetQCStatus.Status.SUSPENDED);
            return status;
        }
        if ( numNonZeroCalibGases < 1 ) {
            comment += "Not enough non-zero concentration calibration gasses.  ";
            DatasetQCStatus status = new DatasetQCStatus(DatasetQCStatus.Status.PRIVATE, comment);
            status.setAutoSuggested(DatasetQCStatus.Status.SUSPENDED);
            return status;
        }
        if ( autoSuggest.equals(DatasetQCStatus.Status.ACCEPTED_B) && (numNonZeroCalibGases < 2) )
            autoSuggest = DatasetQCStatus.Status.ACCEPTED_C;

        // For ACCEPTED_B or ACCEPTED_C (not alternative sensor),
        // CO2 must be measured continuously using IR, GC, or spectroscopy.
        acceptable = false;
        for (AquGasConc gasConc : co2vars) {
            if ( gasConc.getMeasureMethod() == MethodType.MEASURED_INSITU ) {
                String descr = gasConc.getMethodDescription().toLowerCase();
                // Trim space and punctuation off the ends.
                // This should always match as all characters in the regex are optional
                Matcher matcher = PUNCTIONATION_STRIP_PATTERN.matcher(descr);
                if ( matcher.matches() )
                    descr = matcher.group(1);
                if ( ACCEPTABLE_CO2_MEASURE_METHOD_DESCRIPTIONS.contains(descr) ) {
                    acceptable = true;
                    break;
                } else if ( ACCEPTABLE_CO2_MEASURE_SYSTEMS.contains(co2common.getGasDetector().getType())) {
                    acceptable = true;
                    break;
                }
            }
        }
        if ( !acceptable ) {
            comment += "CO2 measurements not continuous or not made by a method recognized as IR, GC, or spectroscopy.  ";
            autoSuggest = DatasetQCStatus.Status.ACCEPTED_D;
        }

        // TODO: If standardized data is provided, check acceptable ranges and variations

        // ACCEPTED_B must be:
        //     calibration gas concentrations spans the entire range of fCO2 values
        //     warming between SST and Tequ less than 1 deg C
        // ACCEPTED_C (not alternative sensor) must be either:
        //     [0.8,1.2] times the calibration gas concentrations spans the entire range of fCO2 values
        //     warming between SST and Tequ less than 3 deg C

        if ( autoSuggest.equals(DatasetQCStatus.Status.ACCEPTED_B) )
            comment += "No attempt was made to find high-quality crossovers.";
        DatasetQCStatus status = new DatasetQCStatus(DatasetQCStatus.Status.PRIVATE, comment);
        status.setAutoSuggested(autoSuggest);
        return status;
    }

