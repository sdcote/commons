package coyote.commons.network.dns;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;


/**
 * Class that provides methods to decode the data returned in a DNS response.
 */
public class DNSInputStream extends ByteArrayInputStream {

    /**
     * Local reference to the stream of data containing the DNS response.
     */
    protected DataInputStream dataIn;


    /**
     * Set up the underlying InputStream, prior to invoking any of the readXXX
     * methods.
     *
     * @param data Array containing the data that has been returned in response to
     *             a DNS query.
     * @param off  Current offset within the array (will normally be 0).
     * @param len  Length of the data array.
     */
    public DNSInputStream(byte[] data, int off, int len) {
        super(data, off, len);

        dataIn = new DataInputStream(this);
    }


    /**
     * Extract the next byte from the DNS response and return it.
     *
     * @return The next byte from the DNS response.
     * @throws IOException
     */
    public int readByte() throws IOException {
        return dataIn.readUnsignedByte();
    }


    /**
     * Extract the next short from the DNS response and return it.
     *
     * @return The next short from the DNS response.
     * @throws IOException
     */
    public int readShort() throws IOException {
        return dataIn.readUnsignedShort();
    }


    /**
     * Extract the next integer from the DNS response and return it.
     *
     * @return The next integer from the DNS response.
     * @throws IOException
     */
    public long readInt() throws IOException {
        return dataIn.readInt() & 0xffffffffL;
    }


    /**
     * Extract a string from the DNS response and return it. The next byte
     * contains the length of the string itself.
     *
     * @return A string from the DNS response.
     * @throws IOException
     */
    public String readString() throws IOException {
        int len = readByte();
        if (len == 0) {
            return "";
        } else {
            byte[] buffer = new byte[len];
            dataIn.readFully(buffer);

            return new String(buffer, "latin1");
        }
    }


    /**
     * Extract a domain name from the DNS response and return it.
     *
     * <p>Domain names are stored as a sequence of elements (for instance "java",
     * "sun", "com") where each element is preceded by a byte to indicate its
     * length (as per the strings extracted by readString().
     *
     * <p>This method also deals with the compression mechanism that is used when
     * elements appear multiple times in the same DNS response.
     *
     * @return A domain name from the DNS response.
     * @throws IOException
     */
    public String readDomainName() throws IOException {
        if (pos >= count) {
            throw new IOException("EOF reading domain name");
        }

        if ((buf[pos] & 0xc0) == 0) {
            String label = readString();
            if (label.length() > 0) {
                String tail = readDomainName();
                if (tail.length() > 0) {
                    label = label + "." + tail;
                }
            }

            return label;
        } else {
            if ((buf[pos] & 0xc0) != 0xc0) {
                throw new IOException("Invalid domain name compression offset");
            }

            int offset = readShort() & 0x3fff;
            DNSInputStream dnsIn = new DNSInputStream(buf, offset, buf.length - offset);
            return dnsIn.readDomainName();
        }
    }


    /**
     * Read a complete Resource Record (RR) from the DNS response and return it.
     *
     * <p>There are a number of different types of Resource Record. There are fields
     * that are common to them all, and extensions that are specific to each.
     *
     * <p>This method reads the common fields and then creates the appropriate
     * sub-class of DNSRR, reads the type-specific fields and returns the complete
     * RR.
     *
     * @return A Resource Record (RR) from the DNS response.
     * @throws IOException
     */
    public DNSRR readRR() throws IOException {
        // Read the contents of the Resource Record.
        String rrName = readDomainName();
        int rrType = readShort();
        int rrClass = readShort();
        long rrTTL = readInt();
        int rrDataLen = readShort();
        DNSInputStream rrDNSIn = new DNSInputStream(buf, pos, rrDataLen);

        // Create an instance of the type of DNSRR that is found to be in this RR.
        pos += rrDataLen;

        try {
            String myName = getClass().getName();
            int periodIndex = myName.lastIndexOf('.');
            String myPackage = myName.substring(0, 1 + periodIndex);
            Class theClass = Class.forName(myPackage + "record." + DNS.typeName(rrType));
            DNSRR rr = (DNSRR) theClass.newInstance();
            rr.init(rrName, rrType, rrClass, rrTTL, rrDataLen, rrDNSIn);

            return rr;
        } catch (ClassNotFoundException ex) {
            throw new IOException("Unknown DNSRR (type " + DNS.typeName(rrType) + ')');
        } catch (IllegalAccessException ex) {
            throw new IOException("Access error creating DNSRR (type " + DNS.typeName(rrType) + ')');
        } catch (InstantiationException ex) {
            throw new IOException("Instantiation error creating DNSRR " + "(type " + DNS.typeName(rrType) + ')');
        }
    }
}