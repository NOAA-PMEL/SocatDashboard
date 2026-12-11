package gov.noaa.pmel.dashboard.metadata;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import gov.noaa.ncei.oads.xml.v_a0_2_2s.BaseVariableType;
import gov.noaa.ncei.oads.xml.v_a0_2_2s.Co2Socat;
import gov.noaa.ncei.oads.xml.v_a0_2_2s.EquilibratorMeasurementType;
import gov.noaa.ncei.oads.xml.v_a0_2_2s.OadsMetadataDocumentType;
import gov.noaa.pmel.socatmetadata.platform.PlatformType;
import gov.noaa.pmel.socatmetadata.translate.DocumentHandler;
import static gov.noaa.pmel.socatmetadata.translate.DocumentHandler.getNumericString;
import gov.noaa.pmel.socatmetadata.translate.CdiacReader.VarType;
import static gov.noaa.pmel.socatmetadata.translate.CdiacReader.VarType.*;
import gov.noaa.pmel.socatmetadata.util.NumericString;
import gov.noaa.pmel.socatmetadata.variable.AirPressure;
import gov.noaa.pmel.socatmetadata.variable.AquGasConc;
import gov.noaa.pmel.socatmetadata.variable.DataVar;
import gov.noaa.pmel.socatmetadata.variable.MethodType;
import gov.noaa.pmel.socatmetadata.variable.Temperature;
import gov.noaa.pmel.socatmetadata.variable.Variable;
import gov.noaa.pmel.tws.util.StringUtils;

public class GetVariables {

    OadsOmeMetadata oadsOmeMd;
    OadsMetadataDocumentType oadsDoc;
    ArrayList<Variable> varList;
    ArrayList<String> addnInfo;
    String dsgType;
    
    GetVariables(OadsOmeMetadata oadsMetadata, String dsgType) {
        oadsOmeMd = oadsMetadata;
        oadsDoc = oadsOmeMd.getOadsDocument();
        this.dsgType = dsgType;
        varList = new ArrayList<Variable>();
        addnInfo = new ArrayList<String>();
    }
    
    ArrayList<Variable> getVariables() {
        
        Co2Socat co2common;
    	
        boolean doneCo2Var = false;
        for ( BaseVariableType baseVar : oadsDoc.getVariables()) {
            String colName = baseVar.getDatasetVarName();
            VarType vtype = OadsSocatUtils.getVarTypeFromColumnName(colName);
            System.out.println(colName + ": varType:"+ vtype);

        	Variable var = new Variable();
        	var.setColName(baseVar.getDatasetVarName());
        	var.setFullName(baseVar.getFullName());
            var.setVarUnit(baseVar.getUnits());
            String uncStr = baseVar.getUncertainty();
            if ( ! StringUtils.emptyOrNull(uncStr)) {
            	NumericString vUnc = NumericString.guess(uncStr);
            	if ( vUnc.isValid()) {
            		var.setAccuracy(vUnc);
            	}
            }
            if ( baseVar instanceof Co2Socat ) {
                if ( !doneCo2Var ) {
                    co2common = (Co2Socat)baseVar;
                    System.out.println("co2common: "+ varString(co2common));
                    var = doCo2Common(co2common, var);
            		doneCo2Var = true;
                } else {
                	System.out.println("Extra Co2Var: "+ varString(baseVar));
                }
            } else {
            	System.out.println("baseVar: "+ varString(baseVar));
            	switch ( vtype ) {
                	case SEA_SURFACE_TEMPERATURE: {
                        BaseVariableType temp = baseVar;
                        Temperature sst = new Temperature(var);
                        ArrayList<String> addnInfo = new ArrayList<String>();
                        sst.setMeasureMethod(MethodType.MEASURED_INSITU);
                        sst.setInstrumentNames(Collections.singletonList("Water Temperature Sensor"));
                        sst.setObserveType(dsgType);
                        String strVal = temp.getUncertainty(); 
                        NumericString numStr = DocumentHandler.getNumericString(strVal, null); // , StringUtils.emptyOrNull(strVal) ? "N/A" : strVal);
                        if ( numStr.isValid() )
                            sst.setAccuracy(numStr);
                        else
                            addnInfo.add("Accuracy/Uncertainty: " + strVal);
                        sst.setAddnInfo(addnInfo);
                        var = sst;
                        break;
                	}
                    case SALINITY: {
                        BaseVariableType salt = (BaseVariableType)baseVar;
                        DataVar sal = new DataVar(var);
                        ArrayList<String> addnInfo = new ArrayList<String>();
                        sal.setMeasureMethod(MethodType.MEASURED_INSITU);
                        sal.setInstrumentNames(Collections.singletonList("Salinity Sensor"));
                        sal.setObserveType(dsgType);
                        String strVal = salt.getUncertainty(); // SSS_ACCURACY_ELEMENT_NAME);
                        NumericString numStr = DocumentHandler.getNumericString(strVal, null);
                        if ( numStr.isValid() )
                            sal.setAccuracy(numStr);
                        else
                            addnInfo.add("Accuracy/Uncertainty: " + strVal);
                        var = sal;
                        break;
                    }
                    case EQUILIBRATOR_TEMPERATURE: {
                        BaseVariableType temp = (BaseVariableType)baseVar;
                        Temperature tequ = new Temperature(var);
                        ArrayList<String> addnInfo = new ArrayList<String>();
                        tequ.setMeasureMethod(MethodType.MEASURED_INSITU);
                        tequ.setInstrumentNames(Collections.singletonList("Equilibrator Temperature Sensor"));
                        tequ.setObserveType(dsgType);
                        String strVal = temp.getUncertainty();
                        NumericString numStr = getNumericString(strVal, null);
                        if ( numStr.isValid() )
                            tequ.setAccuracy(numStr);
                        else
                            addnInfo.add("Accuracy/Uncertainty: " + strVal);
//                        tequ.setSamplingLocation(getElementText(null, EQT_LOCATION_ELEMENT_NAME));
                        tequ.setAddnInfo(addnInfo);
                        var = tequ;
                        break;
                    }
                    case SEA_LEVEL_PRESSURE: {
                        BaseVariableType press = (BaseVariableType)baseVar;
                        AirPressure slp = new AirPressure(var);
                        ArrayList<String> addnInfo = new ArrayList<String>();
                        slp.setMeasureMethod(MethodType.MEASURED_INSITU);
                        slp.setInstrumentNames(Collections.singletonList("Atmospheric Pressure Sensor"));
                        slp.setObserveType(dsgType);
                        String strVal = press.getUncertainty();
                        NumericString numStr = getNumericString(strVal, null);
                        if ( numStr.isValid() )
                            slp.setAccuracy(numStr);
                        else
                            addnInfo.add("Accuracy/Uncertainty: " + strVal);
//                        slp.setSamplingLocation(getElementText(null, ATM_LOCATION_ELEMENT_NAME));
//                        strVal = getElementText(null, ATM_NORMALIZED_ELEMENT_NAME);
//                        if ( !strVal.isEmpty() )
//                            slp.setPressureCorrection("Normalized: " + strVal);
//                        slp.setAddnInfo(addnInfo);
                        var = slp;
                        break;
                    }
                    case EQUILIBRATOR_PRESSURE: {
                        BaseVariableType press = (BaseVariableType)baseVar;
                        AirPressure pequ = new AirPressure(var);
                        ArrayList<String> addnInfo = new ArrayList<String>();
                        pequ.setMeasureMethod(MethodType.MEASURED_INSITU);
                        pequ.setInstrumentNames(Collections.singletonList("Equilibrator Pressure Sensor"));
                        pequ.setObserveType(dsgType);
                        String strVal = press.getUncertainty();
                        NumericString numStr = getNumericString(strVal, null);
                        if ( numStr.isValid() )
                            pequ.setAccuracy(numStr);
                        else
                            addnInfo.add("Accuracy/Uncertainty: " + strVal);
                        // This removed from all (or most) of the above.
//                        strVal = getElementText(null, EQP_PRECISION_ELEMENT_NAME);
//                        if ( strVal.isEmpty() )
//                            strVal = getElementText(null, EQP_PRECISION_HPA_ELEMENT_NAME);
//                        if ( strVal.isEmpty() )
//                            strVal = getElementText(null, EQP_RESOLUTION_ELEMENT_NAME);
//                        numStr = getNumericString(strVal, null);
//                        if ( numStr.isValid() )
//                            pequ.setPrecision(numStr);
//                        else
//                            addnInfo.add("Precision/Resolution: " + strVal);
//                        pequ.setSamplingLocation(getElementText(null, EQP_LOCATION_ELEMENT_NAME));
//                        strVal = getElementText(null, EQP_NORMALIZED_ELEMENT_NAME);
//                        if ( !strVal.isEmpty() )
//                            pequ.setPressureCorrection("Normalized: " + strVal);
                        pequ.setAddnInfo(addnInfo);
                        var = pequ;
                        break;
                    }
                    default:
            	}
            }
            System.out.println("Adding var: " + var );
            varList.add(var);
        }
        return varList;
	}
    
    private AquGasConc doCo2Common(Co2Socat co2Var, Variable var) {
        AquGasConc co2Water = new AquGasConc(var);
        // co2Water.setReplication(co2common.getReplication()); // XXX not in Co2Socat
        co2Water.setReportTemperature(co2Var.getCo2ReportTemperature());
        co2Water.setMeasureMethod(MethodType.MEASURED_INSITU);
        co2Water.setInstrumentNames(Arrays.asList("Equilibrator", "CO2 Sensor"));
        co2Water.setObserveType(dsgType);
        // 
        if ( co2Var.getAnalyzingInstrument() != null && 
        	!co2Var.getAnalyzingInstrument().isEmpty()) {
            // oh for f**ksake..  Returns a clone...
            HashSet<String> current =  co2Water.getInstrumentNames();
            current.add(co2Var.getAnalyzingInstrument());
            co2Water.setInstrumentNames(current); 
        }
        
        String strVal = co2Var.getUncertainty(); // CO2_WATER_UNC_ELEMENT_NAME
        NumericString numStr = DocumentHandler.getNumericString(strVal, null);
        if ( StringUtils.emptyOrNull(numStr.getUnitString())) {
        	numStr.setUnitString(co2Var.getUnits());
        }
        if ( numStr.isValid() )
            co2Water.setAccuracy(numStr);
        else
            addnInfo.add("Accuracy/Uncertainty: " + strVal);
        if ( co2Var.getGasDetector() != null ) {
            strVal = co2Var.getGasDetector().getResolution(); // CO2_WATER_RES_ELEMENT_NAME
            numStr = DocumentHandler.getNumericString(strVal, null); 
            if ( numStr.isValid() )
                co2Water.setPrecision(numStr);
            else
                addnInfo.add("Gas Detector Precision/Resolution: " + strVal);
        }
        if ( co2Var.getStandardization() != null ) {
            strVal = co2Var.getStandardization().getFrequency(); // CO2_FREQUENCY_ELEMENT_NAME);
            if ( !(strVal == null || strVal.isEmpty() ))
                addnInfo.add("Frequency: " + strVal);
        }
        co2Water.setMethodReference(co2Var.getMethodReference()); // METHOD_REFS_ELEMENT_NAME)); // ???
        co2Water.setMethodDescription(co2Var.getDetailedAnalyzingInfo());
        // TODO: XXX ??? Figure this out:
//        if ( co2Var.getCalculationMethod() != null && co2Var.getCalculationMethod().getDescription() != null ) {
//            co2Water.setMethodDescription(co2Var.getCalculationMethod().getDescription());
//        } else {
//            if ( co2Var.getDatasetVarName().toLowerCase().contains("fco2")) {
//                if ( co2Var.getCalculationMethodForFCO2() != null ) {
//                     co2Water.setMethodDescription(co2Var.getCalculationMethodForFCO2());
//                }
//            } else if ( co2Var.getCalculationMethodForPCO2() != null ) {
//                 co2Water.setMethodDescription(co2Var.getCalculationMethodForPCO2());
//            }
//        }
        co2Water.setSamplingLocation(co2Var.getLocationSeawaterIntake()); // INTAKE_LOCATION_ELEMENT_NAME));
        co2Water.setSamplingElevation("Sampling Depth: " + co2Var.getDepthSeawaterIntake()); // INTAKE_DEPTH_ELEMENT_NAME));
        co2Water.setDryingMethod(co2Var.getCo2GasDryingMethod()); // DRYING_METHOD_ELEMENT_NAME));
        
        co2Water.setAddnInfo(addnInfo);
        
        EquilibratorMeasurementType eqPres = co2Var.getTotalMeasurementPressure();
        if ( eqPres != null &&
        	 ! StringUtils.emptyOrNull(eqPres.getUncertainty())) {
        	AirPressure pres = new AirPressure();
            pres.setColName("FAKE: eq_pressure");
            pres.setFullName("FAKE: eq pressure variable");
            pres.setInstrumentNames(Arrays.asList("FAKE: Atmospheric Pressure Sensor."));
            pres.setObserveType(dsgType);
        	String presUncertainty = eqPres.getUncertainty();
        	NumericString guess = NumericString.guess(presUncertainty);
            if ( guess.isValid())
            	pres.setAccuracy(guess);
            else
            	addnInfo.add("Equilibrator pressure uncertainty: " + presUncertainty);
            pres.setMeasureMethod(MethodType.MEASURED_INSITU);  // XXX WTF???
        	varList.add(pres);
        }
        return co2Water;
    }
    static String varString(BaseVariableType var) {
        return  var.getDatasetVarName() + ":" + var.getName() + ":" + var.getFullName();
    }
    public static void main(String[] args) {
	// TODO Auto-generated method stub

	}

}
