/*
 * $Id:$
 *
 * Copyright (C) 2004 Stephan D. Cote' - All rights reserved.
 */
package coyote.commons.network.dns.record;

import java.io.IOException;

import coyote.commons.network.dns.DNS;
import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates a DNS StartOfAuthority resource record. It is based
 * on code from:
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
public class StartOfAuthority extends DNSRR
{

  /** Internal representation of the primary source within resource record. */
  private String mname;

  /** Internal representation of the responsible mailbox within resource record. */
  private String rname;

  /** Internal representation of the serial number within resource record. */
  private long serial;

  /** Internal representation of the refresh time within resource record. */
  private long refresh;

  /** Internal representation of the retry interval within resource record. */
  private long retry;

  /** Internal representation of the expiry period within resource record. */
  private long expire;

  /** Internal representation of the minimum TTL value within resource record. */
  private long minimum;




  /**
   * Decode the Resource Record and extract the fields.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    mname = dnsIn.readDomainName();
    rname = dnsIn.readDomainName();
    serial = dnsIn.readInt();
    refresh = dnsIn.readInt();
    retry = dnsIn.readInt();
    expire = dnsIn.readInt();
    minimum = dnsIn.readInt();
  }




  /**
   * Return the primary source within the resource record.
   * 
   * @return The primary source as a string.
   */
  public String getmname()
  {
    return mname;
  }




  /**
   * Return the responsible mailbox within the resource record.
   * 
   * @return The responsible mailbox as a string.
   */
  public String getrname()
  {
    return rname;
  }




  /**
   * Return the serial number within the resource record.
   * 
   * @return The serial number as a number.
   */
  public long getSerial()
  {
    return serial;
  }




  /**
   * Return the refresh time within the resource record.
   * 
   * @return The refresh time in seconds.
   */
  public long getRefresh()
  {
    return refresh;
  }




  /**
   * Return the retry interval within the resource record.
   * 
   * @return The retry interval in seconds.
   */
  public long getRetry()
  {
    return retry;
  }




  /**
   * Return the expiry period within the resource record.
   * 
   * @return The expiry period in seconds.
   */
  public long getExpire()
  {
    return expire;
  }




  /**
   * Return the minimum TTL value within the resource record.
   * 
   * @return The minimum TTL value in seconds.
   */
  public long getMinimum()
  {
    return minimum;
  }




  /**
   * Format the contents of the DNS StartOfAuthority resource record as a
   * string.
   * 
   * @return A text string, twelve lines long, with the contents of the DNS
   *         StartOfAuthority resource record. For example:
   * 
   * <PRE>
   * 
   * Name : microsoft.com Type : StartOfAuthority (6) Class : IN (1) TTL :
   *         5515 seconds (0d, 1h, 31m, 55s) Length : 46 bytes <b>Primary Source :
   *         dns.cp.msft.net Responsible Mailbox : msnhst.microsoft.com Serial
   *         Number : 2002041201 Refresh Time : 900 seconds (0d, 0h, 15m, 0s)
   *         Retry Interval : 600 seconds (0d, 0h, 10m, 0s) Expire Period :
   *         7200000 seconds (83d, 8h, 0m, 0s) Minimum TTL value : 7200 seconds
   *         (0d, 2h, 0m, 0s) </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Primary Source      : " + mname + "\n" + "  Responsible Mailbox : " + rname + "\n" + "  Serial Number       : " + serial + "\n" + "  Refresh Time        : " + refresh + " seconds (" + DNS.formatSeconds( refresh ) + ")\n" + "  Retry Interval      : " + retry + " seconds (" + DNS.formatSeconds( retry ) + ")\n" + "  Expire Period       : " + expire + " seconds (" + DNS.formatSeconds( expire ) + ")\n" + "  Minimum TTL value   : " + minimum + " seconds (" + DNS.formatSeconds( minimum ) + ")";
  }
}