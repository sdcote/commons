/*
 * $Id:$
 *
 * Copyright (C) 2004 Stephan D. Cote' - All rights reserved.
 */
package coyote.commons.network.dns.record;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Vector;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates a DNS Text resource record. It is based on code from:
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
public class Text extends DNSRR
{

  /** Internal representation of the text strings within resource record. */
  private Vector texts = new Vector();




  /**
   * Decode the Resource Record and extract the text strings.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    String s;
    while( ( s = dnsIn.readString() ) != null )
    {
      texts.addElement( s );
    }
  }




  /**
   * Return the text strings within the resource record.
   * 
   * @return The text strings as an enumeration.
   */
  public Enumeration getTexts()
  {
    return texts.elements();
  }




  /**
   * Format the contents of the DNS Text resource record as a string.
   * 
   * @return A text string, six lines long, with the contents of the DNS Text
   *         resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.microsoft.com Type : Text (16) Class : IN (1) TTL : 99
   *         seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>Data : ??? </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    String retVal = super.toString();
    Enumeration txtStr = texts.elements();

    while( txtStr.hasMoreElements() )
    {
      retVal += "Data   : " + txtStr.nextElement() + "\n";
    }

    return retVal;
  }
}