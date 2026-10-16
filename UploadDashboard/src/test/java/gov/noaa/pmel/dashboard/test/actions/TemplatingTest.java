package gov.noaa.pmel.dashboard.test.actions;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import gov.noaa.ncei.oads.xml.v_a0_2_2s.OadsMetadataDocumentType;
import gov.noaa.pmel.oads.xml.a0_2_2.OadsXmlReader;
import gov.noaa.pmel.tws.util.StringUtils;
import gov.noaa.pmel.tws.util.TemplateFileContentLoader;

public class TemplatingTest {

//	From SOCAT_automation:
//	<title>Partial pressure (or fugacity) of carbon dioxide, temperature, salinity and other variables 
//	collected from surface underway observations using carbon dioxide gas analyzer, 
//	[Type of equilibrator, e.g., shower head] equilibrator and other instruments from 
//	[Vessel name, e.g., R/V Ronald Brown] in [sea names, e.g., the U.S. West Coast California Current System] 
//	during [project, e.g., the 2011 West Coast Ocean Acidification Cruise (WCOA2011)] 
//	from YYYY-MM-DD to YYYY-MM-DD</title>
	
	private static final String TITLE_TEMPLATE =
//			"<title>"
			"Partial pressure (or fugacity) of carbon dioxide, temperature, salinity and other variables"
			+ " collected from surface underway observations using carbon dioxide gas analyzer,"
			+ " {{EQU_TYPE}} equilibrator, and other instruments"
			+ " from {{VESSEL_NAME}}"
			+ " in {{SEA_NAMES}}"
			+ " during {{PROJECT_NAMES}}"
			+ " from {{DATA_START}} to {{DATA_END}}.";
//			+ "</title>";
	/*
	{{EQU_TYPE}}
	{{VESSEL_NAME}}
	{{SEA_NAMES}}
	{{PROJECT_NAMES}}
	{{DATA_START}}
	{{DATA_END}}
			*/
//	<abstract>This data package contains surface underway data collected from 
//	[Vessel name, e.g., R/V Ronald Brown] in 
//	[sea names, e.g., the U.S. West Coast California Current System] from 
//	YYYY-MM-DD to YYYY-MM-DD. 
//	These data include measurements of mole fraction of CO2 in the equilibrator 
//	headspace (dry) at equilibrator temperature, mole fraction of CO2 measured 
//	in dry outside air, barometric pressure in the equilibrator headspace, 
//	barometric pressure, corrected to sea level, water temperature in equilibrator, 
//	sea surface temperature, sea surface salinity, fugacity of CO2 in seawater at SST 
//	and 100% humidity, and difference between sea water fCO2 and interpolated air fCO2, and 
//	[other variables, e.g., pH]. 
//	The instruments used to collect these data include carbon dioxide (CO2) gas analyzer and 
//	[shower head chamber equilibrator] for autonomous carbon dioxide (CO2) measurement. 
//	These data were collected by 
//	[PI names] of [PI affiliations] as part of [research projects]. 
//	The cruise Expedition codes (EXPOCODE) are 
//	XXX.</abstract>
	
	private static final String ABSTRACT_TEMPLATE =
//		<abstract>
		"This data package contains surface underway data collected"
		+ " from {{VESSEL_NAME}}"
		+ " in {{SEA_NAMES}}"
		+ " from {{DATA_START}} to {{DATA_END}}."
		+ " These data include measurements of mole fraction of CO2 in the equilibrator"
		+ " headspace (dry) at equilibrator temperature, mole fraction of CO2 measured"
		+ " in dry outside air, barometric pressure in the equilibrator headspace,"
		+ " barometric pressure, corrected to sea level, water temperature in equilibrator,"
		+ " sea surface temperature, sea surface salinity, fugacity of CO2 in seawater at SST"
		+ " and 100% humidity, and difference between sea water fCO2 and interpolated air fCO2"
		+ ", and {{OTHER_VARIABLES}}."
		+ " The instruments used to collect these data include carbon dioxide (CO2) gas analyzer"
		+ " and {{EQU_TYPE}} equilibrator"
		+ " for autonomous carbon dioxide (CO2) measurement."
		+ " These data were collected by"
		+ " {{PI_NAMES}} of {{PI_INSTITUTIONS}}"
		+ " as part of {{RESEARCH_PROJECTS}}"
		+ "."
		+ " The cruise Expedition codes (EXPOCODE) are {{EXPOCODES}}.";
//		</abstract>
	/*
	{{EQU_TYPE}}
	{{VESSEL_NAME}}
	{{SEA_NAMES}}
	{{PROJECT_NAMES}}
	{{DATA_START}}
	{{DATA_END}}
	{{OTHER_VARIABLES}}
	{{PI_NAMES}}
	{{PI_INSTITUTIONS}}
	{{RESEARCH_PROJECTS}}
	{{EXPOCODES}}
			*/
	
	
	enum PARAMS {
		EQU_TYPE,
		VESSEL_NAME,
		PROJECT_NAMES,
		SEA_NAMES,
		DATA_START, DATA_END,
		OTHER_VARIABLES,
		PI_NAMES,
		PI_INSTITUTIONS,
		RESEARCH_PROJECTS,
		EXPOCODES
	}
	
	private static final String UNAVAILABLE = "&lt;unavailable&gt;";
	
	public static void main(String[] args) {
		File metadataFile = new File(
				"/Users/kamb/workspace/oa_dashboard_test_data/SOCAT/fake_data/33RR20220511/33RR20220511_me_xlxs2oads.xml"
				);
		try {
			StringTemplater titleTemplate = StringTemplater.NewTemplater(TITLE_TEMPLATE);
			StringTemplater abstractTemplate = StringTemplater.NewTemplater(ABSTRACT_TEMPLATE);
			
			OadsMetadataDocumentType mdata = OadsXmlReader.read(metadataFile);
			Map<String, String>parms = new HashMap<String, String>();
			if ( !mdata.getPlatforms().isEmpty() && !StringUtils.emptyOrNull(mdata.getPlatforms().get(0).getName())) {
				parms.put(PARAMS.VESSEL_NAME.name(), mdata.getPlatforms().get(0).getName());
			} else {
				parms.put(PARAMS.VESSEL_NAME.name(), UNAVAILABLE);
			}
			if ( !mdata.getResearchProjects().isEmpty() ) {
				StringBuilder projects = new StringBuilder();
				String comma = "";
				for (String project : mdata.getResearchProjects()) {
					if ( !StringUtils.emptyOrNull(project)) {
						projects.append(comma).append(project);
						comma = ", ";
					}
				}
				parms.put(PARAMS.PROJECT_NAMES.name(), projects.toString());
			} else {
				parms.put(PARAMS.PROJECT_NAMES.name(), UNAVAILABLE);
			}
			String title = titleTemplate.getContent(parms);
			System.out.println(title);
			
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
