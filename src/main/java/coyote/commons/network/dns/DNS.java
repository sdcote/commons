package coyote.commons.network.dns;

import coyote.commons.network.Ip4Address;

import java.util.*;


/**
 * Class that provides constants and methods that decode values found in DNS
 * queries and / or responses.
 *
 * @see <a href="http://www.iana.org/assignments/dns-parameters">IANA DNS parameter registry </a>
 */
public final class DNS {
    /**
     * Default port for DNS service.
     */
    public static final int DEFAULT_PORT = 53;
    /**
     * Default number of retries to be used when using UDP transport.
     */
    public static final int DEFAULT_UDP_RETRIES = 5;
    /**
     * Default initial timeout (in seconds) between queries when using UDP
     * transport.
     */
    public static final int DEFAULT_UDP_INIT_TIMEOUT = 4;
    /**
     * Default timeout (in seconds) to use when using TCP transport.
     */
    public static final int DEFAULT_TCP_TIMEOUT = 10;
    /**
     * Default for whether recursion should be requested from the DNS server.
     */
    public static final boolean DEFAULT_RECURSION = true;
    /**
     * Default transport to be used for DNS queries.
     */
    public static final String DEFAULT_TRANSPORT = "udp";
    /**
     * Type value for Address resource records.
     */
    public static final int TYPE_A = 1;
    /**
     * Type value for Name Server resource records.
     */
    public static final int TYPE_NS = 2;
    /**
     * Type value for Mail Domain resource records.
     */
    public static final int TYPE_MD = 3;
    /**
     * Type value for Mail Forwarder resource records.
     */
    public static final int TYPE_MF = 4;
    /**
     * Type value for Canonical Name resource records.
     */
    public static final int TYPE_CNAME = 5;
    /**
     * Type value for Start Of Authority resource records.
     */
    public static final int TYPE_SOA = 6;
    /**
     * Type value for Mail Box resource records.
     */
    public static final int TYPE_MB = 7;
    /**
     * Type value for Mail Group resource records.
     */
    public static final int TYPE_MG = 8;
    /**
     * Type value for Mail Rename resource records.
     */
    public static final int TYPE_MR = 9;
    /**
     * Type value for Null resource records.
     */
    public static final int TYPE_NULL = 10;
    /**
     * Type value for Well Known Service resource records.
     */
    public static final int TYPE_WKS = 11;
    /**
     * Type value for Pointer resource records.
     */
    public static final int TYPE_PTR = 12;
    /**
     * Type value for Host Info resource records.
     */
    public static final int TYPE_HINFO = 13;
    /**
     * Type value for Mail Info resource records.
     */
    public static final int TYPE_MINFO = 14;
    /**
     * Type value for Mail Exchanger resource records.
     */
    public static final int TYPE_MX = 15;
    /**
     * Type value for Text resource records.
     */
    public static final int TYPE_TXT = 16;
    /**
     * Type value for Responsible Person resource records.
     */
    public static final int TYPE_RP = 17;
    /**
     * Type value for Andrews File System DB resource records.
     */
    public static final int TYPE_AFSDB = 18;
    /**
     * Type value for X25 resource records.
     */
    public static final int TYPE_X25 = 19;
    /**
     * Type value for ISDN resource records.
     */
    public static final int TYPE_ISDN = 20;
    /**
     * Type value for Route Through resource records.
     */
    public static final int TYPE_RT = 21;
    /**
     * Type value for NSAP resource records.
     */
    public static final int TYPE_NSAP = 22;
    /**
     * Type value for NSAP-PTR resource records.
     */
    public static final int TYPE_NSAPPTR = 23;
    /**
     * Type value for Security Signature resource records.
     */
    public static final int TYPE_SIG = 24;
    /**
     * Type value for Security Key resource records.
     */
    public static final int TYPE_KEY = 25;
    /**
     * Type value for X400 Mail Map resource records.
     */
    public static final int TYPE_PX = 26;
    /**
     * Type value for Geographical Position resource records.
     */
    public static final int TYPE_GPOS = 27;
    /**
     * Type value for IPv6 Address resource records.
     */
    public static final int TYPE_AAAA = 28;
    /**
     * Type value for Location resource records.
     */
    public static final int TYPE_LOC = 29;
    /**
     * Type value for Next Domain resource records.
     */
    public static final int TYPE_NXT = 30;
    /**
     * Type value for Endpoint Identifier resource records.
     */
    public static final int TYPE_EID = 31;
    /**
     * Type value for Nimrod Locator resource records.
     */
    public static final int TYPE_NIMLOC = 32;
    /**
     * Type value for Server Selection resource records.
     */
    public static final int TYPE_SRV = 33;
    /**
     * Type value for ATM Address resource records.
     */
    public static final int TYPE_ATMA = 34;
    /**
     * Type value for Naming Authority Pointer resource records.
     */
    public static final int TYPE_NAPTR = 35;
    /**
     * Type value for Key Exchanger resource records.
     */
    public static final int TYPE_KX = 36;
    /**
     * Type value for CERT resource records.
     */
    public static final int TYPE_CERT = 37;
    /**
     * Type value for A6 resource records.
     */
    public static final int TYPE_A6 = 38;
    /**
     * Type value for DNAME resource records.
     */
    public static final int TYPE_DNAME = 39;
    /**
     * Type value for SINK resource records.
     */
    public static final int TYPE_SINK = 40;
    /**
     * Type value for OPT resource records.
     */
    public static final int TYPE_OPT = 41;
    /**
     * Type value for APL resource records.
     */
    public static final int TYPE_APL = 42;
    /**
     * Type value for UINFO resource records. NOTE: This value has been reserved,
     * but is not yet believed to be in use.
     */
    public static final int TYPE_UINFO = 100;
    /**
     * Type value for UID resource records. NOTE: This value has been reserved,
     * but is not yet believed to be in use.
     */
    public static final int TYPE_UID = 101;
    /**
     * Type value for GID resource records. NOTE: This value has been reserved,
     * but is not yet believed to be in use.
     */
    public static final int TYPE_GID = 102;
    /**
     * Type value for UNSPEC resource records. NOTE: This value has been reserved,
     * but is not yet believed to be in use.
     */
    public static final int TYPE_UNSPEC = 103;
    /**
     * Type value for TKEY resource records.
     */
    public static final int TYPE_TKEY = 249;
    /**
     * Type value for TSIG resource records.
     */
    public static final int TYPE_TSIG = 250;
    /**
     * Type value for Incremental Zone Transfer requests.
     */
    public static final int TYPE_IXFR = 251;
    /**
     * Type value for Full Zone Transfer requests.
     */
    public static final int TYPE_AXFR = 252;
    /**
     * Type value for Mail Box requests - i.e. combination of MB, MG, MR.
     */
    public static final int TYPE_MAILB = 253;
    /**
     * Type value for Mail Agent requests - superceded by MX.
     */
    public static final int TYPE_MAILA = 254;
    /**
     * Type value for queries where you require resource records of any or all
     * type.
     */
    public static final int TYPE_ANY = 255;
    /**
     * Default type for queries - equivalent to TYPE_ANY.
     */
    public static final int DEFAULT_TYPE = TYPE_ANY;
    /**
     * Mapping of resource record type codes to values.
     */
    public static final TreeMap RRTypeCodeMap = new TreeMap();
    /**
     * Mapping of resource record type names to values.
     */
    public static final TreeMap RRTypeNameMap = new TreeMap();
    /**
     * Set of resource record type codes which can be used in queries.
     */
    public static final Set validRRQueryTypes = new TreeSet();
    /**
     * Class value for Internet class of addresses.
     */
    public static final int CLASS_IN = 1;
    /**
     * Class value for CHaos class of addresses.
     */
    public static final int CLASS_CH = 3;
    /**
     * Class value for Hesiod class of addresses.
     */
    public static final int CLASS_HS = 4;
    /**
     * Class value to use in DNS Updates (see RFC2136)
     */
    public static final int CLASS_NONE = 254;
    /**
     * Class value for queries where you require resource records with any class
     * of address.
     */
    public static final int CLASS_ANY = 255;
    /**
     * Default class for queries - equivalent to CLASS_ANY.
     */
    public static final int DEFAULT_CLASS = CLASS_ANY;
    /**
     * Mapping of address class codes to values.
     */
    public static final TreeMap AddressClassMap = new TreeMap();
    /**
     * Set of address classes which can be used in queries.
     */
    public static final Set validRRAddressClasses = new TreeSet();
    /**
     * Number of bits to shift the query flags in order to get the query flag.
     */
    public static final int SHIFT_QUERY = 15;
    /**
     * Number of bits to shift the query flags in order to get the opcode.
     */
    public static final int SHIFT_OPCODE = 11;
    /**
     * Number of bits to shift the query flags in order to get the authoritative
     * (AA) flag.
     */
    public static final int SHIFT_AUTHORITATIVE = 10;
    /**
     * Number of bits to shift the query flags in order to get the truncated (TC)
     * flag.
     */
    public static final int SHIFT_TRUNCATED = 9;
    /**
     * Number of bits to shift the query flags in order to get the recursion
     * requested (RD) flag.
     */
    public static final int SHIFT_RECURSE_PLEASE = 8;
    /**
     * Number of bits to shift the query flags in order to get the recursion
     * available (RA) flag.
     */
    public static final int SHIFT_RECURSE_AVAILABLE = 7;
    /**
     * Number of bits to shift the query flags in order to get the authentic data
     * (AD) flag.
     */
    public static final int SHIFT_AUTHENTIC_DATA = 5;
    /**
     * Number of bits to shift the query flags in order to get the checking
     * disabled (CD) flag.
     */
    public static final int SHIFT_CHECKING_DISABLED = 4;
    /**
     * Number of bits to shift the query flags in order to get the reserved bits.
     */
    public static final int SHIFT_RESERVED = 4;
    /**
     * Number of bits to shift the query flags in order to get the response code.
     */
    public static final int SHIFT_RESPONSE_CODE = 0;
    /**
     * Opcode for a regular query.
     */
    public static final int OPCODE_QUERY = 0;
    /**
     * Opcode for an inverse query - note, this was retired in RFC3425.
     */
    public static final int OPCODE_IQUERY = 1;
    /**
     * Opcode for a server status request.
     */
    public static final int OPCODE_STATUS = 2;
    /**
     * Opcode for a notify message.
     */
    public static final int OPCODE_NOTIFY = 4;
    /**
     * Opcode for an update message.
     */
    public static final int OPCODE_UPDATE = 5;
    /**
     * Mapping of operation code values to messages.
     */
    public static final TreeMap OpCodeMap = new TreeMap();
    /**
     * Field RCODE_NoError
     */
    public static final int RCODE_NoError = 0;
    /**
     * Field RCODE_FormError
     */
    public static final int RCODE_FormError = 1;
    /**
     * Field RCODE_ServFail
     */
    public static final int RCODE_ServFail = 2;
    /**
     * Field RCODE_NXDomain
     */
    public static final int RCODE_NXDomain = 3;
    /**
     * Field RCODE_NotImp
     */
    public static final int RCODE_NotImp = 4;
    /**
     * Field RCODE_Refused
     */
    public static final int RCODE_Refused = 5;
    /**
     * Field RCODE_YXDomain
     */
    public static final int RCODE_YXDomain = 6;
    /**
     * Field RCODE_YXRRSet
     */
    public static final int RCODE_YXRRSet = 7;
    /**
     * Field RCODE_NXRRSet
     */
    public static final int RCODE_NXRRSet = 8;
    /**
     * Field RCODE_NotAuth
     */
    public static final int RCODE_NotAuth = 9;
    /**
     * Field RCODE_NotZone
     */
    public static final int RCODE_NotZone = 10;
    /**
     * Field RCODE_BADVERS
     */
    public static final int RCODE_BADVERS = 16; // Duplicate RCODE value?
    /**
     * Field RCODE_BADSIG
     */
    public static final int RCODE_BADSIG = 16; // Duplicate RCODE value?
    /**
     * Field RCODE_BADKEY
     */
    public static final int RCODE_BADKEY = 17;
    /**
     * Field RCODE_BADTIME
     */
    public static final int RCODE_BADTIME = 18;
    /**
     * Field RCODE_BADMODE
     */
    public static final int RCODE_BADMODE = 19;
    /**
     * Field RCODE_BADNAME
     */
    public static final int RCODE_BADNAME = 20;
    /**
     * Field RCODE_BADALG
     */
    public static final int RCODE_BADALG = 21;
    /**
     * Mapping of response code values to messages.
     */
    public static final TreeMap RCodeMap = new TreeMap();

    /*
     * Static initializer to establish the Maps and Sets that control
     * the scope of support provided to client applications.
     */
    static {
        // These are the initial resource record types defined in RFC1035
        // for which query support has always been available.
        registerRRType("Address", "A", TYPE_A);
        registerRRType("NameServer", "NS", TYPE_NS);
        registerRRType("MailDomain", "MD", TYPE_MD);
        registerRRType("MailForwarder", "MF", TYPE_MF);
        registerRRType("CanonicalName", "CNAME", TYPE_CNAME);
        registerRRType("StartOfAuthority", "SOA", TYPE_SOA);
        registerRRType("MailBox", "MB", TYPE_MB);
        registerRRType("MailGroup", "MG", TYPE_MG);
        registerRRType("MailRename", "MR", TYPE_MR);
        registerRRType("Null", "NULL", TYPE_NULL);
        registerRRType("WellKnownServices", "WKS", TYPE_WKS);
        registerRRType("Pointer", "PTR", TYPE_PTR);
        registerRRType("HostInfo", "HINFO", TYPE_HINFO);
        registerRRType("MailInfo", "MINFO", TYPE_MINFO);
        registerRRType("MailExchanger", "MX", TYPE_MX);
        registerRRType("Text", "TXT", TYPE_TXT);

        // Supplementary resource record types for which query support
        // has been added.
        registerRRType("ResponsiblePerson", "RP", TYPE_RP);
        registerRRType("AndrewsFSDatabase", "AFSDB", TYPE_AFSDB);
        registerRRType("X25", "X25", TYPE_X25);
        registerRRType("ISDN", "ISDN", TYPE_ISDN);
        registerRRType("RouteThrough", "RT", TYPE_RT);
        registerRRType("NSAP", "NSAP", TYPE_NSAP);
        registerRRType("NSAPPointer", "NSAPPTR", TYPE_NSAPPTR);
        registerRRType("SecuritySignature", "SIG", TYPE_SIG);
        registerRRType("GeographicalPosition", "GPOS", TYPE_GPOS);
        registerRRType("IP6Address", "AAAA", TYPE_AAAA);
        registerRRType("Location", "LOC", TYPE_LOC);
        registerRRType("A6", TYPE_A6);

        // Supplementary resource record types for which query support
        // has not yet been added, but will be / is intended to be added.
        registerRRType("SecurityKey", "KEY", TYPE_KEY, false);
        registerRRType("X400MailMap", "PX", TYPE_PX, false);
        registerRRType("NextDomain", "NXT", TYPE_NXT, false);
        registerRRType("EndpointIdentifier", "EID", TYPE_EID, false);
        registerRRType("NimrodLocator", "NIMLOC", TYPE_NIMLOC, false);
        registerRRType("ServerSelection", "SRV", TYPE_SRV, false);
        registerRRType("ATMAddress", "ATM", TYPE_ATMA, false);
        registerRRType("NamingAuthorityPointer", "NAPTR", TYPE_NAPTR, false);
        registerRRType("KeyExchanger", "KX", TYPE_KX, false);
        registerRRType("CERT", TYPE_CERT, false);
        registerRRType("DNAME", TYPE_DNAME, false);
        registerRRType("SINK", TYPE_SINK, false);
        registerRRType("OPT", TYPE_OPT, false);
        registerRRType("APL", TYPE_APL, false);
        registerRRType("TKEY", TYPE_TKEY, false);
        registerRRType("TSIG", TYPE_TSIG, false);

        // These resource record types have been reserved by IANA, but do not
        // appear to have any RFCs/standards related to them so are presumably
        // placeholders for the moment.
        registerRRType("UINFO", TYPE_UINFO, false);
        registerRRType("UID", TYPE_UID, false);
        registerRRType("GID", TYPE_GID, false);
        registerRRType("UNSPEC", TYPE_UNSPEC, false);

        // It's not appropriate for the zone transfer requests to be issued from
        // the interactive NSLookup utilities as these are normally issued by
        // one server talking to another.
        registerRRType("IXFR", TYPE_IXFR, false);
        registerRRType("AXFR", TYPE_AXFR, false);

        // These two RR type values are effectively short-hand for requesting
        // resource records relevant to a mail box (MAILB) or mail agent (MAILA)
        // and therefore it is appropriate to be able to query for them.
        registerRRType("MAILB", TYPE_MAILB);
        registerRRType("MAILA", TYPE_MAILA);

        // It's always appropriate to be able to request 'any' resource records
        // for a particular query to be returned by a server (but of course, there
        // is no guarantee that the client program will be able to decode some of
        // the 'rarer' resource record types).
        registerRRType("ANY", TYPE_ANY);

        // Register the supported types of address classes. "NONE" is intended
        // for use in zone transfers and should not appear in a client query.
        registerAddressClass("IN", CLASS_IN);
        registerAddressClass("CH", CLASS_CH);
        registerAddressClass("HS", CLASS_HS);
        registerAddressClass("NONE", CLASS_NONE, false);
        registerAddressClass("ANY", CLASS_ANY);

        // Map the response codes to more meaningful messages to display to users.
        RCodeMap.put(Integer.valueOf(RCODE_NoError), "No Error");
        RCodeMap.put(Integer.valueOf(RCODE_FormError), "Format Error");
        RCodeMap.put(Integer.valueOf(RCODE_ServFail), "Server Failure");
        RCodeMap.put(Integer.valueOf(RCODE_NXDomain), "Non-Existent Domain");
        RCodeMap.put(Integer.valueOf(RCODE_NotImp), "Not Implemented");
        RCodeMap.put(Integer.valueOf(RCODE_Refused), "Query Refused");
        RCodeMap.put(Integer.valueOf(RCODE_YXDomain), "Name Exists when it should not");
        RCodeMap.put(Integer.valueOf(RCODE_YXRRSet), "RR Set Exists when it should not");
        RCodeMap.put(Integer.valueOf(RCODE_NXRRSet), "RR Set that should exist does not");
        RCodeMap.put(Integer.valueOf(RCODE_NotAuth), "Server Not Authoritative for zone");
        RCodeMap.put(Integer.valueOf(RCODE_NotZone), "Name not contained in zone");
        // RCodeMap.put( new Integer( RCODE_BADVERS ), "Bad OPT Version" );
        // RCodeMap.put( new Integer( RCODE_BADSIG ), "TSIG Signature Failure" );
        RCodeMap.put(Integer.valueOf(RCODE_BADKEY), "Key not recognised");
        RCodeMap.put(Integer.valueOf(RCODE_BADTIME), "Signature out of time window");
        RCodeMap.put(Integer.valueOf(RCODE_BADMODE), "Bad TKEY Mode");
        RCodeMap.put(Integer.valueOf(RCODE_BADNAME), "Duplicate key name");
        RCodeMap.put(Integer.valueOf(RCODE_BADALG), "Algorithm not supported");

        // Map the operation codes to more meaningful messages to display to users.
        OpCodeMap.put(Integer.valueOf(OPCODE_QUERY), "Standard Query");
        OpCodeMap.put(Integer.valueOf(OPCODE_IQUERY), "Inverse Query");
        OpCodeMap.put(Integer.valueOf(OPCODE_STATUS), "Server Status Request");
        OpCodeMap.put(Integer.valueOf(OPCODE_NOTIFY), "Notify");
        OpCodeMap.put(Integer.valueOf(OPCODE_UPDATE), "Update");
    }

    private DNS() {
        /* This utility class should not be instantiated */
    }

    /**
     * <p>
     * Registers a type of resource record: it's long (descriptive) name, short
     * name (acronym), numeric value and whether it can be used as the target of a
     * query.
     *
     * @param name     The full name of this resource record type (as used in the
     *                 relevant RFC(s).
     * @param code     The short code / mnemonic for this resource record type.
     * @param value    The numeric value of this resource record type.
     * @param canQuery Whether this type value can be used as the target of a
     *                 query.
     */
    private static void registerRRType(String name, String code, int value, boolean canQuery) {
        Integer RRtypeValue = Integer.valueOf(value);

        RRTypeNameMap.put(name, RRtypeValue);
        RRTypeCodeMap.put(code, RRtypeValue);

        if (canQuery) {
            validRRQueryTypes.add(code);
        }
    }


    /**
     * <p>
     * Registers a type of resource record: it's long (descriptive) name, short
     * name (acronym) and numeric value. Assumes that the record type can be used
     * as the target of a query.
     *
     * @param name  The full name of this resource record type (as used in the
     *              relevant RFC(s).
     * @param code  The short code / mnemonic for this resource record type.
     * @param value The numeric value of this resource record type.
     */
    private static void registerRRType(String name, String code, int value) {
        registerRRType(name, code, value, true);
    }


    /**
     * <p>
     * Registers a type of resource record: it's short name (acronym), numeric
     * value and whether it can be used as the target of a query. Assumes that the
     * long name can be set to the same value as the short name.
     *
     * @param code     The short code / mnemonic for this resource record type.
     * @param value    The numeric value of this resource record type.
     * @param canQuery Whether this type value can be used as the target of a
     *                 query.
     */
    private static void registerRRType(String code, int value, boolean canQuery) {
        registerRRType(code, code, value, canQuery);
    }


    /**
     * <p>
     * Registers a type of resource record: it's short name (acronym) and numeric
     * value. Assumes that the long name can be set to the same value as theshort
     * name and that the record type can be used as the target of a query.
     *
     * @param code  The short code / mnemonic for this resource record type.
     * @param value The numeric value of this resource record type.
     */
    private static void registerRRType(String code, int value) {
        registerRRType(code, code, value, true);
    }


    // ---------------------------------------------------------------------------
    // Routines to register an Address Class
    // - intended to be called by static initializer.
    // ---------------------------------------------------------------------------

    /**
     * <p>
     * Registers a class of address: it's short name (mnemonic), numeric value and
     * whether it can used as the target of a query.
     *
     * @param code     The short code / mnemonic for this address class.
     * @param value    The numeric value of this address class.
     * @param canQuery Whether this address class value can be used as the target
     *                 of a query.
     */
    private static void registerAddressClass(String code, int value, boolean canQuery) {
        Integer RRclassValue = Integer.valueOf(value);

        AddressClassMap.put(code, RRclassValue);

        if (canQuery) {
            validRRAddressClasses.add(code);
        }
    }


    /**
     * <p>
     * Registers a class of address: it's short name (mnemonic) and numeric value.
     * Assumes that it can used as the target of a query.
     *
     * @param code  The short code / mnemonic for this address class.
     * @param value The numeric value of address class.
     */
    private static void registerAddressClass(String code, int value) {
        registerAddressClass(code, value, true);
    }


    /**
     * <p>
     * Translates the numeric type value found in DNS queries and resource records
     * into a long string representation that is more meaningful to users. For
     * instance, if <code>type</code> contains the value 1,
     * <code>typeName(type)</code> will return the string "Address".
     *
     * @param type The numeric query type value.
     * @return A long string representation of the query type.
     * @see #typeShortName
     */
    public static String typeName(int type) {
        if (RRTypeNameMap.containsValue(Integer.valueOf(type))) {
            boolean notFound = true;
            String key = null;

            for (Iterator i = RRTypeNameMap.entrySet().iterator(); notFound && i.hasNext(); ) {
                Map.Entry e = (Map.Entry) i.next();
                if (e.getValue().equals(Integer.valueOf(type))) {
                    notFound = false;
                    key = (String) e.getKey();
                }
            }

            return key;
        } else {
            return "Unknown";
        }
    }


    /**
     * <p>
     * Translates the numeric type value found in DNS queries and resource records
     * into a short string representation that is more meaningful to users. For
     * instance, if <code>type</code> contains the value 1,
     * <code>typeShortName(type)</code> will return the string "A".
     *
     * @param type The numeric query type value.
     * @return A short string representation of the query type.
     * @see #typeName
     */
    public static String typeShortName(int type) {
        if (RRTypeCodeMap.containsValue(Integer.valueOf(type))) {
            boolean notFound = true;
            String key = null;

            for (Iterator i = RRTypeCodeMap.entrySet().iterator(); notFound && i.hasNext(); ) {
                Map.Entry e = (Map.Entry) i.next();
                if (e.getValue().equals(Integer.valueOf(type))) {
                    notFound = false;
                    key = (String) e.getKey();
                }
            }

            return key;
        } else {
            return "Unknown";
        }
    }


    /**
     * <p>
     * Translates the short string representation for a resource record type
     * (which is meaningful to users) into the numeric value found in DNS queries
     * and responses. For instance, if <code>code</code> contains the string
     * "A", <code>typeFromCode(code)</code> will return the value '1'.
     *
     * @param code A short string representation of the query type.
     * @return The numeric query type value.
     * @see #typeShortName
     */
    public static int typeFromCode(String code) {
        if (RRTypeCodeMap.containsKey(code)) {
            Integer IType = (Integer) RRTypeCodeMap.get(code);
            return (IType.intValue());
        } else {
            return TYPE_ANY;
        }
    }


    /**
     * <p>
     * Translates the numeric class value found in DNS queries and resource
     * records into something more meaningful to users. For instance, if
     * <code>clas</code> contains the value 1,<code>className(clas)</code>
     * will return the string "IN".
     *
     * @param clas The numeric address class value.
     * @return A string representation of the address class.
     */
    public static String className(int clas) {
        if (AddressClassMap.containsValue(Integer.valueOf(clas))) {
            boolean notFound = true;
            String key = null;

            for (Iterator i = AddressClassMap.entrySet().iterator(); notFound && i.hasNext(); ) {
                Map.Entry e = (Map.Entry) i.next();
                if (e.getValue().equals(Integer.valueOf(clas))) {
                    notFound = false;
                    key = (String) e.getKey();
                }
            }

            return key;
        } else if ((clas == 0) || (clas == 65535)) {
            return "Reserved";
        } else if ((clas == 2) || ((clas >= 5) && (clas <= 253)) || ((clas >= 256) && (clas <= 65534))) {
            return "Unassigned";
        } else {
            return "Unknown";
        }
    }


    /**
     * <p>
     * Translates the short string representation for an address class (which is
     * meaningful to users) into the numeric value found in DNS queries and
     * responses. For instance, if <code>code</code> contains the string "IN",
     * <code>classFromCode(code)</code> will return the value 1.
     *
     * @param code A string representation of the address class.
     * @return The numeric address class value.
     */
    public static int classFromCode(String code) {
        if (AddressClassMap.containsKey(code)) {
            Integer IClass = (Integer) AddressClassMap.get(code);
            return (IClass.intValue());
        } else {
            return CLASS_ANY;
        }
    }


    /**
     * <p>
     * Translates the numeric error code value found in DNS responses into
     * something more meaningful to users. For instance, if <code>code</code>
     * contains the value 5,<code>codeName(code)</code> will return the string
     * "Refused".
     *
     * @param code The numeric error code value.
     * @return A string representation of the error code.
     */
    public static String codeName(int code) {
        Integer ICode = Integer.valueOf(code);

        return RCodeMap.containsKey(ICode) ? (String) RCodeMap.get(ICode) : "Unknown error";
    }


    /**
     * <p>
     * Translates the operation code value found in DNS queries into something
     * more meaningful to users. For instance, if <code>code</code> contains the
     * value 0,<code>opcodeName(code)</code> will return the string "Standard
     * Query".
     *
     * @param code The numeric operation code value.
     * @return A string representation of the operation code.
     */
    public static String opcodeName(int code) {
        Integer ICode = Integer.valueOf(code);

        return OpCodeMap.containsKey(ICode) ? (String) OpCodeMap.get(ICode) : "Unknown opcode";
    }


    /**
     * <p>
     * Formats a time value into a string that contains days, hours, minutes and
     * seconds. For instance, if <code>time</code> contains the value 106210,
     * <code>formatSeconds(time)</code> will return the string "1d, 5h, 30m,
     * 10s".
     *
     * @param time The time value in seconds.
     * @return A string representation of time.
     */
    public static String formatSeconds(long time) {
        long secs = time % 60;
        time = (time - secs) / 60;

        long mins = time % 60;
        time = (time - mins) / 60;

        long hrs = time % 24;
        time = (time - hrs) / 24;

        long days = time;

        return days + "d, " + hrs + "h, " + mins + "m, " + secs + "s";
    }


    /**
     * <p>
     * Test a candidate value for an address class and if it is valid, return it.
     * If it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static int setClassIfValid(String testString, int curValue) {
        int thisValue = curValue, qClass = curValue;

        if (testString.equals("")) {
            return curValue;
        } else if (testString.equals("ANY")) {
            return CLASS_ANY;
        } else {
            try {
                thisValue = Integer.parseInt(testString);

                if (AddressClassMap.containsValue(Integer.valueOf(thisValue))) {
                    qClass = thisValue;
                }
            } catch (NumberFormatException ex) {
                if (AddressClassMap.containsKey(testString)) {
                    qClass = ((Integer) AddressClassMap.get(testString)).intValue();
                }
            }

            return qClass;
        }
    }


    /**
     * <p>
     * Test a candidate value for a name server address and if it is valid, return
     * it. If it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static String setNSIfValid(String testString, String curValue) {
        // ... nameserver must be an IPv4 address
        if (testString.equals("") || !Ip4Address.isValidIPv4(testString)) {
            return curValue;
        } else {
            return testString;
        }
    }


    /**
     * <p>
     * Test a candidate value for a port number and if it is valid, return it. If
     * it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static int setPortIfValid(String testString, int curValue) {
        int thisValue, retnValue = curValue;

        if (testString.equals("")) {
            return curValue;
        } else {
            // ... port must be numeric and between 1 and 65535
            try {
                thisValue = Integer.parseInt(testString);

                if ((thisValue >= 1) && (thisValue <= 65535)) {
                    retnValue = thisValue;
                }
            } catch (NumberFormatException ex) {
                // ...
            }

            return retnValue;
        }
    }


    /**
     * <p>
     * Test a candidate value for a recursion flag and if it is valid, return it.
     * If it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static boolean setRecurseIfValid(String testString, boolean curValue) {
        // ... recurse must be string and "true" or "false"
        if (testString.equals("")) {
            return curValue;
        } else if (testString.equals("true")) {
            return true;
        } else if (testString.equals("false")) {
            return false;
        } else {
            return curValue;
        }
    }


    /**
     * <p>
     * Test a candidate value for a TCP timeout value and if it is valid, return
     * it. If it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static int setTcpTimeoutIfValid(String testString, int curValue) {
        int thisValue, retnValue = curValue;

        // ... TCP timeout must be numeric and between 1 and 60
        if (testString.equals("")) {
            return curValue;
        } else {
            try {
                thisValue = Integer.parseInt(testString);

                if ((thisValue >= 1) && (thisValue <= 60)) {
                    retnValue = thisValue;
                }
            } catch (NumberFormatException ex) {
                // ...
            }

            return retnValue;
        }
    }


    /**
     * <p>
     * Test a candidate value for the transport option and if it is valid, return
     * it. If it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static String setTransportIfValid(String testString, String curValue) {
        // ... transport must be string and "udp" or "tcp"
        if (testString.equals("")) {
            return curValue;
        } else if (testString.equals("tcp") || testString.equals("udp")) {
            return testString;
        } else {
            return curValue;
        }
    }


    /**
     * <p>
     * Test a candidate value for a query type and if it is valid, return it. If
     * it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static int setTypeIfValid(String testString, int curValue) {
        int thisValue = curValue, qType = curValue;

        if (testString.equals("")) {
            return curValue;
        } else if (testString.equals("ANY")) {
            return TYPE_ANY;
        } else {
            try {
                thisValue = Integer.parseInt(testString);

                if (RRTypeCodeMap.containsValue(Integer.valueOf(thisValue))) {
                    qType = thisValue;
                }
            } catch (NumberFormatException ex) {
                if (RRTypeCodeMap.containsKey(testString)) {
                    qType = ((Integer) RRTypeCodeMap.get(testString)).intValue();
                }
            }

            return qType;
        }
    }


    /**
     * <p>
     * Test a candidate value for UDP retry count and if it is valid, return it.
     * If it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static int setUdpRetryIfValid(String testString, int curValue) {
        int thisValue, retnValue = curValue;

        // ... UDP retry must be numeric and between 1 and 10
        if (testString.equals("")) {
            return curValue;
        } else {
            try {
                thisValue = Integer.parseInt(testString);

                if ((thisValue >= 1) && (thisValue <= 10)) {
                    retnValue = thisValue;
                }
            } catch (NumberFormatException ex) {
                // ...
            }

            return retnValue;
        }
    }


    /**
     * <p>
     * Test a candidate value for UDP timeout value and if it is valid, return it.
     * If it is not valid, return the original value.
     *
     * @param testString
     * @param curValue
     * @return Candidate value if it is valid, otherwise current value.
     */
    public static int setUdpTimeoutIfValid(String testString, int curValue) {
        int thisValue, retnValue = curValue;

        // ... UDP timeout must be numeric and between 1 and 10
        if (testString.equals("")) {
            return curValue;
        } else {
            try {
                thisValue = Integer.parseInt(testString);

                if ((thisValue >= 1) && (thisValue <= 10)) {
                    retnValue = thisValue;
                }
            } catch (NumberFormatException ex) {
                // ...
            }

            return retnValue;
        }
    }
}

// ---------------------------------------------------------------------------
// END OF JAVA SOURCE MODULE
// ---------------------------------------------------------------------------

