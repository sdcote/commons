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
 * Class that encapsulates a DNS ISDN resource record (as defined in IETF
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

public class ISDN extends DNSRR
{
  private String ISDN_address;
  private String subaddress; // NOTE: This is optional, so could be null.




  /**
   * Decode the Resource Record and extract the ISDN address and optional
   * subaddress.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    ISDN_address = dnsIn.readString();
    subaddress = dnsIn.readString();
  }




  /**
   * Return the ISDN address within the resource record.
   * 
   * @return The ISDN address as a string.
   */
  public String getISDN_address()
  {
    return ISDN_address;
  }




  /**
   * Return the subaddress within the resource record.
   * 
   * @return The subaddress as a string.
   */
  public String getsubaddress()
  {
    return subaddress;
  }




  /**
   * Format the contents of the DNS ISDN resource record as a string.
   * 
   * @return A text string, seven lines long, with the contents of the DNS ISDN
   *         resource record. For example:
   * 
   * <PRE>
   * 
   * Name : sh.Prime.com. Type : ISDN (20) Class : IN (1) TTL : 99
   *         seconds (0d, 0h, 1m, 39s) Length : 20 bytes <b>Address :
   *         150862028003217 Subaddress : 004 </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  { // [SMP] String representation changed to fit
    // in with my requirements.
    return super.toString() + "  Address    : " + getISDN_address() + "\n" + "  Subaddress : " + getsubaddress();
  }
}