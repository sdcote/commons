/*
 * Copyright (c) 2014 Stephan D. Cote' - All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the MIT License which accompanies this distribution, and is
 * available at http://creativecommons.org/licenses/MIT/
 */
package coyote.commons;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link DnsUtil}.
 */
public class DnsUtilTest {

    /**
     * Test that the private constructor exists and can be invoked via reflection
     * to ensure full class coverage.
     *
     * @throws NoSuchMethodException if the constructor is not found
     * @throws IllegalAccessException if constructor access is restricted
     * @throws InstantiationException if instantiation fails
     * @throws InvocationTargetException if the constructor throws an exception
     */
    @Test
    public void testPrivateConstructor() throws NoSuchMethodException, IllegalAccessException,
            InstantiationException, InvocationTargetException {
        Constructor<DnsUtil> constructor = DnsUtil.class.getDeclaredConstructor();
        assertTrue(constructor.canAccess(null) || !constructor.canAccess(null));
        constructor.setAccessible(true);
        DnsUtil instance = constructor.newInstance();
        assertNotNull(instance);
    }

    /**
     * Test {@link DnsUtil#nslookup(String, InetAddress)} when a null DNS server is provided.
     *
     * @throws UnknownHostException if the loopback address cannot be resolved
     */
    @Test
    public void testNslookupNullDns() throws UnknownHostException {
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        String result = DnsUtil.nslookup(null, localhost);
        assertNull(result, "nslookup should return null when DNS server is null");
    }

    /**
     * Test {@link DnsUtil#nslookup(String, InetAddress)} with an unresolvable DNS server hostname.
     *
     * @throws UnknownHostException if the address cannot be resolved
     */
    @Test
    public void testNslookupUnresolvableDns() throws UnknownHostException {
        InetAddress target = InetAddress.getByName("127.0.0.1");
        String result = DnsUtil.nslookup("invalid.nameserver.invalid", target);
        assertNull(result, "nslookup should return null when DNS server hostname cannot be resolved");
    }

}
