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
 * Class that encapsulates a DNS Null resource record. It is based on code from:
 * 
 * <PRE>
 * 
 * Java Network Programming, Second Edition Merlin Hughes, Michael Shoffner,
 * Derek Hamner Manning Publications Company; ISBN 188477749X
 * 
 * </PRE>
 * 
 * <P>
 * Minor modifications have been made and are marked in the source with '[SMP]'
 * and an explanation.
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
 * @see <a href="http://nitric.com/jnp/">Java Network Programming </a>
 */
public class Null extends DNSRR
{

  /** Internal representation of the data within resource record. */
  private byte[] data;

  /**
   * Internal representation of the text version of the data within resource
   * record.
   */
  private String text;




  /**
   * Decode the Resource Record and extract the data and convert it to a string.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    data = new byte[dnsIn.available()];

    dnsIn.read( data );

    text = new String( data, "latin1" );
  }




  /**
   * Return the data within the resource record.
   * 
   * @return The data as an array of bytes.
   */
  public byte[] getNullData()
  {
    byte[] copy = new byte[data.length];
    System.arraycopy( data, 0, copy, 0, data.length );

    return copy;
  }




  /**
   * Format the contents of the DNS Null resource record as a string. common to
   * all resource records and the data present in this one.
   * 
   * @return A text string, six lines long, with the contents of the DNS Null
   *         resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.microsoft.com Type : Null (10) Class : IN (1) TTL : 99
   *         seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>Null data : [???]
   *         </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Null data : [" + text + ']';
  }
}