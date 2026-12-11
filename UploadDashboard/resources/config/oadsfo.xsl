<?xml version="1.0" encoding="UTF-8"?> 
<xsl:stylesheet version="2.0" xmlns:oa="http://ncei.noaa.gov/oads/v_a0_2_2s"
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format"
	xmlns:html="http://www.w3.org/1999/xhtml" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xpath-default-namespace="http://ncei.noaa.gov/oads/v_a0_2_2s" xmlns:fn="http://my.function.lot">
	<!-- xpath-default-namespace="http://ncei.noaa.gov/oads/v_a0_2_2s" -->

	<xsl:variable name="newline">
		<xsl:value-of select="'&#xA;'"/>
	</xsl:variable>
	<xsl:variable name="semi">
		<xsl:value-of select="';'"/>
	</xsl:variable>
	<xsl:variable name="lt">
		<xsl:value-of select="'&lt;'"/>
	</xsl:variable>

	<xsl:function name="fn:isSST">
		<xsl:param name="variable" as="element()"/>
		<xsl:variable name="v_name" select="lower-case($variable/@name)"/>
		<xsl:variable name="v_std" select="replace($v_name, ' ', '')"/>
		<xsl:variable name="full_name" select="lower-case($variable/oa:fullName/text())"/>
		<xsl:variable name="full_std" select="replace($full_name, ' ', '')"/>
		<xsl:sequence select="
				starts-with($v_name, 'sst') or
				(contains($v_name, 'sea') and contains($v_name, 'surface') and contains($v_name, 'temp')) or
				starts-with($full_name, 'sst') or
				(contains($full_name, 'sea') and contains($full_name, 'surface') and contains($full_name, 'temp'))
				"/>
	</xsl:function>

	<xsl:function name="fn:getSST">
		<xsl:param name="context" as="element()"/>
		<xsl:for-each select="$context/oa:variables/oa:variable">
			<xsl:if test="fn:isSST(.)">
				<xsl:copy-of select="."/>
			</xsl:if>
		</xsl:for-each>
	</xsl:function>

	<xsl:function name="fn:isSSS">
		<xsl:param name="variable" as="element()"/>
		<xsl:variable name="v_name" select="lower-case($variable/@name)"/>
		<xsl:variable name="v_std" select="replace($v_name, ' ', '')"/>
		<xsl:variable name="full_name" select="lower-case($variable/oa:fullName/text())"/>
		<xsl:variable name="full_std" select="replace($full_name, ' ', '')"/>
		<xsl:variable name="units" select="lower-case($variable/oa:units/text())"/>
		<xsl:sequence select="
				starts-with($v_name, 'sss') or
				starts-with($v_name, 'sal') or
				contains($v_name, 'salinity') or
				contains($v_name, 'psu') or
				starts-with($full_name, 'sss') or
				contains($full_name, 'salinity') or
				contains($full_name, 'psu') or
				contains($units, 'psu')
				"/>
		<!-- 
				contains($v_name, 'permil') or
				contains($full_name, 'permil')
		-->
	</xsl:function>

	<xsl:function name="fn:getSSS">
		<xsl:param name="context" as="element()"/>
		<xsl:for-each select="$context/oa:variables/oa:variable">
			<xsl:if test="fn:isSSS(.)">
				<xsl:copy-of select="."/>
			</xsl:if>
		</xsl:for-each>
	</xsl:function>

	<xsl:function name="fn:isSSP">
		<xsl:param name="variable" as="element()"/>
		<xsl:variable name="v_name" select="lower-case($variable/@name)"/>
		<xsl:variable name="v_std" select="replace($v_name, ' ', '')"/>
		<xsl:variable name="full_name" select="lower-case($variable/oa:fullName/text())"/>
		<xsl:variable name="full_std" select="replace($full_name, ' ', '')"/>
		<xsl:sequence select="
				(contains($v_std, 'pres') and (contains($v_std, 'atm') or contains($v_std, 'air'))) or
				(contains($full_std, 'pres') and (contains($full_std, 'atm') or contains($v_std, 'air'))) or
				(contains($v_std, 'ssp')) or
				(contains($full_std, 'ssp')) or
				(contains($v_name, 'sea') and contains($v_name, 'surface') and contains($v_name, 'press')) or
				starts-with($full_name, 'sst') or
				(contains($full_name, 'sea') and contains($full_name, 'surface') and contains($full_name, 'press'))
				"/>
	</xsl:function>

	<xsl:function name="fn:getSSP">
		<xsl:param name="context" as="element()"/>
		<xsl:for-each select="$context/oa:variables/oa:variable">
			<xsl:if test="fn:isSSP(.)">
				<xsl:copy-of select="."/>
			</xsl:if>
		</xsl:for-each>
	</xsl:function>

	<xsl:function name="fn:isT_Equ">
		<xsl:param name="variable" as="element()"/>
		<xsl:variable name="v_name" select="lower-case($variable/@name)"/>
		<xsl:variable name="v_std" select="replace($v_name, ' ', '')"/>
		<xsl:variable name="full_name" select="lower-case($variable/oa:fullName/text())"/>
		<xsl:variable name="full_std" select="replace($full_name, ' ', '')"/>
		<xsl:sequence select="
				(starts-with($v_std, 't_equ')) or
				(contains($v_std, 'temp') and contains($v_std, 'equ')) or
				(contains($full_std, 'temp') and contains($full_std, 'equ'))
				"/>
	</xsl:function>

	<xsl:function name="fn:getT_Equ">
		<xsl:param name="context" as="element()"/>
		<xsl:for-each select="$context/oa:variables/oa:variable">
			<xsl:if test="fn:isT_Equ(.)">
				<xsl:copy-of select="."/>
			</xsl:if>
		</xsl:for-each>
	</xsl:function>

	<xsl:function name="fn:isP_Equ">
		<xsl:param name="variable" as="element()"/>
		<xsl:variable name="v_name" select="lower-case($variable/@name)"/>
		<xsl:variable name="v_std" select="replace($v_name, ' ', '')"/>
		<xsl:variable name="full_name" select="lower-case($variable/oa:fullName/text())"/>
		<xsl:variable name="full_std" select="replace($full_name, ' ', '')"/>
		<xsl:sequence select="
				(contains($v_std, 'pres') and contains($v_std, 'equ')) or
				(contains($full_std, 'pres') and contains($full_std, 'equ'))
				"/>
	</xsl:function>

	<xsl:function name="fn:getP_Equ">
		<xsl:param name="context" as="element()"/>
		<xsl:for-each select="$context/oa:variables/oa:variable">
			<xsl:if test="fn:isP_Equ(.)">
				<xsl:copy-of select="."/>
			</xsl:if>
		</xsl:for-each>
	</xsl:function>

	<xsl:function name="fn:getCo2Var">
		<xsl:param name="context" as="element()"/>
		<xsl:param name="which"/>
		<xsl:variable name="cvar" select="
				$context/oa:variables/oa:variable[@xsi:type = 'co2_socat']
				[contains(lower-case(@name), lower-case($which))]"/>
		<xsl:sequence select="$cvar"/>
	</xsl:function>

	<xsl:function name="fn:extractString">
		<xsl:param name="from"/>
		<xsl:param name="startTag"/>
		<xsl:param name="endTag"/>
		<xsl:variable name="s1">
			<xsl:value-of select="substring-after($from, $startTag)"/>
		</xsl:variable>
		<xsl:variable name="s2">
			<xsl:choose>
				<xsl:when test="contains($s1, $endTag)">
					<xsl:value-of select="substring-before($s1, $endTag)"/>
				</xsl:when>
				<xsl:otherwise>
					<xsl:value-of select="$s1"/>
				</xsl:otherwise>
			</xsl:choose>
		</xsl:variable>
		<xsl:value-of select="normalize-space($s2)"/>
	</xsl:function>

	<xsl:function name="fn:getAnalInstrString">
		<xsl:param name="var"/>
		<xsl:param name="startTag"/>
		<xsl:variable name="ai">
			<xsl:value-of select="$var/oa:analyzingInstrument"/>
		</xsl:variable>
		<xsl:value-of select="fn:extractString($ai, $startTag, $semi)"/>
	</xsl:function>

	<xsl:function name="fn:getDaiString">
		<xsl:param name="var"/>
		<xsl:param name="startTag"/>
		<xsl:variable name="dai">
			<xsl:value-of select="$var/oa:detailedAnalyzingInfo"/>
		</xsl:variable>
		<xsl:value-of select="fn:extractString($dai, $startTag, $newline)"/>
	</xsl:function>

	<xsl:function name="fn:getSupplString">
		<xsl:param name="node"/>
		<xsl:param name="startTag"/>
		<xsl:variable name="str">
			<xsl:value-of select="$node/oa:supplementalInfo"/>
		</xsl:variable>
		<xsl:value-of select="fn:extractString($str, $startTag, $newline)"/>
	</xsl:function>

	<xsl:function name="fn:getTheRestAfter">
		<xsl:param name="node"/>
		<xsl:param name="lastIdentifier"/>
		<xsl:variable name="elementName">
			<xsl:value-of select="name($node)"/>
		</xsl:variable>
		<xsl:variable name="delim">
			<xsl:choose>
				<xsl:when test="contains($elementName, 'analyzingInstrument')">
					<xsl:value-of select="$semi"/>
				</xsl:when>
				<xsl:otherwise>
					<xsl:value-of select="$newline"/>
				</xsl:otherwise>
			</xsl:choose>
		</xsl:variable>
		<xsl:variable name="elementStr">
			<xsl:value-of select="$node"/>
		</xsl:variable>
		<xsl:variable name="lastBit">
			<xsl:value-of select="fn:extractString($elementStr, $lastIdentifier, $delim)"/>
		</xsl:variable>
		<xsl:variable name="lastSegment">
			<xsl:value-of select="normalize-space(substring-after($elementStr, $lastBit))"/>
		</xsl:variable>
		<xsl:variable name="theRest">
			<xsl:choose>
				<xsl:when test="starts-with($lastSegment, $delim)">
					<xsl:value-of select="normalize-space(substring-after($lastSegment, $delim))"/>
				</xsl:when>
				<xsl:otherwise>
					<xsl:value-of select="$lastSegment"/>
				</xsl:otherwise>
			</xsl:choose>
		</xsl:variable>
		<xsl:value-of select="$theRest"/>
	</xsl:function>

	<xsl:output method="xml" version="1.0" encoding="UTF-8" indent="yes"/>

	<!--
	<xsl:template match="oa:variables/oa:variable[fn:isSST(.)]">
		<xsl:comment>
		 template match isSST 
		</xsl:comment>
	</xsl:template>
  -->
	<!-- output standard gasses -->
	<xsl:template name="std_gas">
		<xsl:param name="std"/>
		<xsl:param name="num"/>
		<xsl:param name="count"/>
		<xsl:if test="$num &lt;= $count">
			<fo:table-row>
				<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
					<fo:block text-align="end">
						<fo:inline>
							<xsl:value-of select="$num"/>: </fo:inline>
					</fo:block>
				</fo:table-cell>
				<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
					<xsl:variable name="gas" select="$std/oa:standardGas[$num]"/>
					<fo:block>
						<fo:inline font-weight="bold"> Manufacturer: </fo:inline>
						<xsl:value-of select="$gas/oa:manufacturer"/>
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> Concentration: </fo:inline>
						<xsl:value-of select="$gas/oa:concentration"/>
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> Uncertainty: </fo:inline>
						<xsl:variable name="unc" select="$gas/oa:uncertainty"/>
						<xsl:variable name="uncl" select="string-length(normalize-space($unc))"/>
						<xsl:choose>
							<xsl:when test="$uncl = 0"> "MISSING" </xsl:when>
							<xsl:otherwise>
								<xsl:value-of select="$gas/oa:uncertainty"/>
							</xsl:otherwise>
						</xsl:choose>
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> WMO Traceability: </fo:inline>
						<xsl:value-of select="$gas/oa:traceabilityToWmoStandards"/>
					</fo:block>
				</fo:table-cell>
			</fo:table-row>
			<xsl:if test="$num &lt;= $count">
				<xsl:call-template name="std_gas">
					<xsl:with-param name="std" select="$std"/>
					<xsl:with-param name="num" select="$num + 1"/>
					<xsl:with-param name="count" select="$count"/>
				</xsl:call-template>
			</xsl:if>
		</xsl:if>
	</xsl:template>

	<!-- Common variable fields. -->
	<!-- xsl:template match="oa:variable" -->
	<xsl:template name="special_variable">
		<xsl:param name="var"/>
		<xsl:param name="varName"/>
		<xsl:param name="specialCase"/>
		<xsl:comment> template match variable <xsl:value-of select="$varName"/></xsl:comment>
		<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
			<fo:block>
				<fo:inline font-weight="bold">
					<xsl:value-of select="$varName"/>
				</fo:inline>
			</fo:block>
		</fo:table-cell>
		<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
			<xsl:choose>
				<xsl:when test="$var != ''">
					<!--
fullName>var1 full name
datasetVarName>var1_abbrev
observationType>profile
units>var1 units
uncertainty>var1 uncertainty
qcFlag>
	scheme>SEADATANET
	description>Yes
	qcFlagVarName>var1_qc_abbrev
methodReference>var1 method
variationsFromMethod>var1 changes to method
samplingInstrument>water collection with a water sampler (e.g. Niskin)
analyzingInstrument>var1 analyzer
detailedAnalyzingInfo>var1 analyzing info
fieldReplicateHandling>1
				  -->
					<fo:block>
						<fo:inline font-weight="bold"> Name: </fo:inline>
						<xsl:value-of select="$var/oa:datasetVarName"/>
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> Description: </fo:inline>
						<xsl:value-of select="$var/oa:fullName"/>
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> Unit: </fo:inline>
						<xsl:value-of select="$var/oa:units"/>
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> Measurement Uncertainty: </fo:inline>
						<xsl:value-of select="$var/oa:uncertainty"/>
					</fo:block>
					<xsl:if test="$var/oa:samplingInstrument != ''">
						<fo:block>
							<fo:inline font-weight="bold"> Sampling Instrument: </fo:inline>
							<xsl:value-of select="$var/oa:samplingInstrument"/>
							<!-- Sampling location: in text -->
						</fo:block>
					</xsl:if>
					<!-- variable/detailedInfo in OME2CDIAC conversion -->
					<xsl:variable name="loc" select="fn:getDaiString(., 'Sampling location:')"/>
					<xsl:if test="$loc != ''">
						<fo:block>
							<fo:inline font-weight="bold"> Location: </fo:inline>
							<xsl:value-of select="$loc"/>
						</fo:block>
					</xsl:if>
					<fo:block>
						<fo:inline font-weight="bold"> Sensor: </fo:inline>
						<xsl:value-of select="$var/oa:analyzingInstrument"/>
					</fo:block>
					<!--
					<fo:block>
						<fo:inline font-weight="bold"> Manufacturer: </fo:inline>
						<xsl:value-of select="fn:getAnalInstrString(., 'Manufacturer:')"/>
						<!-x- Manufacturer: in text -x->
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> Model: </fo:inline>
						<xsl:value-of select="fn:getAnalInstrString(., 'Model:')"/>
						<!-x- Model: in text -x->
					</fo:block>
					<fo:block> // Redundant, unless it's sensor uncertainty
						<fo:inline font-weight="bold"> Uncertainty: </fo:inline>
						<xsl:value-of select="$var/oa:uncertainty"/>
					</fo:block>
-->
					<fo:block>
						<fo:inline font-weight="bold"> Calibration Method: </fo:inline>
						<!--  <xsl:value-of select="fn:getAnalInstrString(., 'Calibration:')"/> -->
						<xsl:value-of select="$var/oa:standardization/oa:description"/>
					</fo:block>
					<fo:block>
						<fo:inline font-weight="bold"> Calibration Frequency: </fo:inline>
						<!--  <xsl:value-of select="fn:getAnalInstrString(., 'Calibration:')"/> -->
						<xsl:value-of select="$var/oa:standardization/oa:frequency"/>
					</fo:block>
					<!--
					<xsl:choose>
						<xsl:when test="$specialCase = 'PRES_ATM'">
							<fo:block>
								<!-X- In the original format, Normalized was just after Location: above. -X->
								<fo:inline font-weight="bold"> Normalized to Sea Level: </fo:inline>
								<xsl:variable name="normalized" select="fn:getDaiString(., 'Normalized:')"/>
								<xsl:choose>
									<xsl:when test="$normalized != ''">
										<xsl:value-of select="$normalized"/>
									</xsl:when>
									<xsl:otherwise> N/A </xsl:otherwise>
								</xsl:choose>
							</fo:block>
						</xsl:when>
						<xsl:otherwise/>
					</xsl:choose>
                    -->
					<fo:block>
						<fo:inline font-weight="bold"> Comments: </fo:inline>
						<xsl:value-of select="$var/oa:detailedAnalyzingInfo"/>
						<!--
						<xsl:value-of
							select="fn:getTheRestAfter($var/oa:analyzingInstrument, 'Calibration:')"
						/> -->
					</fo:block>
				</xsl:when>
				<xsl:otherwise>
					<fo:block>
						<fo:inline> Not Found. </fo:inline>
					</fo:block>
				</xsl:otherwise>
			</xsl:choose>
		</fo:table-cell>
	</xsl:template>

	<xsl:template match="/oa:oads_metadata">

		<!-- oads_metadata currently has all CO2 details in the first element.  In theory. -->
		<xsl:variable name="co2_var"
			select="/oa:oads_metadata/oa:variables/oa:variable[@xsi:type = 'co2_socat'][1]"/>
		<xsl:variable name="actexpocode">
			<xsl:value-of select="oa:expocodes/oa:expocode"/>
		</xsl:variable>
		<xsl:variable name="altexpocode">
			<xsl:value-of select="oa:cruiseIds/oa:cruiseId"/>
			<!-- assuming only 1 cruiuseId -->
		</xsl:variable>
		<xsl:variable name="expocode">
			<xsl:choose>
				<xsl:when test="$actexpocode != ''">
					<xsl:value-of select="$actexpocode"/>
				</xsl:when>
				<xsl:otherwise>
					<xsl:value-of select="$altexpocode"/>
				</xsl:otherwise>
			</xsl:choose>
		</xsl:variable>

		<xsl:variable name="dataSubmitterName">
			<xsl:value-of select="oa:dataSubmitter/oa:name/oa:last"/>, <xsl:value-of
				select="oa:dataSubmitter/oa:name/oa:first"/>
		</xsl:variable>

		<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">

			<!-- defines the layout master -->
			<fo:layout-master-set>
				<fo:simple-page-master master-name="masterpage" page-height="11.0in" page-width="8.5in"
					margin-top="0.25in" margin-bottom="0.25in" margin-left="0.25in" margin-right="0.25in"
					font-size="11pt">
					<fo:region-body/>
				</fo:simple-page-master>
			</fo:layout-master-set>

			<!-- starts actual layout -->
			<fo:page-sequence master-reference="masterpage">
				<fo:flow flow-name="xsl-region-body">

					<fo:table table-layout="fixed" width="100%">
						<fo:table-column column-width="1.75in"/>
						<fo:table-column column-width="6.25in"/>
						<fo:table-body>
							<!--  text-align="end" -->
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Dataset Expocode </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold">
											<xsl:value-of select="$expocode"/>
										</fo:inline>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>

							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Dataset </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline/> <!-- section start -->
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
                            
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline font-weight="bold"> Title: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
                    <xsl:value-of select="oa:title"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
                            
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline font-weight="bold"> Description: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
                    <xsl:value-of select="oa:abstract"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
                            
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Primary Contact </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Name: </fo:inline>
										<xsl:value-of select="$dataSubmitterName"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Organization: </fo:inline>
										<xsl:value-of select="oa:dataSubmitter/oa:organization"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Address: </fo:inline>
										<xsl:value-of
											select="oa:dataSubmitter/oa:contactInfo/oa:address/oa:deliveryPoint"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Phone: </fo:inline>
										<xsl:value-of select="oa:dataSubmitter/oa:contactInfo/oa:phone"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Email: </fo:inline>
										<xsl:value-of select="oa:dataSubmitter/oa:contactInfo/oa:email"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>

							<xsl:for-each select="oa:investigators/oa:investigator">
								<xsl:variable name="investigatorName">
									<xsl:value-of select="oa:name/oa:last"/>, <xsl:value-of select="oa:name/oa:first"
									/>
								</xsl:variable>

								<fo:table-row>
									<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
										<fo:block>
											<fo:inline font-weight="bold"> Investigator </fo:inline>
										</fo:block>
									</fo:table-cell>
									<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
										<fo:block>
											<fo:inline font-weight="bold"> Name: </fo:inline>
											<xsl:value-of select="$investigatorName"/>
										</fo:block>
										<fo:block>
											<fo:inline font-weight="bold"> Organization: </fo:inline>
											<xsl:value-of select="oa:organization"/>
										</fo:block>
										<fo:block>
											<fo:inline font-weight="bold"> Address: </fo:inline>
											<xsl:value-of select="oa:contactInfo/oa:address/oa:deliveryPoint"/>
										</fo:block>
										<fo:block>
											<fo:inline font-weight="bold"> Phone: </fo:inline>
											<xsl:value-of select="oa:contactInfo/oa:phone"/>
										</fo:block>
										<fo:block>
											<fo:inline font-weight="bold"> Email: </fo:inline>
											<xsl:value-of select="oa:contactInfo/oa:email"/>
										</fo:block>
										<fo:block>
											<fo:inline> </fo:inline>
										</fo:block>
									</fo:table-cell>
								</fo:table-row>
							</xsl:for-each>

							<xsl:for-each select="oa:fundingInfo/oa:source">
								<xsl:variable name="source" select="."/>
    							<fo:table-row>
    								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
    									<fo:block >
    										<fo:inline font-weight="bold"> Funding: </fo:inline>
                      </fo:block>
                    </fo:table-cell>
    								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
                      <fo:block>
                        <fo:inline font-weight="bold">Agency:</fo:inline>
											  <xsl:value-of select="$source/oa:agency"/>
                      </fo:block>
    									<fo:block >
                        <fo:inline font-weight="bold">Title:</fo:inline>
											  <xsl:value-of select="$source/oa:title"/>
    									</fo:block>
    									<fo:block >
                        <fo:inline font-weight="bold">Grant ID:</fo:inline>
											  <xsl:value-of select="$source/oa:identifier"/>
    									</fo:block>
    								</fo:table-cell>
    							</fo:table-row>
							</xsl:for-each>
							<!--
									<fo:block>
										<fo:inline font-weight="bold"> Initial Submission
											(yyyymmdd): </fo:inline>
										<xsl:value-of
											select="Dataset_Info/Submission_Dates/Initial_Submission"/>
										<!-X-  not currently in OADS metadata -X->
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Revised Submission
											(yyyymmdd): </fo:inline>
										<xsl:value-of
											select="Dataset_Info/Submission_Dates/Revised_Submission"/>
										<!-X- ditto -X->
									</fo:block>
-->

							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Campaign/Cruise </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Expocode: </fo:inline>
										<xsl:value-of select="$expocode"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Cruise ID: </fo:inline>
										<xsl:value-of select="oa:cruiseIds/oa:cruiseId"/>
										<!-- X ME issue turns into multiple <cruiseId> elements -->
									</fo:block>
             <!-- This is for OME conversions
									<fo:block> 
										<fo:inline font-weight="bold"> Campaign/Cruise Info: </fo:inline>
										<xsl:value-of select="fn:getSupplString(., 'Cruise Info:')"/>
									</fo:block>
             --> 
									<fo:block>
										<fo:inline font-weight="bold"> Platform Name: </fo:inline>
										<xsl:value-of select="oa:platforms/oa:platform/oa:name"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Platform Type: </fo:inline>
										<xsl:value-of select="oa:platforms/oa:platform/oa:type"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Platform Code: </fo:inline>
										<xsl:value-of select="oa:platforms/oa:platform/oa:identifier"/>
                    <xsl:if test="oa:platforms/oa:platform/oa:identifier/@type !=  ''">
                        <xsl:text> (</xsl:text>
                        <xsl:value-of select="oa:platforms/oa:platform/oa:identifier/@type"/>
                        <xsl:text>)</xsl:text>
                    </xsl:if>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Platform Owner: </fo:inline>
										<xsl:value-of select="oa:platforms/oa:platform/oa:owner"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> CO2 Instrument Type: </fo:inline>
										<xsl:variable name="supInfoCo2Instrument"
											select="fn:getSupplString(., 'CO2 Instrument Type:')"/>
										<xsl:choose>
											<xsl:when test="$supInfoCo2Instrument != ''">
												<xsl:value-of select="$supInfoCo2Instrument"/>
											</xsl:when>
											<xsl:otherwise>
												<xsl:value-of select="$co2_var/oa:analyzingInstrument"/>
											</xsl:otherwise>
										</xsl:choose>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
                            
									<!--									<fo:block>
										<fo:inline font-weight="bold"> Survey Type: </fo:inline>
										<xsl:value-of select="fn:getSupplString(., 'Experiment Type:')"/>
									</fo:block>
									<fo:block>
										<fo:inline> </fo:inline>
									</fo:block>
-->

							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Coverage </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Start Date (yyyymmdd): </fo:inline>
										<xsl:value-of select="oa:temporalExtents/oa:startDate"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> End Date (yyyymmdd): </fo:inline>
										<xsl:value-of select="oa:temporalExtents/oa:endDate"/>
									</fo:block>
									<xsl:choose>
										<xsl:when test="oa:spatialExtents/oa:location != ''">
											<fo:block>
												<fo:inline font-weight="bold"> Station Longitude: </fo:inline>
												<xsl:value-of select="oa:spatialExtents/oa:location/oa:longitude"/>
											</fo:block>
											<fo:block>
												<fo:inline font-weight="bold"> Station Latitude: </fo:inline>
												<xsl:value-of select="oa:spatialExtents/oa:location/oa:latitude"/>
											</fo:block>
										</xsl:when>
										<xsl:when test="oa:spatialExtents/oa:bounds != ''">
											<fo:block>
												<fo:inline font-weight="bold"> Westernmost Longitude: </fo:inline>
												<xsl:variable name="westlon">
													<xsl:value-of select="oa:spatialExtents/oa:bounds/oa:westernBounds"/>
												</xsl:variable>
												<xsl:if test="$westlon != ''">
													<xsl:choose>
														<xsl:when test="$westlon &lt; 0.0">
															<xsl:value-of select="0.0 - $westlon"/> W </xsl:when>
														<xsl:otherwise>
															<xsl:value-of select="$westlon"/> E </xsl:otherwise>
													</xsl:choose>
												</xsl:if>
											</fo:block>
											<fo:block>
												<fo:inline font-weight="bold"> Easternmost Longitude: </fo:inline>
												<xsl:variable name="eastlon">
													<xsl:value-of select="oa:spatialExtents/oa:bounds/oa:easternBounds"/>
												</xsl:variable>
												<xsl:if test="$eastlon != ''">
													<xsl:choose>
														<xsl:when test="$eastlon &lt; 0.0">
															<xsl:value-of select="0.0 - $eastlon"/> W </xsl:when>
														<xsl:otherwise>
															<xsl:value-of select="$eastlon"/> E </xsl:otherwise>
													</xsl:choose>
												</xsl:if>
											</fo:block>
											<fo:block>
												<fo:inline font-weight="bold"> Northernmost Latitude: </fo:inline>
												<xsl:variable name="northlat">
													<xsl:value-of select="oa:spatialExtents/oa:bounds/oa:northernBounds"/>
												</xsl:variable>
												<xsl:if test="$northlat != ''">
													<xsl:choose>
														<xsl:when test="$northlat &lt; 0.0">
															<xsl:value-of select="0.0 - $northlat"/> S </xsl:when>
														<xsl:otherwise>
															<xsl:value-of select="$northlat"/> N </xsl:otherwise>
													</xsl:choose>
												</xsl:if>
											</fo:block>
											<fo:block>
												<fo:inline font-weight="bold"> Southernmost Latitude: </fo:inline>
												<xsl:variable name="southlat">
													<xsl:value-of select="oa:spatialExtents/oa:bounds/oa:southernBounds"/>
												</xsl:variable>
												<xsl:if test="$southlat != ''">
													<xsl:choose>
														<xsl:when test="$southlat &lt; 0.0">
															<xsl:value-of select="0.0 - $southlat"/> S </xsl:when>
														<xsl:otherwise>
															<xsl:value-of select="$southlat"/> N </xsl:otherwise>
													</xsl:choose>
												</xsl:if>
											</fo:block>
										</xsl:when>
										<xsl:otherwise/>
									</xsl:choose>
									<!--							<xsl:for-each select="Cruise_Info/Experiment/Cruise/Ports_of_Call">  -->
									<!-- How will this present with multiple Ports of Call ?
									<fo:block>
										<fo:inline font-weight="bold"> Port of Call: </fo:inline>
										<xsl:value-of select="fn:getSupplString(., 'Port of Call:')"/>
										<!-X- Port of Call: in text -X->
									</fo:block>
                     -->
									<!--							</xsl:for-each>	-->
								</fo:table-cell>
							</fo:table-row>

							<!-- simple variables -->
							<xsl:for-each select="oa:variables/oa:variable">
								<xsl:variable name="var" select="."/>
								<xsl:variable name="isExcluded" select="fn:isSSS($var) or fn:isSST($var)"/>
								<xsl:variable name="type" select="@xsi:type"/>
								<xsl:variable name="fullName" select="./oa:fullName/text()"/>
								<!--								<xsl:choose>
									<xsl:when test="$type or $isExcluded"/>
									<xsl:otherwise>
-->
								<fo:table-row>
									<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
										<fo:block>
											<fo:inline font-weight="bold"> Variable </fo:inline>
										</fo:block>
									</fo:table-cell>
									<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
										<fo:block>
											<fo:inline font-weight="bold"> Name: </fo:inline>
											<xsl:value-of select="oa:datasetVarName"/>
										</fo:block>
										<fo:block>
											<fo:inline font-weight="bold"> Description: </fo:inline>
											<xsl:value-of select="oa:fullName"/>
										</fo:block>
										<fo:block>
											<fo:inline font-weight="bold"> Unit: </fo:inline>
											<xsl:value-of select="oa:units"/>
										</fo:block>
										<fo:block>
											<fo:inline font-weight="bold"> Uncertainty: </fo:inline>
											<xsl:value-of select="oa:uncertainty"/>
										</fo:block>
									</fo:table-cell>
								</fo:table-row>
								<!--									</xsl:otherwise>
								</xsl:choose>
-->
							</xsl:for-each>

							<xsl:comment> end variables </xsl:comment>

							<!-- SST -->
							<xsl:variable name="sst_var" select="fn:getSST(.)"/>
							<!--							<xsl:choose>
								<xsl:when test="$sst_var != ''"> -->
							<xsl:comment> apply templates sst_var </xsl:comment>
							<fo:table-row>
								<xsl:call-template name="special_variable">
									<xsl:with-param name="var" select="$sst_var"/>
									<xsl:with-param name="varName"> Sea Surface Temperature </xsl:with-param>
									<xsl:with-param name="specialCase"/>
								</xsl:call-template>
							</fo:table-row>
							<!--								</xsl:when>
								<xsl:otherwise>
									<xsl:comment> SST Not Found </xsl:comment>
								</xsl:otherwise>
							</xsl:choose> -->

							<!-- SSS -->
							<xsl:variable name="sss_var" select="fn:getSSS(.)"/>
							<xsl:comment> call templates sss_var </xsl:comment>
							<fo:table-row>
								<xsl:call-template name="special_variable">
									<xsl:with-param name="var" select="$sss_var"/>
									<xsl:with-param name="varName"> Sea Surface Salinity </xsl:with-param>
									<xsl:with-param name="specialCase"/>
								</xsl:call-template>
							</fo:table-row>

							<!-- SSP -->
							<xsl:variable name="ssp_var" select="fn:getSSP(.)"/>
							<xsl:comment> call templates ssp_var </xsl:comment>
							<fo:table-row>
								<xsl:call-template name="special_variable">
									<xsl:with-param name="var" select="$ssp_var"/>
									<xsl:with-param name="varName"> Sea Surface Pressure </xsl:with-param>
									<xsl:with-param name="specialCase">PRES_ATM</xsl:with-param>
								</xsl:call-template>
							</fo:table-row>

							<xsl:variable name="tequ_var" select="fn:getT_Equ(.)"/>
							<xsl:variable name="pequ_var" select="fn:getP_Equ(.)"/>

							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block/>
								</fo:table-cell>
							</fo:table-row>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> CO2 Information </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block> </fo:block>
								</fo:table-cell>
							</fo:table-row>
                            <!-- _____________ -->
							<!--
									<fo:block>
										<fo:inline font-weight="bold"> CO2 Instrument Type: </fo:inline>
										<xsl:variable name="supInfoCo2Instrument"
											select="fn:getSupplString(., 'CO2 Instrument Type:')"/>
										<xsl:choose>
											<xsl:when test="$supInfoCo2Instrument != ''">
												<xsl:value-of select="$supInfoCo2Instrument"/>
											</xsl:when>
											<xsl:otherwise>
												<xsl:value-of select="$co2_var/oa:analyzingInstrument"/>
											</xsl:otherwise>
										</xsl:choose>
									</fo:block>
									-->
                            <!-- _____________ -->
							<!-- measured variables -->
							<!-- uncertainty -->
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block> </fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Location of Seawater Intake: </fo:inline>
										<xsl:value-of select="$co2_var/oa:locationSeawaterIntake"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Depth of Seawater Intake: </fo:inline>
										<xsl:value-of select="$co2_var/oa:depthSeawaterIntake"/>
									</fo:block>
									<xsl:if test="$co2_var/oa:samplingInstrument != ''">
										<fo:block>
											<fo:inline font-weight="bold"> Sampling Instrument: </fo:inline>
											<xsl:value-of select="$co2_var/oa:samplingInstrument"/>
										</fo:block>
									</xsl:if>
									<xsl:if test="$co2_var/oa:analyzingInstrument != ''">
										<fo:block>
											<fo:inline font-weight="bold"> Analyzing Instrument: </fo:inline>
											<xsl:value-of select="$co2_var/oa:analyzingInstrument"/>
										</fo:block>
									</xsl:if>
                                    <!--
									<xsl:if test="$co2_var/oa:detailedAnalyzingInfo != ''">
										<fo:block>
											<fo:inline font-weight="bold"> Method Reference: </fo:inline>
											<xsl:value-of select="$co2_var/oa:detailedAnalyzingInfo"/>
										</fo:block>
									</xsl:if>  
									-->
								</fo:table-cell>
							</fo:table-row>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline> Method Description: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell>
									<fo:block>
										<fo:inline font-weight="bold"> Reference: </fo:inline>
									  <xsl:value-of select="$co2_var/oa:detailedAnalyzingInfo"/>
											<!-- NOTE!
										<xsl:choose>
                      The Excel sheet has:
                        - [174] "Analyzing information with citation (SOP etc.)" 
                            -> "Method Reference with Citation (SOP etc)"
                              -> <detailedAnalyzingInformation>
                        - [@208]"Method to calculate pCO2 from xCO2 (reference)"
                            -> "[same]"
                              -> <calculationMethodFor_pCO2>
                        - [@209]"Method to calculate fCO2 from pCO2 (reference)"
                            -> "[same]"
                              -> <calculationMethodFor_fCO2>
                        - [199] "Method reference (citation)"
                            -> N/A
                              -> <methodReference>
                        So it's possible to have both 

											<xsl:when test="$co2_var/oa:methodReference != ''">
												<xsl:value-of select="$co2_var/oa:methodReference"/>
											</xsl:when>
											<xsl:otherwise>
												<xsl:value-of select="$co2_var/oa:detailedAnalyzingInformation"/>
											</xsl:otherwise>
										</xsl:choose>
                      -->
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Changes from SOP: </fo:inline>
										<xsl:value-of select="$co2_var/oa:variationsFromMethod"/>
									</fo:block>
                                    <!--
									<xsl:if test="$co2_var/oa:detailedAnalyzingInformation != ''">
										<fo:block>
											<fo:inline font-weight="bold"> Additional Info: </fo:inline>
											<xsl:value-of select="$co2_var/oa:detailedAnalyzingInformation"/>
										</fo:block>
									</xsl:if>
                                      -->
									<xsl:if test="$co2_var/oa:calculationMethodFor_pCO2 != ''">
										<fo:block>
											<fo:inline font-weight="bold"> pCO2 Calculation Method: </fo:inline>
											<xsl:value-of select="$co2_var/oa:calculationMethodFor_pCO2"/>
										</fo:block>
									</xsl:if>
									<xsl:if test="$co2_var/oa:calculationMethodFor_fCO2 != ''">
										<fo:block>
											<fo:inline font-weight="bold"> fCO2 Calculation Method: </fo:inline>
											<xsl:value-of select="$co2_var/oa:calculationMethodFor_fCO2"/>
										</fo:block>
									</xsl:if>
									<fo:block>
										<fo:inline font-weight="bold"> CO2 Report Temperature: </fo:inline>
										<xsl:value-of select="$co2_var/oa:co2ReportTemperature"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Temperature Correction: </fo:inline>
										<xsl:value-of select="$co2_var/oa:temperatureCorrectionMethod"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Gas Drying Method: </fo:inline>
										<xsl:value-of select="$co2_var/oa:co2GasDryingMethod"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Water Vapor Correction: </fo:inline>
										<xsl:value-of select="$co2_var/oa:waterVaporCorrection"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
							<xsl:variable name="equ" select="$co2_var/oa:equilibrator"/>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline> Equilibrator: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Type: </fo:inline>
										<xsl:value-of select="$equ/oa:type"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Volume: </fo:inline>
										<xsl:value-of select="$equ/oa:volume"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Vented: </fo:inline>
										<xsl:value-of select="$equ/oa:vented"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Water Flow Rate: </fo:inline>
										<xsl:value-of select="$equ/oa:waterFlowRate"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Gas Flow Rate: </fo:inline>
										<xsl:value-of select="$equ/oa:gasFlowRate"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Temp Measurement: </fo:inline>
										<xsl:value-of select="$equ/oa:temperatureMeasurement/oa:method"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Temp Sensor Calibration: </fo:inline>
										<xsl:value-of select="$equ/oa:temperatureMeasurement/oa:sensor/oa:calibration"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Pressure Measurement: </fo:inline>
										<xsl:value-of select="$equ/oa:pressureMeasurement/oa:method"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Pressure Sensor Calibration: </fo:inline>
										<xsl:value-of select="$equ/oa:pressureMeasurement/oa:sensor/oa:calibration"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline> Total Pressure: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Method: </fo:inline>
										<xsl:value-of select="$co2_var/oa:totalMeasurementPressure/oa:method"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Uncertainty: </fo:inline>
										<xsl:value-of select="$co2_var/oa:totalMeasurementPressure/oa:uncertainty"/>
                    <xsl:text>; </xsl:text>
										<xsl:value-of select="$co2_var/oa:totalMeasurementPressure/oa:comments"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline> Gas Detector: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<xsl:choose>
										<xsl:when
											test="$co2_var/oa:gasDetector/oa:manufacturer and $co2_var/oa:gasDetector/oa:model">
											<fo:block>
												<fo:inline font-weight="bold"> Manufacturer: </fo:inline>
												<xsl:value-of select="$co2_var/oa:gasDetector/oa:manufacturer"/>
											</fo:block>
											<fo:block>
												<fo:inline font-weight="bold"> Model: </fo:inline>
												<xsl:value-of select="$co2_var/oa:gasDetector/oa:model"/>
											</fo:block>
											<xsl:if test="$co2_var/oa:gasDetector/oa:type != ''">
												<fo:block>
													<fo:inline font-weight="bold"> Type: </fo:inline>
													<xsl:value-of select="$co2_var/oa:gasDetector/oa:type"/>
												</fo:block>
											</xsl:if>
										</xsl:when>
										<xsl:otherwise>
											<fo:block>
												<fo:inline font-weight="bold"> Analyzing Instrument: </fo:inline>
												<xsl:value-of select="$co2_var/oa:analyzingInstrument"/>
											</fo:block>
										</xsl:otherwise>
									</xsl:choose>
									<fo:block>
										<fo:inline font-weight="bold"> Resolution: </fo:inline>
										<xsl:value-of select="$co2_var/oa:gasDetector/oa:resolution"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Uncertainty: </fo:inline>
										<xsl:value-of select="$co2_var/oa:gasDetector/oa:uncertainty"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline> Detector Calibration: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Method: </fo:inline>
										<xsl:value-of select="$co2_var/oa:standardization/oa:description"/>
									</fo:block>
									<fo:block>
										<fo:inline font-weight="bold"> Frequency: </fo:inline>
										<xsl:value-of select="$co2_var/oa:standardization/oa:frequency"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
							<xsl:variable name="std" select="$co2_var/oa:standardization"/>
							<xsl:variable name="stdCount" select="count($std/oa:standardGas)"/>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block text-align="end">
										<fo:inline> Standard Gases: </fo:inline>
									</fo:block>
								</fo:table-cell>
								<xsl:choose>
									<xsl:when test="$stdCount = 0">
										<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
											<fo:block text-align="start">
												<xsl:text>Not Found.</xsl:text>
											</fo:block>
										</fo:table-cell>
									</xsl:when>
									<xsl:otherwise>
										<fo:table-cell>
											<fo:block/>
										</fo:table-cell>
									</xsl:otherwise>
								</xsl:choose>
							</fo:table-row>
							<xsl:if test="$stdCount &gt; 0">
								<xsl:call-template name="std_gas">
									<xsl:with-param name="std" select="$std"/>
									<xsl:with-param name="num" select="1"/>
									<xsl:with-param name="count" select="count($std/oa:standardGas)"/>
								</xsl:call-template>
							</xsl:if>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block/>
								</fo:table-cell>
							</fo:table-row>
							<fo:table-row>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline font-weight="bold"> Supplemental Information </fo:inline>
									</fo:block>
								</fo:table-cell>
								<fo:table-cell border-width="6pt" border-style="solid" border-color="white">
									<fo:block>
										<fo:inline>
											<xsl:value-of select="oa:supplementalInfo"/>
										</fo:inline>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>

							<xsl:comment>This is the end</xsl:comment>
							<!--  
        <oa:variable xsi:type="co2_socat" name="co2 1 abbrev">
            <oa:fullName>
            <oa:datasetVarName>
            <oa:measuredOrCalculated>
            <oa:observationType>
            <oa:units>
            <oa:uncertainty>
            <oa:qcFlag>
                <oa:scheme>
                <oa:description>
                <oa:qcFlagVarName>
            <oa:/qcFlag>
            <oa:researcher>
                <oa:name>
                <oa:organization>
            <oa:/researcher>
            <oa:methodReference>
            <oa:variationsFromMethod>
            <oa:calculationMethod>
                <oa:description>
            <oa:/calculationMethod>
            <oa:samplingInstrument>
            <oa:analyzingInstrument>
            <oa:detailedAnalyzingInfo>
            <oa:standardization>
                <oa:description>
                <oa:frequency>
                <oa:standardGas>
                    <oa:manufacturer>
                    <oa:concentration>
                    <oa:uncertainty>
                    <oa:traceabilityToWmoStandards>
                <oa:/standardGas>
                <oa:standardGas>
                    <oa:manufacturer>
                    <oa:concentration>
                    <oa:uncertainty>
                    <oa:traceabilityToWmoStandards>
                <oa:/standardGas>
                <oa:standardGas>
                    <oa:manufacturer>
                    <oa:concentration>
                    <oa:uncertainty>
                    <oa:traceabilityToWmoStandards>
                <oa:/standardGas>
            <oa:/standardization>
            <oa:gasDetector>
                <oa:manufacturer>
                <oa:model>
                <oa:resolution>
                <oa:uncertainty>
            <oa:/gasDetector>
            <oa:waterVaporCorrection>
            <oa:temperatureCorrectionMethod>
            <oa:calculationMethodFor_pCO2>
            <oa:calculationMethodFor_fCO2>
            <oa:co2ReportTemperature>
            <oa:locationSeawaterIntake>
            <oa:depthSeawaterIntake>
            <oa:equilibrator>
                <oa:type>
                <oa:volume>
                <oa:vented>
                <oa:waterFlowRate>
                <oa:gasFlowRate>
                <oa:temperatureMeasurement>
                    <oa:method>
                    <oa:sensor>
                        <oa:calibration>
                    <oa:/sensor>
                    <oa:uncertainty>
                <oa:/temperatureMeasurement>
                <oa:pressureMeasurement>
                    <oa:method>
                    <oa:sensor>
                        <oa:calibration>
                    <oa:/sensor>
                <oa:/pressureMeasurement>
            <oa:/equilibrator>
            <oa:co2GasDryingMethod>
            <oa:totalMeasurementPressure>
                <oa:method>
                <oa:uncertainty>
            <oa:/totalMeasurementPressure>
        <oa:/variable>
-->
							<!-- This is the end. -->
						</fo:table-body>
					</fo:table>
				</fo:flow>
			</fo:page-sequence>
		</fo:root>

	</xsl:template>
</xsl:stylesheet>
