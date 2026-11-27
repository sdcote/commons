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
 * Class that encapsulates a DNS MailInfo resource record. It is based on code
 * from:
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
public class MailInfo extends DNSRR
{

  /** Internal representation of the responsible mailbox within resource record. */
  private String rmailbx;

  /** Internal representation of the error mailbox within resource record. */
  private String emailbx;




  /**
   * Decode the Resource Record and extract the responsible and error mailboxes.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    rmailbx = dnsIn.readDomainName();
    emailbx = dnsIn.readDomainName();
  }




  /**
   * Return the responsible mailbox within the resource record.
   * 
   * @return The responsible mailbox as a string.
   */
  public String getrmailbx()
  {
    return rmailbx;
  }




  /**
   * Return the error mailbox within the resource record.
   * 
   * @return The error mailbox as a string.
   */
  public String getemailbx()
  {
    return emailbx;
  }




  /**
   * Format the contents of the DNS MailInfo resource record as a string.
   * 
   * @return A text string, seven lines long, with the contents of the DNS
   *         MailInfo resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.microsoft.com Type : MailInfo (14) Class : IN (1) TTL :
   *         99 seconds (0d, 0h, 1m, 39s) Length : 4 bytes <b>Responsible
   *         mailbox : hostmaster.microsoft.com Error mailbox :
   *         hostmaster.microsoft.com </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Responsible mailbox : " + rmailbx + "\n" + "  Error mailbox       : " + emailbx;
  }
}