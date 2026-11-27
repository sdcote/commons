package coyote.commons.network.dns;

import java.io.IOException;


/**
 * Abstract representation of a DNS resource record (RR), which encapsulates a
 * piece of DNS information. The response to a DNS query consists of a series of
 * resource records; each RR has a type and some accompanying information.
 */
public abstract class DNSRR {

  /**
   * The name of the Resource Record.
   * 
   * @see #getRRName().
   */
  private String rrName;

  /**
   * The type of the Resource Record.
   * 
   * @see #getRRType().
   */
  private int rrType;

  /**
   * The class of address referred to.
   * 
   * @see #getRRClass().
   */
  private int rrClass;

  /**
   * The Time-To-Live of the Resource Record.
   * 
   * @see #getRRTTL().
   */
  private long rrTTL;

  /** The timestamp of when the Resource Record was created. */
  private long rrCreated;

  /**
   * The length of the Resource Record, in bytes.
   * 
   * @see #getRDLen().
   */
  private int rdLen;




  /**
   * Initialise the components of the RR based on what was read from the stream,
   * and decode the RR-type specific fields.
   * 
   * @param name The name of the object referred to by the Resource Record.
   * @param type The type of Resource Record.
   * @param clas The Class of address referred to by the Resource Record.
   * @param ttl The Time-To-Live for the Resource Record, in seconds.
   * @param length The length of the Resource Record, in bytes.
   * @param dnsIn The stream via which the Resource Record was delivered.
   * @throws IOException if there were any problems reading from dnsIn.
   */
  void init( String name, int type, int clas, long ttl, int length, DNSInputStream dnsIn ) throws IOException {
    rrName = name;
    rrType = type;
    rrClass = clas;
    rrTTL = ttl;
    rdLen = length;
    rrCreated = System.currentTimeMillis();

    decode( dnsIn, rdLen );
  }




  /**
   * Prototype for the decode() method that must be implemented in sub-classes.
   * 
   * @param dnsIn
   * @param length
   * @throws IOException
   */
  protected abstract void decode( DNSInputStream dnsIn, int length ) throws IOException;




  // - - - - - - - - - - -
  // Accessor functions for each of the fields in the resource record.

  /**
   * Provides access to the name of the object referred to in the RR.
   * 
   * @return the name of the object that is being queried.
   */
  public String getRRName() {
    return rrName;
  }




  /**
   * Provides access to the type of the RR.
   * 
   * @return the type of the resource record requested / returned.
   * @see coyote.commons.network.dns#typeName(int)
   */
  public int getRRType() {
    return rrType;
  }




  /**
   * Provides access to the class of the address in the RR.
   * 
   * @return the class of address requested / returned.
   * @see coyote.commons.network.dns#className(int)
   */
  public int getRRClass() {
    return rrClass;
  }




  /**
   * Provides access to the Time-To-Live value in the RR.
   * 
   * @return the Time-To-Live value for the RR, in seconds.
   */
  public long getRRTTL() {
    return rrTTL;
  }




  /**
   * Provides access to the length of the RR.
   * 
   * @return the length of the RR in bytes / octets.
   */
  public int getRDLen() {
    return rdLen;
  }




  /**
   * Indicate whether the resource record is still valid, based on the current
   * time, when it was created and the time-to-live.
   * 
   * @return true if the resource record is still valid, false if it is
   *         considered out of date.
   */
  public boolean isValid() {
    return rrTTL * 1000 > System.currentTimeMillis() - rrCreated;
  }




  /**
   * Format the RR-type invariant fields of the RR in human-readable way.
   * 
   * @return a multi-line string containing the RR header fields. e.g.
   * 
   * <PRE>
   * 
   * Name : www.microsoft.com Type : Address (1) Class : IN (1) TTL :
   *         3600 seconds (1h, 0m, 0s) Length : 36 bytes
   * 
   * </PRE>
   * 
   * @see coyote.commons.network.dns#typeName(int)
   * @see coyote.commons.network.dns#className(int)
   * @see coyote.commons.network.dns#formatSeconds(long)
   */
  public String toString() {
    return "  Name   : " + rrName + "\n" + "  Type   : " + DNS.typeName( rrType ) + " (" + rrType + ")\n" + "  Class  : " + DNS.className( rrClass ) + " (" + rrClass + ")\n" + "  TTL    : " + rrTTL + " seconds (" + DNS.formatSeconds( rrTTL ) + ")\n" + "  Length : " + rdLen + " bytes\n";
  }
}