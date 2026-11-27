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
 * Class that encapsulates a DNS CanonicalName resource record.
 * <p>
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
 */
public class CanonicalName extends DNSRR
{

  /** Internal representation of the canonical name within resource record. */
  private String CName;




  /**
   * Decode the Resource Record and extract the canonical name.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    CName = dnsIn.readDomainName();
  }




  /**
   * Return the canonical name within the resource record.
   * 
   * @return The canonical name as a string.
   */
  public String getCName()
  {
    return CName;
  }




  /**
   * Format the contents of the DNS CanonicalName resource record as a string.
   * 
   * @return A text string, six lines long, with the contents of the DNS
   *         CanonicalName resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.microsoft.com Type : CanonicalName (5) Class : IN (1)
   *         TTL : 4339 seconds (0d, 1h, 12m, 19s) Length : 26 bytes <b>Data :
   *         www.microsoft.akadns.net </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Data   : " + CName;
  }
}