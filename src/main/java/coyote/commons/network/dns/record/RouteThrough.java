/*
 * $Id:$
 *
 * Copyright (C) 2004 Stephan D. Cote' - All rights reserved.
 */
package coyote.commons.network.dns.record;

import java.io.IOException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates a Route Through resource record (as defined in IETF
 * RFC1183).
 * <P>
 * This class should <b>not </b> be instantiated directly. Rather, whilst
 * processing a stream of resource records from a DNS server, you should:
 * <UL>
 * <LI>Determine the type of the resource record (e.g. 'rrType')
 * <LI>Obtain a class object corresponding to the type of record
 * <LI>Instantiate a DNSRR record of the particular sub-class.
 * <LI>Call the init() method of the new class, which in turn establishes the
 * common fields and calls the decode() method of the appropriate sub-class to
 * read the type-specific fields.
 * </UL>
 * <P>
 * For instance:
 * 
 * <PRE>
 * 
 * Class theClass = Class.forName( myPackage + "record." + DNS.typeName( rrType
 * )); DNSRR rr = (DNSRR)theClass.newInstance(); rr.init( rrName, rrType,
 * rrClass, rrTTL, rrDataLen, rrDNSIn );
 * 
 * </PRE>
 * 
 * @version $Revision: $
 */

public class RouteThrough extends DNSRR
{
  private int preference;
  private String intermediateHost;




  /**
   * Decode the Resource Record and extract the preference and intermediate
   * host.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    preference = dnsIn.readShort();
    intermediateHost = dnsIn.readDomainName();
  }




  /**
   * Return the preference within the resource record.
   * 
   * @return The preference as an integer.
   */
  public int getPreference()
  {
    return preference;
  }




  /**
   * Return the intermediate host within the resource record.
   * 
   * @return The intermediate host as a string.
   */
  public String getIntermediateHost()
  {
    return intermediateHost;
  }




  /**
   * Format the contents of the DNS RouteThrough resource record as a string.
   * 
   * @return A text string, seven lines long, with the contents of the DNS
   *         RouteThrough resource record. For example:
   * 
   * <PRE>
   * 
   * Name : sh.prime.com Type : RouteThrough (21) Class : IN (1) TTL :
   *         99 seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>Preference : 10
   *         Intermediate Host : relay.prime.com </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Preference        : " + getPreference() + "\n" + "  Intermediate Host : " + getIntermediateHost();
  }
}