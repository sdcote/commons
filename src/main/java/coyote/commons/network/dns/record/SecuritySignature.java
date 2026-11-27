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
 * Class that encapsulates a SecuritySignature resource record (as defined in
 * IETF RFC2535).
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

public class SecuritySignature extends DNSRR
{
  private int typeCovered;
  private int algorithm;
  private int labels;
  private long originalTTL;
  private long signatureExpiration;
  private long timeSigned;
  private int keyFootprint;
  private String signersName;




  // private String signature;

  /**
   * Decode the Resource Record and extract the components of the record.
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    typeCovered = dnsIn.readShort();
    algorithm = dnsIn.readByte();
    labels = dnsIn.readByte();
    originalTTL = dnsIn.readInt();
    signatureExpiration = dnsIn.readInt();
    timeSigned = dnsIn.readInt();
    keyFootprint = dnsIn.readShort();
    signersName = dnsIn.readDomainName();
    // signature = dnsIn.read???
  }




  /**
   * Return the 'type covered' within the resource record.
   * 
   * @return The 'type covered' as an integer.
   */
  public int getTypeCovered()
  {
    return typeCovered;
  }




  /**
   * Return the 'algorithm' within the resource record.
   * 
   * @return The 'algorithm' as a byte.
   */
  public int getAlgorithm()
  {
    return algorithm;
  }




  /**
   * Return the 'labels' within the resource record.
   * 
   * @return The 'labels' as a byte.
   */
  public int getLabels()
  {
    return labels;
  }




  /**
   * Return the 'original TTL' within the resource record.
   * 
   * @return The 'original TTL' as a long.
   */
  public long getOriginalTTL()
  {
    return originalTTL;
  }




  /**
   * Return the 'signature expiration' within the resource record.
   * 
   * @return The 'signature expiration' as a long.
   */
  public long getSignatureExpiration()
  {
    return signatureExpiration;
  }




  /**
   * Return the 'time signed' within the resource record.
   * 
   * @return The 'time signed' as a long.
   */
  public long getTimeSigned()
  {
    return timeSigned;
  }




  /**
   * Return the 'key footprint' within the resource record.
   * 
   * @return The 'key footprint' as an integer.
   */
  public int getKeyFootprint()
  {
    return keyFootprint;
  }




  /**
   * Return the 'signers name' within the resource record.
   * 
   * @return The 'signers name' as a string.
   */
  public String getSignersName()
  {
    return signersName;
  }




  // Return the 'signature' within the resource record.
  // @return The 'signature' as a string.
  // public String getSignature() { return signature; }

  /**
   * Format the contents of the DNS SecuritySignature resource record as a
   * string.
   * 
   * @return A text string, thirteen lines long, with the contents of the DNS
   *         SecuritySignature resource record. For example:
   * 
   * <PRE>
   * 
   * Name : sh.prime.com Type : SecuritySignature (24) Class : IN (1)
   *         TTL : 99 seconds (0d, 0h, 1m, 39s) Length : 35 bytes <b>Type
   *         Covered : 1 Algorithm : ??? Labels : ??? Original TTL : ???
   *         Signature Expiration : ??? Time Signed : ??? Key Footprint : ???
   *         Signer's Name : ??? </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Type Covered         : " + getTypeCovered() + "\n" + "  Algorithm            : " + getAlgorithm() + "\n" + "  Labels               : " + getLabels() + "\n" + "  Original TTL         : " + getOriginalTTL() + "\n" + "  Signature Expiration : " + getSignatureExpiration() + "\n" + "  Time Signed          : " + getTimeSigned() + "\n" + "  Key Footprint        : " + getKeyFootprint() + "\n" + "  Signer's Name        : " + getSignersName();
  }
}