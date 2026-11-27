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
 * Class that encapsulates an NSAP resource record (as defined in IETF RFC1706 -
 * which supercedes the format in RFC1348).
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

public class NSAP extends DNSRR
{

  /** Internal representation of the NSAP within resource record. */
  private int[] rawNSAP = new int[20];
  private int NSAP_length;
  private String NSAP_value;




  /**
   * Decode the Resource Record and extract the NSAP value.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    // Set length of NSAP and initialise string representation of NSAP
    NSAP_length = rdLen;
    NSAP_value = "";

    // Read in 'rdLen bytes from RR and add into NSAP (raw and string)
    for( int i = 0; i < NSAP_length; ++i )
    {
      rawNSAP[i] = dnsIn.readByte();
      NSAP_value += Integer.toHexString( rawNSAP[i] );
    }
  }




  /**
   * Return the NSAP value within the resource record.
   * 
   * @return The NSAP value as a string.
   */
  public String getNSAP_value()
  {
    return "0x" + NSAP_value;
  }




  /**
   * Format the contents of the DNS NSAP resource record as a string.
   * 
   * @return A text string, six lines long, with the contents of the DNS NSAP
   *         resource record. For example:
   * 
   * <PRE>
   * 
   * Name : foo.bar.com Type : NSAP (22) Class : IN (1) TTL : 99 seconds
   *         (0d, 0h, 1m, 39s) Length : 21 bytes <b>NSAP value :
   *         0x47000580ffff0000003210999911112222333344 </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  NSAP value  : " + getNSAP_value();
  }
}