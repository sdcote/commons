package coyote.commons.network.dns.record;

import java.io.IOException;

import coyote.commons.network.dns.DNSInputStream;
import coyote.commons.network.dns.DNSRR;

/**
 * Class that encapsulates an A6 resource record (as defined in IETF RFC2874).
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
 */

public class A6 extends DNSRR
{
  private int prefixLen;
  private int suffixLen = 0;
  private int[] addressSuffix = new int[16];
  private String prefixName = null;




  /**
   * Decode the Resource Record and extract the ...
   * 
   * @param dnsIn Stream containing the response to the DNS query
   * @param rdLen Length of the resource record
   * @throws IOException
   */
  protected void decode( DNSInputStream dnsIn, int rdLen ) throws IOException
  {
    prefixLen = dnsIn.readByte();

    // Initialise the addressSuffix array
    for( int i = 0; i < 16; i++ )
    {
      addressSuffix[i] = 0;
    }

    // Only read the addressSuffix if the prefixLen indicates it's present.
    if( prefixLen != 128 )
    {
      suffixLen = 128 - prefixLen;

      int bytesToRead = suffixLen / 8;
      for( int i = 0; i < bytesToRead; i++ )
      {
        addressSuffix[i] = dnsIn.readByte();
      }
    }

    // Only read the prefixName if the prefixLen indicates it's present.
    if( prefixLen != 0 )
    {
      prefixName = dnsIn.readDomainName();
    }
  }




  /**
   * Return the Prefix Length within the resource record.
   * 
   * @return The Prefix Length as an integer.
   */
  public int getPrefixLen()
  {
    return prefixLen;
  }




  /**
   * Return the Suffix Length which can be inferred from the Prefix Length
   * within the resource record.
   * 
   * @return The Suffix Length as an integer.
   */
  public int getSuffixLen()
  {
    return suffixLen;
  }




  /**
   * Return the Address Suffix within the resource record.
   * 
   * @return The Address Suffix as an integer array.
   */
  public int[] getAddressSuffix()
  {
    return addressSuffix;
  }




  /**
   * Return the Prefix Name within the resource record.
   * 
   * @return The Prefix Name as a string.
   */
  public String getPrefixName()
  {
    return prefixName;
  }




  /**
   * Return the Address Suffix as a printable string.
   * 
   * @return The Address Suffix as a string.
   */
  public String getSuffixAsString()
  {
    String retnValue = "";
    int bytesInSuffix = suffixLen / 8;

    for( int i = 0; i < bytesInSuffix; i += 2 )
    {
      String octet1 = Integer.toHexString( addressSuffix[i] );
      if( octet1.length() == 1 )
      {
        octet1 = "0" + octet1;
      }

      String octet2 = Integer.toHexString( addressSuffix[i + 1] );
      if( octet2.length() == 1 )
      {
        octet2 = "0" + octet2;
      }

      String thisToken = octet1 + octet2;

      if( retnValue.equals( "" ) )
      {
        retnValue = thisToken;
      }
      else
      {
        retnValue = retnValue + ":" + thisToken;
      }
    }

    return retnValue;
  }




  /**
   * Format the contents of the coyote.commons.network.dns A6 resource record as a
   * string.
   * 
   * @return A text string, eight lines long, with the contents of the DNS A6
   *         resource record. For example:
   * 
   * <PRE>
   * 
   * Name : www.kame.net Type : A6 (38) Class : IN (1) TTL : 99 seconds
   *         (0d, 0h, 1m, 39s) Length : 4 bytes <b>Prefix Length : 48 Address
   *         Suffix : 3ffe:0501:4819 Prefix Name : A.NET.IP6.C.NET. </b>
   * 
   * </PRE>
   * 
   * <p>
   *         <i>The <b>bold </b> text shows what is added by this method to the
   *         string returned by DNSRR's toString method. </i>
   */
  public String toString()
  {
    return super.toString() + "  Prefix Length  : " + getPrefixLen() + "\n" + "  Address Suffix : " + getSuffixAsString() + "\n" + "  Prefix Name    : " + getPrefixName();
  }
}